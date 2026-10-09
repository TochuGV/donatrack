package ar.edu.utn.frba.ddsi.autenticacion.controllers.advice;

import ar.edu.utn.frba.ddsi.autenticacion.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.UnauthorizedException;
import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(UnauthorizedException.class)
  public ResponseEntity<ErrorResponse> handleUnauthorized(UnauthorizedException ex) {
    log.warn(ex.getMessage());
    return build(HttpStatus.UNAUTHORIZED, "unauthorized", ex.getMessage());
  }

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
    log.warn(ex.getMessage());
    return build(HttpStatus.NOT_FOUND, "not_found", ex.getMessage());
  }

  @ExceptionHandler(ConflictException.class)
  public ResponseEntity<ErrorResponse> handleConflict(ConflictException ex) {
    log.warn(ex.getMessage());
    return build(HttpStatus.CONFLICT, "conflict", ex.getMessage());
  }

  private ResponseEntity<ErrorResponse> build(HttpStatus status, String error, String message) {
    return this.build(status, error, message, null);
  }

  private ResponseEntity<ErrorResponse> build(HttpStatus status, String error, String message, Map<String, List<String>> details) {
    return ResponseEntity.status(status).body(new ErrorResponse(error, message, details, Instant.now()));
  }
}
