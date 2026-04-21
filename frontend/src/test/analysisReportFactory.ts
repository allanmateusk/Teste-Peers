import type { AnalysisReport } from '../types/analysisReport'

export function createMinimalAnalysisReport(
  overrides: Partial<AnalysisReport> = {}
): AnalysisReport {
  return {
    pedidosPorStatus: [{ status: 'ENTREGUE', quantidade: 1, percentual: 100 }],
    top10Produtos: [
      {
        produtoId: 1,
        nomeProduto: 'Produto A',
        quantidadeItens: 2,
        receitaAlocada: 100,
      },
    ],
    ticketMedioPorSegmento: {
      ticketMedioB2c: 50,
      ticketMedioB2b: 80,
      amostrasB2c: 10,
      amostrasB2b: 5,
      pValueWelchTtest: 0.1,
      diferencaEstatisticamenteRelevante: false,
    },
    volumeMensal2023e2024: [{ ano: 2023, mes: 1, quantidadePedidos: 3 }],
    metricasPorCanalAquisicao: [
      {
        canalAquisicao: 'ORGANICO',
        pedidosTotal: 5,
        pedidosCancelados: 0,
        taxaCancelamentoPercent: 0,
        valorMedioCompra: 40,
      },
    ],
    qualidadeDados: {
      resumoTratamentos: ['ok'],
      contagemNulosPorCampo: {},
      alertasValoresForaDoPadrao: [],
    },
    insightsAvaliacoes: {
      notaMedia: 4.5,
      distribuicaoNotas: [{ nota: 5, quantidade: 2 }],
      totalAvaliacoes: 2,
    },
    insightsTicketsSuporte: {
      porCategoria: [{ categoria: 'Duvida', quantidade: 1 }],
      porStatus: [{ status: 'ABERTO', quantidade: 1 }],
      totalTickets: 1,
    },
    metricasPorCanalVenda: [
      {
        canalVenda: 'SITE',
        pedidosTotal: 4,
        pedidosCancelados: 0,
        taxaCancelamentoPercent: 0,
        valorMedioCompra: 45,
      },
    ],
    reconciliacaoValorPedidos: {
      pedidosComLinhas: 2,
      pedidosComDivergenciaAcimaLimiar: 0,
      limiarDivergenciaPercentual: 1,
      mediaDivergenciaPercentual: 0,
      exemplos: [],
    },
    ...overrides,
  }
}
