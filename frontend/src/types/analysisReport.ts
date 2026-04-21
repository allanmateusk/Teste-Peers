export interface StatusCount {
  status: string
  quantidade: number
  percentual: number
}

export interface TopProduto {
  produtoId: number
  nomeProduto: string
  quantidadeItens: number
  receitaAlocada: number
}

export interface SegmentoTicket {
  ticketMedioB2c: number
  ticketMedioB2b: number
  amostrasB2c: number
  amostrasB2b: number
  pValueWelchTtest: number | null
  diferencaEstatisticamenteRelevante: boolean
}

export interface MesVolume {
  ano: number
  mes: number
  quantidadePedidos: number
}

export interface CanalAquisicao {
  canalAquisicao: string
  pedidosTotal: number
  pedidosCancelados: number
  taxaCancelamentoPercent: number
  valorMedioCompra: number
}

export interface DataQuality {
  resumoTratamentos: string[]
  contagemNulosPorCampo: Record<string, number>
  alertasValoresForaDoPadrao: string[]
}

export interface DistribuicaoNota {
  nota: number
  quantidade: number
}

export interface InsightsAvaliacoes {
  notaMedia: number
  distribuicaoNotas: DistribuicaoNota[]
  totalAvaliacoes: number
}

export interface CategoriaTicket {
  categoria: string
  quantidade: number
}

export interface StatusTicket {
  status: string
  quantidade: number
}

export interface InsightsTicketsSuporte {
  porCategoria: CategoriaTicket[]
  porStatus: StatusTicket[]
  totalTickets: number
}

export interface CanalVenda {
  canalVenda: string
  pedidosTotal: number
  pedidosCancelados: number
  taxaCancelamentoPercent: number
  valorMedioCompra: number
}

export interface ReconciliacaoValor {
  pedidosComLinhas: number
  pedidosComDivergenciaAcimaLimiar: number
  limiarDivergenciaPercentual: number
  mediaDivergenciaPercentual: number
  exemplos: string[]
}

export interface AnalysisReport {
  pedidosPorStatus: StatusCount[]
  top10Produtos: TopProduto[]
  ticketMedioPorSegmento: SegmentoTicket
  volumeMensal2023e2024: MesVolume[]
  metricasPorCanalAquisicao: CanalAquisicao[]
  qualidadeDados: DataQuality
  insightsAvaliacoes: InsightsAvaliacoes
  insightsTicketsSuporte: InsightsTicketsSuporte
  metricasPorCanalVenda: CanalVenda[]
  reconciliacaoValorPedidos: ReconciliacaoValor
}
