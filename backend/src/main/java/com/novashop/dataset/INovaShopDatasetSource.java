package com.novashop.dataset;

/** Abstração de acesso ao snapshot (permite trocar por cache distribuído ou refresh em testes). */
public interface INovaShopDatasetSource {

  NovaShopDataset getDataset();
}
