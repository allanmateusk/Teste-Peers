import { useEffect, useState } from 'react'
import './App.css'
import type { AnalysisReport } from './types/analysisReport'
import { Question1Status } from './components/Question1Status'
import { Question2Products } from './components/Question2Products'
import { Question3Segment } from './components/Question3Segment'
import { Question4Monthly } from './components/Question4Monthly'
import { Question5Channels } from './components/Question5Channels'
import { Question6Quality } from './components/Question6Quality'
import { Question7Insights } from './components/Question7Insights'

export default function App() {
  const [data, setData] = useState<AnalysisReport | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)
  const [retryKey, setRetryKey] = useState(0)

  useEffect(() => {
    let cancelled = false
    fetch('/api/analysis/report')
      .then((r) => {
        if (!r.ok) throw new Error(`HTTP ${r.status}`)
        return r.json()
      })
      .then((json: AnalysisReport) => {
        if (!cancelled) {
          setData(json)
          setError(null)
        }
      })
      .catch((e: Error) => {
        if (!cancelled) setError(e.message ?? 'Falha ao carregar')
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [retryKey])

  if (loading) {
    return (
      <div className="dashboard">
        <p className="loading">Carregando análise…</p>
      </div>
    )
  }

  if (error || !data) {
    return (
      <div className="dashboard">
        <div className="error-banner" role="alert">
          Não foi possível obter os dados. Suba o backend em <code>http://localhost:8080</code> e
          use <code>npm run dev</code> (proxy <code>/api</code>). Detalhe: {error}
          <div style={{ marginTop: '0.75rem' }}>
            <button
              type="button"
              className="retry-btn"
              onClick={() => {
                setLoading(true)
                setError(null)
                setRetryKey((k) => k + 1)
              }}
            >
              Tentar novamente
            </button>
          </div>
        </div>
      </div>
    )
  }

  return (
    <div className="dashboard">
      <header className="dashboard-header">
        <h1>NovaShop — Case Peers</h1>
        <p>
          Indicadores calculados pela API Java (Facade + SOLID). Atualize a página após alterar os
          CSV.
        </p>
        <nav className="toc" aria-label="Índice">
          <a href="#q1">1. Status</a>
          <a href="#q2">2. Produtos</a>
          <a href="#q3">3. Segmento</a>
          <a href="#q4">4. Mensal</a>
          <a href="#q5">5. Canais aquisição</a>
          <a href="#q6">6. Qualidade</a>
          <a href="#q7">7. Insights</a>
        </nav>
      </header>

      <section id="q1" className="section">
        <h2>1) Volume de pedidos por status</h2>
        <p className="lead">Distribuição percentual, tabela e gráficos (barras e pizza).</p>
        <Question1Status rows={data.pedidosPorStatus} />
      </section>

      <section id="q2" className="section">
        <h2>2) Top 10 produtos por quantidade e receita</h2>
        <p className="lead">Ranking por itens vendidos; receita alocada por linha de pedido.</p>
        <Question2Products rows={data.top10Produtos} />
      </section>

      <section id="q3" className="section">
        <h2>3) Ticket médio B2C vs B2B</h2>
        <p className="lead">Média por pedido e teste t de Welch (α = 5%).</p>
        <Question3Segment data={data.ticketMedioPorSegmento} />
      </section>

      <section id="q4" className="section">
        <h2>4) Evolução mensal (2023 e 2024)</h2>
        <p className="lead">
          Volume de pedidos por mês; texto abaixo destaca picos, quedas e hipóteses exploratórias.
        </p>
        <Question4Monthly rows={data.volumeMensal2023e2024} />
      </section>

      <section id="q5" className="section">
        <h2>5) Canal de aquisição × pedidos</h2>
        <p className="lead">
          Taxa de cancelamento e valor médio de compra por canal (clientes → pedidos).
        </p>
        <Question5Channels rows={data.metricasPorCanalAquisicao} />
      </section>

      <section id="q6" className="section">
        <h2>6) Qualidade e tratamentos da base</h2>
        <p className="lead">
          Inconsistências detectadas, imputações e alertas documentados pelo backend.
        </p>
        <Question6Quality data={data.qualidadeDados} />
      </section>

      <section id="q7" className="section">
        <h2>7) Avaliações, suporte, canal de venda e reconciliação</h2>
        <p className="lead">
          Bases <code>avaliacoes.csv</code> e <code>tickets_suporte.csv</code>; métricas por{' '}
          <code>canal_venda</code>; checagem valor do pedido vs soma dos pesos das linhas.
        </p>
        <Question7Insights
          avaliacoes={data.insightsAvaliacoes}
          tickets={data.insightsTicketsSuporte}
          canalVenda={data.metricasPorCanalVenda}
          reconciliacao={data.reconciliacaoValorPedidos}
        />
      </section>
    </div>
  )
}
