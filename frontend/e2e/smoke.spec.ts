import { expect, test } from '@playwright/test'

test.skip(
  !process.env.E2E,
  'Defina E2E=1 e suba backend + frontend (ex.: docker compose up na raiz).'
)

test('página inicial carrega sem erro de página', async ({ page }) => {
  const pageErrors: string[] = []
  page.on('pageerror', (err) => pageErrors.push(err.message))

  const response = await page.goto('/')
  expect(response?.ok(), `HTTP ${response?.status()}`).toBeTruthy()

  await expect(page.locator('.dashboard')).toBeVisible({ timeout: 60_000 })
  expect(pageErrors, pageErrors.join('; ')).toHaveLength(0)
})
