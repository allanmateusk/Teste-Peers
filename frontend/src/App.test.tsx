import { render, screen, waitFor } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import App from './App'
import { createMinimalAnalysisReport } from './test/analysisReportFactory'

describe('App', () => {
  beforeEach(() => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: true,
        json: async () => createMinimalAnalysisReport(),
      })
    )
  })

  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('mostra o dashboard após carregar a API', async () => {
    render(<App />)
    expect(globalThis.fetch).toHaveBeenCalledWith('/api/analysis/report')
    expect(screen.getByText(/Carregando análise/i)).toBeInTheDocument()
    await waitFor(() => {
      expect(screen.getByRole('heading', { name: /NovaShop/i })).toBeInTheDocument()
    })
  })
})
