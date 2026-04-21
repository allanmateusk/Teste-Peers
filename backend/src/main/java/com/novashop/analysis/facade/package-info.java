/**
 * Pacote da Facade de análise.
 *
 * <p><strong>Facade (GoF):</strong> {@link com.novashop.analysis.facade.NovaShopAnalysisFacade}
 * orquestra os analisadores e expõe {@code gerarRelatorioCompleto()} ao restante da aplicação.
 *
 * <p><strong>SOLID:</strong>
 *
 * <ul>
 *   <li><strong>S</strong> — cada classe em {@code impl.*} tem uma única razão para mudar (um
 *       recorte do relatório).
 *   <li><strong>O</strong> — novos indicadores podem ser adicionados com nova implementação de
 *       interface em {@code contract.*}.
 *   <li><strong>L</strong> — implementações de {@code contract.*} são intercambiáveis onde a
 *       interface é exigida.
 *   <li><strong>I</strong> — interfaces pequenas ({@code IOrderStatusAnalyzer}, etc.), sem forçar
 *       métodos desnecessários.
 *   <li><strong>D</strong> — Facade e {@code AnalysisController} dependem de abstrações; o Spring
 *       injeta as implementações.
 * </ul>
 */
package com.novashop.analysis.facade;
