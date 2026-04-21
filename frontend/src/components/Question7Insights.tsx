import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import type {
  CanalVenda,
  InsightsAvaliacoes,
  InsightsTicketsSuporte,
  ReconciliacaoValor,
} from '../types/analysisReport'
import { formatBrl, formatInt, formatPct } from '../lib/format'

interface Props {
  avaliacoes: InsightsAvaliacoes
  tickets: InsightsTicketsSuporte
  canalVenda: CanalVenda[]
  reconciliacao: ReconciliacaoValor
}

export function Question7Insights({ avaliacoes, tickets, canalVenda, reconciliacao }: Props) {
  const distNotas = avaliacoes.distribuicaoNotas.map((d) => ({
    nota: String(d.nota),
    qtd: d.quantidade,
  }))

  let maxCancelV = canalVenda[0]
  let maxValorV = canalVenda[0]
  for (const r of canalVenda) {
    if (!maxCancelV || r.taxaCancelamentoPercent > maxCancelV.taxaCancelamentoPercent)
      maxCancelV = r
    if (!maxValorV || r.valorMedioCompra > maxValorV.valorMedioCompra) maxValorV = r
  }

  return (
    <>
      <h3 style={{ fontSize: '1rem', margin: '0 0 0.75rem', color: 'var(--text-h)' }}>
        Avaliações de produtos
      </h3>
      <p className="lead">
        Média das notas: <strong>{avaliacoes.notaMedia.toFixed(2)}</strong> / 5 (
        {formatInt(avaliacoes.totalAvaliacoes)} avaliações).
      </p>
      <div className="chart-box">
        <ResponsiveContainer width="100%" height="100%">
          <BarChart data={distNotas} margin={{ top: 8, right: 8, left: 0, bottom: 0 }}>
            <CartesianGrid strokeDasharray="3 3" opacity={0.35} />
            <XAxis
              dataKey="nota"
              tick={{ fontSize: 11 }}
              label={{ value: 'Nota', position: 'insideBottom', offset: -4 }}
            />
            <YAxis tick={{ fontSize: 11 }} />
            <Tooltip formatter={(value) => formatInt(Number(value))} />
            <Bar dataKey="qtd" fill="#8b5cf6" name="Quantidade" radius={[4, 4, 0, 0]} />
          </BarChart>
        </ResponsiveContainer>
      </div>

      <h3 style={{ fontSize: '1rem', margin: '1.5rem 0 0.75rem', color: 'var(--text-h)' }}>
        Tickets de suporte
      </h3>
      <p className="lead">Total de tickets: {formatInt(tickets.totalTickets)}.</p>
      <div className="grid-2">
        <div>
          <h4 style={{ fontSize: '0.9rem', margin: '0 0 0.5rem' }}>Por categoria</h4>
          <div className="chart-box" style={{ height: 260 }}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart
                data={tickets.porCategoria.map((c) => ({ nome: c.categoria, q: c.quantidade }))}
                layout="vertical"
                margin={{ top: 8, right: 8, left: 8, bottom: 8 }}
              >
                <CartesianGrid strokeDasharray="3 3" horizontal={false} opacity={0.35} />
                <XAxis type="number" tick={{ fontSize: 10 }} />
                <YAxis type="category" dataKey="nome" width={90} tick={{ fontSize: 10 }} />
                <Tooltip formatter={(value) => formatInt(Number(value))} />
                <Bar dataKey="q" fill="#f43f5e" radius={[0, 4, 4, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
        <div>
          <h4 style={{ fontSize: '0.9rem', margin: '0 0 0.5rem' }}>Por status</h4>
          <div className="chart-box" style={{ height: 260 }}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={tickets.porStatus.map((s) => ({ nome: s.status, q: s.quantidade }))}>
                <CartesianGrid strokeDasharray="3 3" opacity={0.35} />
                <XAxis
                  dataKey="nome"
                  tick={{ fontSize: 10 }}
                  angle={-15}
                  textAnchor="end"
                  height={50}
                />
                <YAxis tick={{ fontSize: 10 }} />
                <Tooltip formatter={(value) => formatInt(Number(value))} />
                <Bar dataKey="q" fill="#0ea5e9" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      <h3 style={{ fontSize: '1rem', margin: '1.5rem 0 0.75rem', color: 'var(--text-h)' }}>
        Canal de venda (pedido) — cancelamento e ticket
      </h3>
      <p className="lead">
        Complementa o canal de <em>aquisição</em> do cliente: aqui o eixo é <code>canal_venda</code>{' '}
        do pedido ( site / app / marketplace).
        {maxCancelV && maxValorV && (
          <>
            {' '}
            Maior taxa de cancelamento: <code>{maxCancelV.canalVenda}</code>. Maior valor médio:{' '}
            <code>{maxValorV.canalVenda}</code>.
          </>
        )}
      </p>
      {canalVenda.length === 0 && (
        <p className="lead">Sem pedidos para agrupar por canal de venda.</p>
      )}
      {canalVenda.length > 0 && (
        <div className="grid-2">
          <div>
            <div className="chart-box">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart
                  data={canalVenda.map((r) => ({ c: r.canalVenda, t: r.taxaCancelamentoPercent }))}
                  margin={{ top: 8, right: 8, left: 0, bottom: 40 }}
                >
                  <CartesianGrid strokeDasharray="3 3" opacity={0.35} />
                  <XAxis
                    dataKey="c"
                    tick={{ fontSize: 10 }}
                    angle={-15}
                    textAnchor="end"
                    height={55}
                  />
                  <YAxis tick={{ fontSize: 11 }} />
                  <Tooltip formatter={(value) => formatPct(Number(value))} />
                  <Bar dataKey="t" fill="#f97316" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>
          <div>
            <div className="chart-box">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart
                  data={canalVenda.map((r) => ({ c: r.canalVenda, v: r.valorMedioCompra }))}
                  margin={{ top: 8, right: 8, left: 0, bottom: 40 }}
                >
                  <CartesianGrid strokeDasharray="3 3" opacity={0.35} />
                  <XAxis
                    dataKey="c"
                    tick={{ fontSize: 10 }}
                    angle={-15}
                    textAnchor="end"
                    height={55}
                  />
                  <YAxis tick={{ fontSize: 11 }} />
                  <Tooltip formatter={(value) => formatBrl(Number(value))} />
                  <Bar dataKey="v" fill="#22c55e" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>
        </div>
      )}

      <h3 style={{ fontSize: '1rem', margin: '1.5rem 0 0.75rem', color: 'var(--text-h)' }}>
        Reconciliação valor do pedido × soma dos pesos das linhas
      </h3>
      <p className="lead">
        Compara <code>valor_total</code> do pedido com a soma dos pesos (q × preço × (1 − desconto))
        das linhas de item. Divergências altas sugerem inconsistência na base ou escala diferente
        entre campos.
      </p>
      <div className="cards-row">
        <div className="stat-card">
          <div className="label">Pedidos com linhas e peso &gt; 0</div>
          <div className="value">{formatInt(reconciliacao.pedidosComLinhas)}</div>
        </div>
        <div className="stat-card">
          <div className="label">
            Acima do limiar ({reconciliacao.limiarDivergenciaPercentual}%)
          </div>
          <div className="value">{formatInt(reconciliacao.pedidosComDivergenciaAcimaLimiar)}</div>
        </div>
        <div className="stat-card">
          <div className="label">Média da divergência %</div>
          <div className="value">{reconciliacao.mediaDivergenciaPercentual.toFixed(2)}%</div>
        </div>
      </div>
      {reconciliacao.exemplos.length > 0 && (
        <ul className="narrative-list">
          {reconciliacao.exemplos.map((e, i) => (
            <li key={i}>
              <code>{e}</code>
            </li>
          ))}
        </ul>
      )}
    </>
  )
}
