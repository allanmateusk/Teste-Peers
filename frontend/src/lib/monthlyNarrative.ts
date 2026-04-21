import type { MesVolume } from '../types/analysisReport'

const MESES = [
  'Janeiro',
  'Fevereiro',
  'Março',
  'Abril',
  'Maio',
  'Junho',
  'Julho',
  'Agosto',
  'Setembro',
  'Outubro',
  'Novembro',
  'Dezembro',
]

function label(m: MesVolume): string {
  return `${String(m.mes).padStart(2, '0')}/${m.ano}`
}

function sortChrono(rows: MesVolume[]): MesVolume[] {
  return [...rows].sort((a, b) => {
    if (a.ano !== b.ano) return a.ano - b.ano
    return a.mes - b.mes
  })
}

/** Textos de apoio para picos, quedas e sazonalidade (hipóteses exploratórias, não causas comprovadas). */
export function buildMonthlyNarrative(rows: MesVolume[]): string[] {
  if (rows.length === 0) return ['Sem dados de volume mensal.']

  const sorted = sortChrono(rows)
  const texts: string[] = []

  let max = sorted[0]
  let min = sorted[0]
  for (const r of sorted) {
    if (r.quantidadePedidos > max.quantidadePedidos) max = r
    if (r.quantidadePedidos < min.quantidadePedidos) min = r
  }

  texts.push(
    `Pico absoluto de pedidos em ${MESES[max.mes - 1]} de ${max.ano} (${label(max)}), com ${max.quantidadePedidos.toLocaleString('pt-BR')} pedidos. Hipótese: intensificação de campanhas (Black Friday/Natal se for nov–dez), pico sazonal de consumo ou efeito de lançamento em marketplace.`
  )
  texts.push(
    `Menor volume em ${MESES[min.mes - 1]} de ${min.ano} (${label(min)}), com ${min.quantidadePedidos.toLocaleString('pt-BR')} pedidos. Hipótese: período pós-festas, cortes de mídia paga, indisponibilidade de estoque ou mudança de mix de canais.`
  )

  const mom: { delta: number; from: MesVolume; to: MesVolume }[] = []
  for (let i = 1; i < sorted.length; i++) {
    const prev = sorted[i - 1]
    const cur = sorted[i]
    if (prev.quantidadePedidos === 0) continue
    const delta = ((cur.quantidadePedidos - prev.quantidadePedidos) / prev.quantidadePedidos) * 100
    mom.push({ delta, from: prev, to: cur })
  }
  mom.sort((a, b) => Math.abs(b.delta) - Math.abs(a.delta))
  const topUp = mom.find((m) => m.delta > 0)
  const topDown = mom.find((m) => m.delta < 0)
  if (topUp) {
    texts.push(
      `Maior alta mês a mês: de ${label(topUp.from)} para ${label(topUp.to)} (${topUp.delta.toFixed(1)}%). Hipótese: retomada de investimento em aquisição, sazonalidade do setor ou correção após período fraco.`
    )
  }
  if (topDown) {
    texts.push(
      `Maior queda mês a mês: de ${label(topDown.from)} para ${label(topDown.to)} (${topDown.delta.toFixed(1)}%). Hipótese: sazonalidade, problemas logísticos (atrasos/cancelamentos) ou redução de tráfego pago.`
    )
  }

  const byCalendarMonth = new Map<number, number[]>()
  for (const r of sorted) {
    const arr = byCalendarMonth.get(r.mes) ?? []
    arr.push(r.quantidadePedidos)
    byCalendarMonth.set(r.mes, arr)
  }
  const avgByM = [...byCalendarMonth.entries()].map(([mes, vals]) => ({
    mes,
    avg: vals.reduce((a, b) => a + b, 0) / vals.length,
  }))
  avgByM.sort((a, b) => b.avg - a.avg)
  const strongest = avgByM[0]
  const weakest = avgByM[avgByM.length - 1]
  if (strongest && weakest) {
    texts.push(
      `Sazonalidade (média por mês do calendário nos anos disponíveis): ${MESES[strongest.mes - 1]} tende a ser o mês mais forte e ${MESES[weakest.mes - 1]} o mais fraco. Vale cruzar com calendário comercial (datas promocionais) e feriados regionais.`
    )
  }

  return texts
}
