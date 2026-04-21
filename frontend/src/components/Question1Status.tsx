import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts'
import type { StatusCount } from '../types/analysisReport'
import { formatInt, formatPct } from '../lib/format'

const COLORS = [
  '#6366f1',
  '#8b5cf6',
  '#a855f7',
  '#d946ef',
  '#ec4899',
  '#f43f5e',
  '#f97316',
  '#eab308',
]

interface Props {
  rows: StatusCount[]
}

type PieRow = { status: string; quantidade: number; percentual: number; nome: string }

export function Question1Status({ rows }: Props) {
  const data: PieRow[] = rows.map((r) => ({
    ...r,
    nome: r.status.replace(/_/g, ' '),
  }))

  return (
    <>
      <div className="grid-2">
        <div>
          <div className="chart-box">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={data} margin={{ top: 8, right: 8, left: 0, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" opacity={0.35} />
                <XAxis
                  dataKey="nome"
                  tick={{ fontSize: 11 }}
                  interval={0}
                  angle={-20}
                  textAnchor="end"
                  height={70}
                />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip
                  formatter={(value, name) => {
                    const v = Number(value)
                    return name === 'percentual' ? formatPct(v) : formatInt(v)
                  }}
                />
                <Bar dataKey="quantidade" name="Pedidos" fill="#6366f1" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
        <div>
          <div className="chart-box">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={data}
                  dataKey="quantidade"
                  nameKey="nome"
                  cx="50%"
                  cy="50%"
                  outerRadius={110}
                  labelLine={false}
                  label={(props) => {
                    const p = props as { name?: string; percent?: number }
                    const pct = (p.percent ?? 0) * 100
                    return `${p.name ?? ''}: ${pct.toFixed(1)}%`
                  }}
                >
                  {data.map((_, i) => (
                    <Cell key={i} fill={COLORS[i % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip formatter={(value) => formatInt(Number(value))} />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      <div className="table-wrap">
        <table className="data">
          <thead>
            <tr>
              <th>Status</th>
              <th className="num">Quantidade</th>
              <th className="num">% do total</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((r) => (
              <tr key={r.status}>
                <td>{r.status.replace(/_/g, ' ')}</td>
                <td className="num">{formatInt(r.quantidade)}</td>
                <td className="num">{formatPct(r.percentual)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}
