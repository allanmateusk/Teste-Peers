package com.novashop.web.error;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Respostas de erro em JSON no formato RFC 9457 (Problem Details), alinhado ao {@code
 * spring.mvc.problemdetails.enabled}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<ProblemDetail> notFound(
      NoResourceFoundException ex, HttpServletRequest req) {
    ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
    pd.setTitle("Recurso não encontrado");
    pd.setDetail(ex.getMessage());
    pd.setInstance(URI.create(req.getRequestURI()));
    pd.setProperty("timestamp", Instant.now().toString());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(pd);
  }

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ProblemDetail> responseStatus(
      ResponseStatusException ex, HttpServletRequest req) {
    HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
    ProblemDetail pd =
        ProblemDetail.forStatusAndDetail(
            status, ex.getReason() != null ? ex.getReason() : status.getReasonPhrase());
    pd.setTitle(status.getReasonPhrase());
    pd.setInstance(URI.create(req.getRequestURI()));
    pd.setProperty("timestamp", Instant.now().toString());
    return ResponseEntity.status(status).body(pd);
  }

  @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
  public ResponseEntity<ProblemDetail> badRequestOrConflict(
      RuntimeException ex, HttpServletRequest req) {
    HttpStatus status =
        ex instanceof IllegalArgumentException
            ? HttpStatus.BAD_REQUEST
            : HttpStatus.INTERNAL_SERVER_ERROR;
    ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
    pd.setTitle(
        status == HttpStatus.BAD_REQUEST ? "Requisição inválida" : "Erro ao processar dados");
    pd.setInstance(URI.create(req.getRequestURI()));
    pd.setProperty("timestamp", Instant.now().toString());
    return ResponseEntity.status(status).body(pd);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ProblemDetail> fallback(Exception ex, HttpServletRequest req) {
    ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
    pd.setTitle("Erro interno");
    pd.setDetail(ex.getMessage() != null ? ex.getMessage() : "Erro inesperado");
    pd.setInstance(URI.create(req.getRequestURI()));
    pd.setProperty("timestamp", Instant.now().toString());
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(pd);
  }
}
