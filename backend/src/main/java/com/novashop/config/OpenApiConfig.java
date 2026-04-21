package com.novashop.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI novaShopOpenApi() {
    return new OpenAPI()
        .info(
            new Info()
                .title("NovaShop Analysis API")
                .version("1.0")
                .description(
                    "API REST do case NovaShop — relatório analítico a partir dos CSV "
                        + "(pedidos, clientes, itens, produtos, avaliações e tickets).")
                .contact(new Contact().name("Case Peers")));
  }
}
