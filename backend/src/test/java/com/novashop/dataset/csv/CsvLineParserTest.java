package com.novashop.dataset.csv;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CsvLineParserTest {

  @Test
  void camposSimples() {
    assertThat(CsvLineParser.parseLine("a,b,c")).containsExactly("a", "b", "c");
  }

  @Test
  void respeitaAspasComVirgula() {
    assertThat(CsvLineParser.parseLine("1,\"texto, com vírgula\",3"))
        .containsExactly("1", "texto, com vírgula", "3");
  }
}
