package com.novashop.dataset.csv;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ParseUtilTest {

  @Test
  void parseDoubleOrUsaDefault() {
    assertThat(ParseUtil.parseDoubleOr("", 3.5)).isEqualTo(3.5);
    assertThat(ParseUtil.parseDoubleOr("  2.5 ", 0)).isEqualTo(2.5);
  }

  @Test
  void parseIntOrUsaDefault() {
    assertThat(ParseUtil.parseIntOr(null, 7)).isEqualTo(7);
    assertThat(ParseUtil.parseIntOr("42", 0)).isEqualTo(42);
  }

  @Test
  void parseLocalDateValido() {
    assertThat(ParseUtil.parseLocalDate("2024-03-15")).isEqualTo(LocalDate.of(2024, 3, 15));
  }

  @Test
  void parseLocalDateOrNull() {
    assertThat(ParseUtil.parseLocalDateOrNull("")).isNull();
    assertThat(ParseUtil.parseLocalDateOrNull("2023-01-01")).isEqualTo(LocalDate.of(2023, 1, 1));
  }

  @Test
  void parseLocalDateVazioLanca() {
    assertThatThrownBy(() -> ParseUtil.parseLocalDate("  "))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
