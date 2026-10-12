package ar.edu.utn.frba.ddsi.logistica.controllers.advice;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BadGateWayException;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ServiceUnavailableException;
import com.mongodb.DuplicateKeyException;
import com.mongodb.ErrorCategory;
import com.mongodb.MongoWriteException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;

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

  @ExceptionHandler(ConflictException.class)
  public ResponseEntity<ErrorResponse> handleConflict(ConflictException ex) {
    log.warn(ex.getMessage());
    return build(HttpStatus.CONFLICT, "conflict", ex.getMessage());
  }

  @ExceptionHandler(MongoWriteException.class)
  public ResponseEntity<ErrorResponse> handleMongoWrite(MongoWriteException ex) {
    if (ex.getError() != null && ex.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) {
      log.warn("Clave duplicada en MongoDB: {}", ex.getMessage());
      return build(HttpStatus.CONFLICT, "conflict", "Ya existe un registro con ese identificador único (patente duplicada)");
    }
    log.error("Error de escritura en base de datos: {}", ex.getMessage(), ex);
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "internal_server", "Error de persistencia en la base de datos");
  }

  @ExceptionHandler(DuplicateKeyException.class)
  public ResponseEntity<ErrorResponse> handleDuplicateKey(DuplicateKeyException ex) {
    log.warn("Clave duplicada en MongoDB: {}", ex.getMessage());
    return build(HttpStatus.CONFLICT, "conflict", "Ya existe un registro con ese identificador único (patente duplicada)");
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

