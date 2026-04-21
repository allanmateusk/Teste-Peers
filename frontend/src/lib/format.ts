const brl = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
})

export function formatBrl(value: number): string {
  return brl.format(value)
}

export function formatPct(value: number, digits = 2): string {
  return `${value.toFixed(digits)}%`
}

export function formatInt(value: number): string {
  return new Intl.NumberFormat('pt-BR').format(value)
}
