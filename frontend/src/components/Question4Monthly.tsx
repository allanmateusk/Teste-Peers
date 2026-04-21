import {
  Area,
  CartesianGrid,
  ComposedChart,
  Legend,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts'
import type { MesVolume } from '../types/analysisReport'
import { buildMonthlyNarrative } from '../lib/monthlyNarrative'
import { formatInt } from '../lib/format'

interface Props {
  rows: MesVolume[]
}

export function Question4Monthly({ rows }: Props) {
  const sorted = [...rows].sort((a, b) => {
    if (a.ano !== b.ano) return a.ano - b.ano
    return a.mes - b.mes
  })

  const chartData = sorted.map((r) => ({
    ...r,
    label: `${String(r.mes).padStart(2, '0')}/${r.ano}`,
  }))

  const narrative = buildMonthlyNarrative(rows)

  return (
    <>
      <div className="chart-box tall">
        <ResponsiveContainer width="100%" height="100%">
          <ComposedChart data={chartData} margin={{ top: 8, right: 8, left: 0, bottom: 24 }}>
            <CartesianGrid strokeDasharray="3 3" opacity={0.35} />
            <XAxis
              dataKey="label"
              tick={{ fontSize: 10 }}
              angle={-35}
              textAnchor="end"
              height={60}
            />
            <YAxis tick={{ fontSize: 11 }} />
            <Tooltip formatter={(value) => formatInt(Number(value))} />
            <Legend />
            <Area
              type="monotone"
              dataKey="quantidadePedidos"
              name="Volume de pedidos"
              fill="rgba(99, 102, 241, 0.2)"
              stroke="#6366f1"
              strokeWidth={2}
            />
          </ComposedChart>
        </ResponsiveContainer>
      </div>

      <h3 style={{ fontSize: '1rem', margin: '1rem 0 0.5rem', color: 'var(--text-h)' }}>
        Sazonalidade e hipóteses para picos e quedas
      </h3>
      <ul className="narrative-list">
        {narrative.map((t, i) => (
          <li key={i}>{t}</li>
        ))}
      </ul>
    </>
  )
}
