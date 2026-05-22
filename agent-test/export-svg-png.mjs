import { chromium } from 'playwright'
import fs from 'fs'
import path from 'path'
import { fileURLToPath } from 'url'

const imagesDir = path.join(path.dirname(fileURLToPath(import.meta.url)), '../docs/images')
const browser = await chromium.launch({ channel: 'chrome', headless: true })
const page = await browser.newPage({ viewport: { width: 1400, height: 900 } })

for (const svg of fs.readdirSync(imagesDir).filter(f => f.endsWith('.svg'))) {
  const content = fs.readFileSync(path.join(imagesDir, svg), 'utf8')
  await page.setContent(
    `<!DOCTYPE html><html><head><meta charset="utf-8"></head>
     <body style="margin:24px;background:#f8fafc">${content}</body></html>`,
    { waitUntil: 'load' }
  )
  const png = svg.replace('.svg', '.png')
  await page.screenshot({ path: path.join(imagesDir, png), fullPage: true })
  console.log('saved', png)
}
await browser.close()
