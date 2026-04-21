package com.novashop.dataset;

import org.springframework.stereotype.Component;

/**
 * Carrega o dataset uma vez na subida da aplicação (evita releitura de disco a cada requisição).
 */
@Component
public class SingletonNovaShopDatasetSource implements INovaShopDatasetSource {

  private final NovaShopDataset dataset;

  public SingletonNovaShopDatasetSource(INovaShopDatasetLoader loader) {
    this.dataset = loader.load();
  }

  @Override
  public NovaShopDataset getDataset() {
    return dataset;
  }
}
