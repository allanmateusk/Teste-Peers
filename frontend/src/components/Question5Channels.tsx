import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import type { CanalAquisicao } from '../types/analysisReport'
import { formatBrl, formatPct } from '../lib/format'

interface Props {
  rows: CanalAquisicao[]
}

export function Question5Channels({ rows }: Props) {
  const dataCancel = rows.map((r) => ({
    canal: r.canalAquisicao,
    taxa: Number(r.taxaCancelamentoPercent.toFixed(2)),
  }))
  const dataValor = rows.map((r) => ({
    canal: r.canalAquisicao,
    valor: Number(r.valorMedioCompra.toFixed(2)),
  }))

  let maxCancel = rows[0]
  let maxValor = rows[0]
  for (const r of rows) {
    if (r.taxaCancelamentoPercent > maxCancel.taxaCancelamentoPercent) maxCancel = r
    if (r.valorMedioCompra > maxValor.valorMedioCompra) maxValor = r
  }

  return (
    <>
      <p className="lead">
        <strong>Maior taxa de cancelamento:</strong> canal <code>{maxCancel.canalAquisicao}</code> (
        {formatPct(maxCancel.taxaCancelamentoPercent)}).{' '}
        <strong>Maior valor médio de compra:</strong> canal <code>{maxValor.canalAquisicao}</code> (
        {formatBrl(maxValor.valorMedioCompra)}).
      </p>

      <div className="grid-2">
        <div>
          <h3 style={{ fontSize: '0.95rem', margin: '0 0 0.5rem', color: 'var(--text-h)' }}>
            Taxa de cancelamento por canal (%)
          </h3>
          <div className="chart-box">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={dataCancel} margin={{ top: 8, right: 8, left: 0, bottom: 48 }}>
                <CartesianGrid strokeDasharray="3 3" opacity={0.35} />
                <XAxis
                  dataKey="canal"
                  tick={{ fontSize: 10 }}
                  interval={0}
                  angle={-20}
                  textAnchor="end"
                  height={65}
                />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip formatter={(value) => formatPct(Number(value))} />
                <Bar dataKey="taxa" fill="#f43f5e" name="Taxa %" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
        <div>
          <h3 style={{ fontSize: '0.95rem', margin: '0 0 0.5rem', color: 'var(--text-h)' }}>
            Valor médio de compra por canal (R$)
          </h3>
          <div className="chart-box">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={dataValor} margin={{ top: 8, right: 8, left: 0, bottom: 48 }}>
                <CartesianGrid strokeDasharray="3 3" opacity={0.35} />
                <XAxis
                  dataKey="canal"
                  tick={{ fontSize: 10 }}
                  interval={0}
                  angle={-20}
                  textAnchor="end"
                  height={65}
                />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip formatter={(value) => formatBrl(Number(value))} />
                <Bar dataKey="valor" fill="#22c55e" name="Ticket médio" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      <div className="table-wrap">
        <table className="data">
          <thead>
            <tr>
              <th>Canal de aquisição</th>
              <th className="num">Pedidos</th>
              <th className="num">Cancelados</th>
              <th className="num">Taxa cancelamento</th>
              <th className="num">Valor médio compra</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((r) => (
              <tr
                key={r.canalAquisicao}
                className={
                  r.canalAquisicao === maxCancel.canalAquisicao ||
                  r.canalAquisicao === maxValor.canalAquisicao
                    ? 'highlight-row'
                    : undefined
                }
              >
                <td>{r.canalAquisicao}</td>
                <td className="num">{r.pedidosTotal}</td>
                <td className="num">{r.pedidosCancelados}</td>
                <td className="num">{formatPct(r.taxaCancelamentoPercent)}</td>
                <td className="num">{formatBrl(r.valorMedioCompra)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}
