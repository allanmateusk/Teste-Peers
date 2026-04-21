package com.novashop.dataset.csv;

import com.novashop.dataset.INovaShopDatasetLoader;
import com.novashop.dataset.NovaShopDataset;
import com.novashop.domain.Avaliacao;
import com.novashop.domain.Cliente;
import com.novashop.domain.ItemPedido;
import com.novashop.domain.Pedido;
import com.novashop.domain.Produto;
import com.novashop.domain.TicketSuporte;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CsvNovaShopDatasetLoader implements INovaShopDatasetLoader {

  private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("yyyy-MM-dd");

  private final Path basePath;

  public CsvNovaShopDatasetLoader(@Value("${novashop.csv-base-path:..}") String basePathStr) {
    this.basePath = Path.of(basePathStr).toAbsolutePath().normalize();
  }

  @Override
  public NovaShopDataset load() {
    garantirArquivosObrigatorios();
    ExecutorService pool = Executors.newFixedThreadPool(6);
    try {
      CompletableFuture<List<Pedido>> fp = async(() -> lerPedidos(), pool);
      CompletableFuture<Map<Long, Cliente>> fc = async(() -> lerClientes(), pool);
      CompletableFuture<List<ItemPedido>> fi = async(() -> lerItens(), pool);
      CompletableFuture<Map<Long, Produto>> fpr = async(() -> lerProdutos(), pool);
      CompletableFuture<List<Avaliacao>> fa = async(() -> lerAvaliacoes(), pool);
      CompletableFuture<List<TicketSuporte>> ft = async(() -> lerTicketsSuporte(), pool);
      CompletableFuture.allOf(fp, fc, fi, fpr, fa, ft).join();
      return new NovaShopDataset(fp.join(), fc.join(), fi.join(), fpr.join(), fa.join(), ft.join());
    } catch (CompletionException e) {
      Throwable c = e.getCause();
      if (c instanceof UncheckedIOException uio) {
        throw new IllegalStateException(
            "Falha ao ler CSV em " + basePath + ": " + uio.getCause().getMessage(), uio.getCause());
      }
      if (c instanceof RuntimeException re) {
        throw re;
      }
      throw new IllegalStateException("Falha ao carregar CSVs em " + basePath, c);
    } finally {
      pool.shutdown();
    }
  }

  private static <T> CompletableFuture<T> async(IoSupplier<T> supplier, ExecutorService pool) {
    return CompletableFuture.supplyAsync(
        () -> {
          try {
            return supplier.get();
          } catch (IOException e) {
            throw new UncheckedIOException(e);
          }
        },
        pool);
  }

  @FunctionalInterface
  private interface IoSupplier<T> {
    T get() throws IOException;
  }

  private void garantirArquivosObrigatorios() {
    String[] obrigatorios = {
      "pedidos.csv",
      "clientes.csv",
      "itens_pedido.csv",
      "produtos.csv",
      "avaliacoes.csv",
      "tickets_suporte.csv"
    };
    for (String nome : obrigatorios) {
      Path p = basePath.resolve(nome);
      if (!Files.exists(p)) {
        throw new IllegalStateException(
            "Arquivo obrigatório ausente: "
                + p
                + ". Ajuste novashop.csv-base-path (pasta dos CSV).");
      }
    }
  }

  private List<Pedido> lerPedidos() throws IOException {
    Path f = basePath.resolve("pedidos.csv");
    try (Stream<String> lines = Files.lines(f, StandardCharsets.UTF_8)) {
      return lines
          .skip(1)
          .map(CsvLineParser::parseLine)
          .map(
              c ->
                  new Pedido(
                      Long.parseLong(c.get(0)),
                      Long.parseLong(c.get(1)),
                      LocalDate.parse(c.get(2), BR),
                      c.get(3).trim(),
                      ParseUtil.parseDoubleOr(c.get(4), 0.0),
                      c.get(5).trim(),
                      c.get(6).trim()))
          .toList();
    }
  }

  private Map<Long, Cliente> lerClientes() throws IOException {
    Path f = basePath.resolve("clientes.csv");
    Map<Long, Cliente> map = new HashMap<>();
    try (Stream<String> lines = Files.lines(f, StandardCharsets.UTF_8)) {
      lines
          .skip(1)
          .forEach(
              line -> {
                List<String> c = CsvLineParser.parseLine(line);
                Cliente cl =
                    new Cliente(
                        Long.parseLong(c.get(0)),
                        c.get(1),
                        c.get(2),
                        c.get(3),
                        c.get(4),
                        LocalDate.parse(c.get(5), BR),
                        c.get(6).trim(),
                        c.get(7).trim());
                map.put(cl.id(), cl);
              });
    }
    return map;
  }

  private List<ItemPedido> lerItens() throws IOException {
    Path f = basePath.resolve("itens_pedido.csv");
    try (Stream<String> lines = Files.lines(f, StandardCharsets.UTF_8)) {
      return lines
          .skip(1)
          .map(CsvLineParser::parseLine)
          .map(
              c ->
                  new ItemPedido(
                      Long.parseLong(c.get(0)),
                      Long.parseLong(c.get(1)),
                      Long.parseLong(c.get(2)),
                      ParseUtil.parseIntOr(c.get(3), 0),
                      ParseUtil.parseDoubleOr(c.get(4), 0.0),
                      ParseUtil.parseDoubleOr(c.get(5), 0.0)))
          .toList();
    }
  }

  private Map<Long, Produto> lerProdutos() throws IOException {
    Path f = basePath.resolve("produtos.csv");
    Map<Long, Produto> map = new HashMap<>();
    try (Stream<String> lines = Files.lines(f, StandardCharsets.UTF_8)) {
      lines
          .skip(1)
          .forEach(
              line -> {
                List<String> c = CsvLineParser.parseLine(line);
                Produto p =
                    new Produto(
                        Long.parseLong(c.get(0)),
                        c.get(1),
                        c.get(2),
                        c.get(3),
                        Double.parseDouble(c.get(4)),
                        Double.parseDouble(c.get(5)),
                        c.get(6));
                map.put(p.id(), p);
              });
    }
    return map;
  }

  private List<Avaliacao> lerAvaliacoes() throws IOException {
    Path f = basePath.resolve("avaliacoes.csv");
    try (Stream<String> lines = Files.lines(f, StandardCharsets.UTF_8)) {
      return lines
          .skip(1)
          .map(CsvLineParser::parseLine)
          .map(
              c -> {
                String dataStr = c.get(c.size() - 1);
                String comentario = "";
                if (c.size() > 6) {
                  comentario = String.join(",", c.subList(5, c.size() - 1));
                } else if (c.size() > 5) {
                  comentario = c.get(5);
                }
                return new Avaliacao(
                    Long.parseLong(c.get(0)),
                    Long.parseLong(c.get(1)),
                    Long.parseLong(c.get(2)),
                    Long.parseLong(c.get(3)),
                    ParseUtil.parseIntOr(c.get(4), 0),
                    comentario,
                    ParseUtil.parseLocalDate(dataStr));
              })
          .toList();
    }
  }

  private List<TicketSuporte> lerTicketsSuporte() throws IOException {
    Path f = basePath.resolve("tickets_suporte.csv");
    try (Stream<String> lines = Files.lines(f, StandardCharsets.UTF_8)) {
      return lines
          .skip(1)
          .map(CsvLineParser::parseLine)
          .map(
              c ->
                  new TicketSuporte(
                      Long.parseLong(c.get(0)),
                      Long.parseLong(c.get(1)),
                      Long.parseLong(c.get(2)),
                      c.get(3).trim(),
                      ParseUtil.parseLocalDate(c.get(4)),
                      ParseUtil.parseLocalDateOrNull(c.size() > 5 ? c.get(5) : ""),
                      c.get(6).trim()))
          .toList();
    }
  }
}
