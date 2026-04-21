import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import type { TopProduto } from '../types/analysisReport'
import { formatBrl, formatInt } from '../lib/format'

interface Props {
  rows: TopProduto[]
}

export function Question2Products({ rows }: Props) {
  const chartData = rows.map((r) => ({
    nome: r.nomeProduto.length > 28 ? r.nomeProduto.slice(0, 26) + '…' : r.nomeProduto,
    quantidadeItens: r.quantidadeItens,
  }))

  return (
    <>
      <div className="chart-box tall">
        <ResponsiveContainer width="100%" height="100%">
          <BarChart
            data={chartData}
            layout="vertical"
            margin={{ top: 8, right: 24, left: 8, bottom: 8 }}
          >
            <CartesianGrid strokeDasharray="3 3" horizontal={false} opacity={0.35} />
            <XAxis type="number" tick={{ fontSize: 11 }} />
            <YAxis type="category" dataKey="nome" width={120} tick={{ fontSize: 10 }} />
            <Tooltip formatter={(value) => formatInt(Number(value))} />
            <Bar dataKey="quantidadeItens" fill="#0ea5e9" name="Qtd itens" radius={[0, 4, 4, 0]} />
          </BarChart>
        </ResponsiveContainer>
      </div>

      <div className="table-wrap">
        <table className="data">
          <thead>
            <tr>
              <th>#</th>
              <th>Produto</th>
              <th className="num">Qtd. itens vendidos</th>
              <th className="num">Receita (alocada)</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((r, i) => (
              <tr key={r.produtoId}>
                <td>{i + 1}</td>
                <td>{r.nomeProduto}</td>
                <td className="num">{formatInt(r.quantidadeItens)}</td>
                <td className="num">{formatBrl(r.receitaAlocada)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <p className="lead" style={{ marginTop: '0.75rem', fontSize: '0.82rem' }}>
        Receita por produto alocada proporcionalmente ao peso das linhas do pedido para fechar com o{' '}
        <code>valor_total</code> de cada pedido (ver documentação no backend).
      </p>
    </>
  )
}
