import { test, expect } from '@playwright/test'
import path from 'path'
import { fileURLToPath } from 'url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const screenshotsDir = path.join(__dirname, '../../screenshots')
const api = process.env.API_BASE || 'http://localhost:8080/api/v1'

async function apiLogin(request, user, pass) {
  const res = await request.post(`${api}/auth/login`, { data: { username: user, password: pass } })
  const json = await res.json()
  expect(json.code).toBe(200)
  return json.data.token
}

test.describe('无人车调拨系统 E2E', () => {
  test('完整业务流程', async ({ page, request }) => {
    const tokenA = await apiLogin(request, 'station_a', '123456')
    const tokenD = await apiLogin(request, 'dispatcher', '123456')

    const orderRes = await request.post(`${api}/transfer-orders`, {
      headers: { Authorization: `Bearer ${tokenA}` },
      data: { toStationId: 2, packageCount: 5, packageType: '日用品' }
    })
    const order = (await orderRes.json()).data
    expect(order.orderNo).toBeTruthy()

    const vehicles = await (await request.get(`${api}/vehicles`, {
      headers: { Authorization: `Bearer ${tokenD}` }
    })).json()
    const idle = vehicles.data.find(v => v.status === 'IDLE')
    await request.post(`${api}/tasks/assign`, {
      headers: { Authorization: `Bearer ${tokenD}` },
      data: { orderId: order.id, vehicleId: idle.id }
    })

    await page.goto('/login')
    await page.fill('input[placeholder="用户名"]', 'station_a')
    await page.fill('input[placeholder="密码"]', '123456')
    await page.click('button:has-text("登")')
    await page.waitForURL('**/station/orders')
    await page.screenshot({ path: path.join(screenshotsDir, '01-login.png'), fullPage: true })

    await page.goto('/station/orders')
    await expect(page.locator('text=' + order.orderNo).first()).toBeVisible({ timeout: 10000 })
    await page.screenshot({ path: path.join(screenshotsDir, '02-create-order.png'), fullPage: true })

    await page.goto('/login')
    await page.fill('input[placeholder="用户名"]', 'dispatcher')
    await page.fill('input[placeholder="密码"]', '123456')
    await page.click('button:has-text("登")')
    await page.goto('/dispatch/assign')
    await page.screenshot({ path: path.join(screenshotsDir, '03-assign-vehicle.png'), fullPage: true })

    await page.goto('/dispatch/monitor')
    await page.waitForTimeout(5000)
    await page.screenshot({ path: path.join(screenshotsDir, '04-monitor-map.png'), fullPage: true })

    await page.goto('/mobile/sign')
    await page.screenshot({ path: path.join(screenshotsDir, '05-mobile-sign.png'), fullPage: true })

    await page.goto('/stats/dashboard')
    await page.waitForTimeout(1000)
    await page.screenshot({ path: path.join(screenshotsDir, '06-stats-dashboard.png'), fullPage: true })
  })
})
