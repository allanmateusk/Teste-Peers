package com.novashop.dataset.csv;

import java.util.ArrayList;
import java.util.List;

/** Parser CSV mínimo com suporte a campos entre aspas (SRP: apenas tokenização de linha). */
public final class CsvLineParser {

  private CsvLineParser() {}

  public static List<String> parseLine(String line) {
    List<String> fields = new ArrayList<>();
    StringBuilder cur = new StringBuilder();
    boolean inQuotes = false;
    for (int i = 0; i < line.length(); i++) {
      char c = line.charAt(i);
      if (c == '"') {
        inQuotes = !inQuotes;
      } else if (c == ',' && !inQuotes) {
        fields.add(cur.toString());
        cur.setLength(0);
      } else {
        cur.append(c);
      }
    }
    fields.add(cur.toString());
    return fields;
  }
}
