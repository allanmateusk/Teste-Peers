package com.novashop.dataset.csv;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class ParseUtil {

  private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("yyyy-MM-dd");

  private ParseUtil() {}

  public static LocalDate parseLocalDate(String s) {
    if (s == null || s.isBlank()) {
      throw new IllegalArgumentException("data vazia");
    }
    return LocalDate.parse(s.trim(), BR);
  }

  public static LocalDate parseLocalDateOrNull(String s) {
    if (s == null || s.isBlank()) {
      return null;
    }
    return LocalDate.parse(s.trim(), BR);
  }

  public static double parseDoubleOr(String s, double defaultValue) {
    if (s == null || s.isBlank()) {
      return defaultValue;
    }
    return Double.parseDouble(s.trim());
  }

  public static int parseIntOr(String s, int defaultValue) {
    if (s == null || s.isBlank()) {
      return defaultValue;
    }
    return Integer.parseInt(s.trim());
  }
}
