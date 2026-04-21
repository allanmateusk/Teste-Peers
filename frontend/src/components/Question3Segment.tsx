import type { SegmentoTicket } from '../types/analysisReport'
import { formatBrl } from '../lib/format'

interface Props {
  data: SegmentoTicket
}

export function Question3Segment({ data }: Props) {
  const p = data.pValueWelchTtest
  const pText = p == null ? '— (amostra insuficiente)' : p.toExponential(4)

  return (
    <>
      <div className="cards-row">
        <div className="stat-card">
          <div className="label">Ticket médio B2C</div>
          <div className="value">{formatBrl(data.ticketMedioB2c)}</div>
          <div className="label" style={{ marginTop: '0.5rem' }}>
            n = {data.amostrasB2c} pedidos
          </div>
        </div>
        <div className="stat-card">
          <div className="label">Ticket médio B2B</div>
          <div className="value">{formatBrl(data.ticketMedioB2b)}</div>
          <div className="label" style={{ marginTop: '0.5rem' }}>
            n = {data.amostrasB2b} pedidos
          </div>
        </div>
        <div className="stat-card">
          <div className="label">Teste t de Welch (bilateral)</div>
          <div className="value" style={{ fontSize: '1rem' }}>
            p = {pText}
          </div>
          <span className={`badge ${data.diferencaEstatisticamenteRelevante ? 'warn' : 'ok'}`}>
            {data.diferencaEstatisticamenteRelevante
              ? 'Diferença estatisticamente relevante (α = 5%)'
              : 'Sem evidência de diferença relevante (α = 5%)'}
          </span>
        </div>
      </div>
      <p className="lead">
        Comparação das médias de valor do pedido entre segmentos; pressupõe amostras independentes e
        usa variâncias diferentes (Welch). Para inferência causal seria necessário controlar
        confundidores (canal, categoria, sazonalidade).
      </p>
    </>
  )
}
