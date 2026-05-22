import { defineConfig } from '@playwright/test'

export default defineConfig({
  testDir: './tests',
  timeout: 60000,
  use: {
    baseURL: process.env.BASE_URL || 'http://localhost:5173',
    screenshot: 'on',
    trace: 'off',
    channel: process.env.PW_CHANNEL || 'chrome',
    headless: true
  },
  outputDir: '../screenshots/test-results',
  reporter: [['list']]
})
