package ar.edu.utn.frba.ddsi.donaciones.controllers.advice;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BadGateWayException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
  //ERRORES EXTERNOS: 40X

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
    log.warn(ex.getMessage());
    return build(HttpStatus.NOT_FOUND, "not_found", ex.getMessage());
  }

  @ExceptionHandler({BusinessException.class, IllegalArgumentException.class})
  public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException ex) {
    log.warn(ex.getMessage());
    return build(HttpStatus.BAD_REQUEST, "bad_request", ex.getMessage());
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
    log.warn(ex.getMessage());
    return build(HttpStatus.FORBIDDEN, "forbidden", "No tenés permisos para realizar esta acción");
  }

  @ExceptionHandler({ConflictException.class, IllegalStateException.class})
  public ResponseEntity<ErrorResponse> handleConflict(ConflictException ex) {
    log.warn(ex.getMessage());
    return build(HttpStatus.CONFLICT, "conflict", ex.getMessage());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
    Map<String, List<String>> details = ex.getBindingResult().getFieldErrors().stream()
        .collect(Collectors.groupingBy(
            FieldError::getField,
            Collectors.mapping(
                error -> error.getDefaultMessage() != null ? error.getDefaultMessage() : "Inválido",
                Collectors.toList()
            )
        ));
    log.warn(ex.getMessage());
    return build(HttpStatus.BAD_REQUEST, "bad_request", "Hubo un error de validación en los campos enviados", details);
  }

  //ERRORES INTERNOS: 50X

  @ExceptionHandler(BadGateWayException.class)
  public ResponseEntity<ErrorResponse> handleBadGateWayError(RuntimeException ex) {
    log.error(ex.getMessage());
    return build(HttpStatus.BAD_GATEWAY, "bad_gateway", "Servicio de Terceros caido, reintentar despues");
  }

  @ExceptionHandler(ServiceUnavailableException.class)
  public ResponseEntity<ErrorResponse> handleUnavailableService(ServiceUnavailableException ex) {
    log.error(ex.getMessage());
    return build(HttpStatus.SERVICE_UNAVAILABLE, "service_unavailable", "Servicio caido, reintentar despues");
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
    log.error(ex.getMessage());
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "internal_server", "Something went wrong!");
  }

  @ExceptionHandler({
      CannotCreateTransactionException.class,
      DataAccessResourceFailureException.class
  })
  public ResponseEntity<ErrorResponse> handleDatabaseException(Exception ex) {
    log.error(ex.getMessage());
    return build( HttpStatus.SERVICE_UNAVAILABLE, "service_unavailable", "El servicio está temporalmente caido. Reintentar despues.");
  }

  private ResponseEntity<ErrorResponse> build(HttpStatus status, String error, String message) {
    return this.build(status, error, message, null);
  }

  private ResponseEntity<ErrorResponse> build(HttpStatus status, String error, String message, Map<String, List<String>> details) {
    return ResponseEntity.status(status).body(new ErrorResponse(error, message, details, Instant.now()));
  }
}