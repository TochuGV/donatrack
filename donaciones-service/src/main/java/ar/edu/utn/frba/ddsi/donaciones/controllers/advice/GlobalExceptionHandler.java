package ar.edu.utn.frba.ddsi.donaciones.controllers.advice;

import ar.edu.utn.frba.ddsi.donaciones.dto.error.ErrorResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponseDTO> handleNotFound(ResourceNotFoundException ex) {
    return build(HttpStatus.NOT_FOUND, "not_found", ex.getMessage());
  }

  @ExceptionHandler({BusinessException.class, IllegalArgumentException.class})
  public ResponseEntity<ErrorResponseDTO> handleBadRequest(RuntimeException ex) {
    return build(HttpStatus.BAD_REQUEST, "bad_request", ex.getMessage());
  }

  @ExceptionHandler(ConflictException.class)
  public ResponseEntity<ErrorResponseDTO> handleConflict(ConflictException ex) {
    return build(HttpStatus.CONFLICT, "conflict", ex.getMessage());
  }

 @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponseDTO> handleValidation(MethodArgumentNotValidException ex) {

    // Mapeamos cada error al formato "campo: mensaje" y los unimos con comas
    String errorMessage = ex.getBindingResult().getFieldErrors().stream()
        .map(error -> error.getField() + ": " + error.getDefaultMessage())
        .collect(Collectors.joining(", "));

    return build(HttpStatus.BAD_REQUEST, "bad_request", errorMessage);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponseDTO> handleUnexpected(Exception ex) {
    ex.printStackTrace();
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "internal_server", "Something went wrong!");
  }

  private ResponseEntity<ErrorResponseDTO> build(HttpStatus status, String error, String message) {
    return ResponseEntity.status(status)
            .body(new ErrorResponseDTO(error, message, Instant.now()));
  }
}
