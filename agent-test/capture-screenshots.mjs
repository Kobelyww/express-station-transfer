import { chromium } from 'playwright'
import path from 'path'
import { fileURLToPath } from 'url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const outDir = path.join(__dirname, '../screenshots')
const base = process.env.BASE_URL || 'http://localhost:5173'
const api = process.env.API_BASE || 'http://localhost:8080/api/v1'

async function shot(page, name) {
  await page.screenshot({ path: path.join(outDir, name), fullPage: true })
  console.log('saved', name)
}

async function apiLogin(request, user, pass) {
  const res = await request.post(`${api}/auth/login`, {
    data: { username: user, password: pass }
  })
  const json = await res.json()
  if (json.code !== 200) throw new Error(`login failed: ${user}`)
  return json.data.token
}

async function setupData(request) {
  const tokenA = await apiLogin(request, 'station_a', '123456')
  const tokenD = await apiLogin(request, 'dispatcher', '123456')

  const orderRes = await request.post(`${api}/transfer-orders`, {
    headers: { Authorization: `Bearer ${tokenA}` },
    data: { toStationId: 2, packageCount: 8, packageType: '日用品', remark: '自动化测试单' }
  })
  const order = (await orderRes.json()).data

  const vehicles = await (await request.get(`${api}/vehicles`, {
    headers: { Authorization: `Bearer ${tokenD}` }
  })).json()
  const idle = vehicles.data.find(v => v.status === 'IDLE') || vehicles.data[0]

  await request.post(`${api}/tasks/assign`, {
    headers: { Authorization: `Bearer ${tokenD}` },
    data: { orderId: order.id, vehicleId: idle.id }
  })
  return { order, signToken: order.signToken }
}

async function loginUI(page, user, pass) {
  await page.goto(`${base}/login`)
  await page.fill('input[placeholder="用户名"]', user)
  await page.fill('input[placeholder="密码"]', pass)
  await page.click('button:has-text("登")')
  await page.waitForTimeout(1200)
}

const browser = await chromium.launch({ channel: 'chrome', headless: true })
const context = await browser.newContext({ viewport: { width: 1280, height: 800 } })
const page = await context.newPage()

try {
  const { signToken } = await setupData(context.request)

  await loginUI(page, 'station_a', '123456')
  await page.goto(`${base}/station/orders`)
  await page.waitForTimeout(800)
  await shot(page, '01-login.png')
  await shot(page, '02-create-order.png')

  await loginUI(page, 'dispatcher', '123456')
  await page.goto(`${base}/dispatch/assign`)
  await page.waitForTimeout(800)
  await shot(page, '03-assign-vehicle.png')

  await page.goto(`${base}/dispatch/monitor`)
  await page.waitForTimeout(8000)
  await shot(page, '04-monitor-map.png')

  await loginUI(page, 'station_b', '123456')
  await page.goto(`${base}/mobile/sign`)
  await page.fill('input[placeholder*="签收"]', signToken)
  await page.waitForTimeout(500)
  await shot(page, '05-mobile-sign.png')

  await loginUI(page, 'admin', '123456')
  await page.goto(`${base}/stats/dashboard`)
  await page.waitForTimeout(1500)
  await shot(page, '06-stats-dashboard.png')

  console.log('All screenshots captured.')
} finally {
  await browser.close()
}
