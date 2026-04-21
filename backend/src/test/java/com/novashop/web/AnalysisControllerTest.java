package com.novashop.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Tag("integration")
class AnalysisControllerTest {

  @Autowired private MockMvc mockMvc;

  @DynamicPropertySource
  static void registrarCaminhoCsv(DynamicPropertyRegistry registry) {
    try {
      URL url = AnalysisControllerTest.class.getClassLoader().getResource("fixtures");
      if (url == null) {
        throw new IllegalStateException("Diretório classpath:fixtures não encontrado");
      }
      Path dir = Paths.get(url.toURI());
      registry.add(
          "novashop.csv-base-path", () -> dir.toAbsolutePath().toString().replace('\\', '/'));
    } catch (URISyntaxException e) {
      throw new IllegalStateException(e);
    }
  }

  @Test
  void relatorioRetorna200EJsonComCamposDoContrato() throws Exception {
    mockMvc
        .perform(get("/api/analysis/report"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.pedidosPorStatus").isArray())
        .andExpect(jsonPath("$.insightsAvaliacoes").exists())
        .andExpect(jsonPath("$.insightsTicketsSuporte").exists())
        .andExpect(jsonPath("$.metricasPorCanalVenda").isArray())
        .andExpect(jsonPath("$.reconciliacaoValorPedidos").exists());
  }
}
