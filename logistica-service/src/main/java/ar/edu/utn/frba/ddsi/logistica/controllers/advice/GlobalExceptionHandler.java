package ar.edu.utn.frba.ddsi.logistica.controllers.advice;

import ar.edu.utn.frba.ddsi.logistica.dto.error.ErrorResponseDTO;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponseDTO> handleNotFound(ResourceNotFoundException ex) {
    return build(HttpStatus.NOT_FOUND, "not_found", ex.getMessage());
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponseDTO> handleUnexpected(Exception ex) {
    ex.printStackTrace();
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "internal_server", "Something went wrong!");
  }

  @ExceptionHandler(ConflictException.class)
  public ResponseEntity<ErrorResponseDTO> handleConflict(ConflictException ex) {
    return build(HttpStatus.CONFLICT, "conflict", ex.getMessage());
  }

  private ResponseEntity<ErrorResponseDTO> build(HttpStatus status, String error, String message) {
    return ResponseEntity.status(status)
        .body(new ErrorResponseDTO(error, message, Instant.now()));
  }
}

