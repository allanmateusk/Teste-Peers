package com.novashop.dataset;

/** Abstração da origem dos dados (DIP): implementação concreta pode ser CSV, DB, etc. */
public interface INovaShopDatasetLoader {

  NovaShopDataset load();
}
