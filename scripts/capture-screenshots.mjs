/**
 * 使用 Playwright + 系统 Chrome 采集测试截图（无需下载 Chromium）
 * 用法: node scripts/capture-screenshots.mjs
 */
import { chromium } from 'playwright'
import path from 'path'
import { fileURLToPath } from 'url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const outDir = path.join(__dirname, '../screenshots')
const base = process.env.BASE_URL || 'http://localhost:5173'

async function shot(page, name) {
  await page.screenshot({ path: path.join(outDir, name), fullPage: true })
  console.log('saved', name)
}

async function login(page, user, pass) {
  await page.goto(`${base}/login`)
  await page.fill('input[placeholder="用户名"]', user)
  await page.fill('input[placeholder="密码"]', pass)
  await page.click('button:has-text("登")')
  await page.waitForTimeout(1500)
}

const browser = await chromium.launch({ channel: 'chrome', headless: true })
const page = await browser.newPage({ viewport: { width: 1280, height: 800 } })

try {
  await login(page, 'station_a', '123456')
  await shot(page, '01-login.png')

  await page.click('button:has-text("创建调拨单")')
  await page.waitForTimeout(500)
  await page.locator('.el-select').first().click()
  await page.locator('.el-select-dropdown__item').filter({ hasText: '村级站B' }).first().click()
  await page.click('button:has-text("提交")')
  await page.waitForTimeout(1000)
  await shot(page, '02-create-order.png')

  await page.goto(`${base}/login`)
  await login(page, 'dispatcher', '123456')
  await page.goto(`${base}/dispatch/assign`)
  await page.waitForTimeout(1000)
  const sel = page.locator('.el-select').first()
  if (await sel.isVisible()) {
    await sel.click()
    await page.locator('.el-select-dropdown__item').filter({ hasText: 'UAV' }).first().click()
    await page.locator('button:has-text("分配")').first().click()
    await page.waitForTimeout(1500)
  }
  await shot(page, '03-assign-vehicle.png')

  await page.goto(`${base}/dispatch/monitor`)
  await page.waitForTimeout(6000)
  await shot(page, '04-monitor-map.png')

  await page.goto(`${base}/mobile/sign`)
  await page.waitForTimeout(800)
  await shot(page, '05-mobile-sign.png')

  await page.goto(`${base}/login`)
  await login(page, 'admin', '123456')
  await page.goto(`${base}/stats/dashboard`)
  await page.waitForTimeout(1500)
  await shot(page, '06-stats-dashboard.png')

  console.log('All screenshots captured.')
} finally {
  await browser.close()
}
