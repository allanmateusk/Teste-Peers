package com.novashop.analysis.impl;

import com.novashop.analysis.contract.IProductRankingAnalyzer;
import com.novashop.analysis.support.ReceitaAlocadaPorLinha;
import com.novashop.dataset.NovaShopDataset;
import com.novashop.domain.ItemPedido;
import com.novashop.domain.Produto;
import com.novashop.web.dto.AnalysisReportDto;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ProductRankingAnalyzer implements IProductRankingAnalyzer {
  private static final String DEFAULT_PRODUCT_PREFIX = "produto_";

  @Override
  public List<AnalysisReportDto.TopProdutoDto> analyze(NovaShopDataset dataset) {
    Map<Long, Double> receitaPorItem = ReceitaAlocadaPorLinha.receitaPorItemId(dataset);
    Map<Long, Long> qtdPorProduto = new HashMap<>();
    Map<Long, Double> receitaPorProduto = new HashMap<>();

    for (ItemPedido it : dataset.itensPedido()) {
      qtdPorProduto.merge(it.produtoId(), (long) it.quantidade(), Long::sum);
      double r = receitaPorItem.getOrDefault(it.id(), 0.0);
      receitaPorProduto.merge(it.produtoId(), r, Double::sum);
    }

    return qtdPorProduto.entrySet().stream()
        .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
        .limit(10)
        .map(
            e -> {
              long pid = e.getKey();
                Produto pr = dataset.produtosPorId().get(pid);
                String nome = pr != null ? pr.nome() : DEFAULT_PRODUCT_PREFIX + pid;
              return new AnalysisReportDto.TopProdutoDto(
                  pid, nome, e.getValue(), receitaPorProduto.getOrDefault(pid, 0.0));
            })
        .toList();
  }
}
