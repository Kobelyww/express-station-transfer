/**
 * 将 Mermaid / SVG 架构图导出为 PNG
 * 用法: node scripts/export-diagrams.mjs
 */
import { chromium } from 'playwright'
import { execSync } from 'child_process'
import fs from 'fs'
import path from 'path'
import { fileURLToPath } from 'url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const root = path.join(__dirname, '..')
const imagesDir = path.join(root, 'docs/images')
const diagramsDir = path.join(root, 'docs/diagrams')

const chromePath = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome'
const mmdFiles = [
  ['system-architecture.mmd', 'architecture-system.png'],
  ['deploy-architecture.mmd', 'architecture-deploy.png'],
  ['business-flow.mmd', 'business-flow.png'],
  ['database-er.mmd', 'database-er.png'],
]

function exportMermaidWithCli() {
  const env = { ...process.env, PUPPETEER_EXECUTABLE_PATH: chromePath }
  for (const [mmd, png] of mmdFiles) {
    const input = path.join(diagramsDir, mmd)
    const output = path.join(imagesDir, png)
    console.log(`mmdc: ${mmd} -> ${png}`)
    execSync(
      `npx -y @mermaid-js/mermaid-cli@10.9.0 -i "${input}" -o "${output}" -w 1400 -H 900 -b white`,
      { cwd: root, env, stdio: 'inherit' }
    )
  }
}

async function exportSvgWithPlaywright() {
  const svgs = fs.readdirSync(imagesDir).filter(f => f.endsWith('.svg'))
  const browser = await chromium.launch({ channel: 'chrome', headless: true })
  const page = await browser.newPage({ viewport: { width: 1400, height: 900 } })

  for (const svg of svgs) {
    const svgPath = path.join(imagesDir, svg)
    const pngName = svg.replace('.svg', '.png')
    const content = fs.readFileSync(svgPath, 'utf8')
    const html = `<!DOCTYPE html><html><head><meta charset="utf-8"></head>
      <body style="margin:20px;background:#f8fafc;display:flex;justify-content:center;">
      ${content}</body></html>`
    await page.setContent(html, { waitUntil: 'networkidle' })
    await page.screenshot({
      path: path.join(imagesDir, pngName),
      fullPage: true,
      type: 'png'
    })
    console.log(`svg->png: ${pngName}`)
  }
  await browser.close()
}

fs.mkdirSync(imagesDir, { recursive: true })

try {
  exportMermaidWithCli()
  console.log('Mermaid PNG 导出完成')
} catch (e) {
  console.warn('mmdc 失败，改用 Playwright 渲染 SVG:', e.message)
  await exportSvgWithPlaywright()
}

// 若 mmdc 成功，仍确保所有 svg 也有对应 png（互补）
const missing = mmdFiles.map(([, png]) => png).filter(png => !fs.existsSync(path.join(imagesDir, png)))
if (missing.length) {
  await exportSvgWithPlaywright()
}

console.log('完成，PNG 位于 docs/images/')
