package ar.edu.utn.frba.ddsi.common.controllers.advice;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.common.exceptions.BadGatewayException;
import ar.edu.utn.frba.ddsi.common.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.common.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.common.exceptions.ServiceUnavailableException;
import ar.edu.utn.frba.ddsi.common.exceptions.UnauthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public abstract class GlobalExceptionHandlerBase {
  @ExceptionHandler({BusinessException.class, IllegalArgumentException.class})
  public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException ex) {
    log.warn("Petición inválida | status=400 error=bad_request exception={} mensaje={}",
      ex.getClass().getSimpleName(), ex.getMessage());
    return build(HttpStatus.BAD_REQUEST, "bad_request", ex.getMessage());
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
    log.warn("Error de validación en campos enviados | status=400 error=bad_request campos={}", details);
    return build(HttpStatus.BAD_REQUEST, "bad_request", "Hubo un error de validación en los campos enviados", details);
  }

  @ExceptionHandler({
    HttpMessageNotReadableException.class,
    MissingServletRequestParameterException.class,
    MethodArgumentTypeMismatchException.class
  })
  public ResponseEntity<ErrorResponse> handleMalformedRequest(Exception ex) {
    log.warn("Petición mal formada | status=400 error=bad_request exception={} mensaje={}",
      ex.getClass().getSimpleName(), ex.getMessage());
    return build(HttpStatus.BAD_REQUEST, "bad_request", "La petición es inválida");
  }

  @ExceptionHandler(UnauthorizedException.class)
  public ResponseEntity<ErrorResponse> handleUnauthorized(UnauthorizedException ex) {
    log.warn("Acceso no autorizado | status=401 error=unauthorized mensaje={}", ex.getMessage());
    return build(HttpStatus.UNAUTHORIZED, "unauthorized", ex.getMessage());
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
    log.warn("Acceso denegado por permisos | status=403 error=forbidden mensaje={}", ex.getMessage());
    return build(HttpStatus.FORBIDDEN, "forbidden", "No tenés permisos para realizar esta acción");
  }

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
    log.warn("Recurso no encontrado | status=404 error=not_found mensaje={}", ex.getMessage());
    return build(HttpStatus.NOT_FOUND, "not_found", ex.getMessage());
  }

  @ExceptionHandler({ConflictException.class, IllegalStateException.class})
  public ResponseEntity<ErrorResponse> handleConflict(RuntimeException ex) {
    log.warn("Conflicto de estado o recurso | status=409 error=conflict exception={} mensaje={}",
      ex.getClass().getSimpleName(), ex.getMessage());
    return build(HttpStatus.CONFLICT, "conflict", ex.getMessage());
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
    log.error("Error interno inesperado | status=500 error=internal_server_error exception={} mensaje={}",
      ex.getClass().getSimpleName(), ex.getMessage(), ex);
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "internal_server_error", "Algo salió mal!");
  }

  @ExceptionHandler(BadGatewayException.class)
  public ResponseEntity<ErrorResponse> handleBadGatewayError(BadGatewayException ex) {
    log.error("Error en servicio externo | status=502 error=bad_gateway mensaje={}", ex.getMessage(), ex);
    return build(HttpStatus.BAD_GATEWAY, "bad_gateway", "Servicio de terceros caído. Reintentar después.");
  }

  @ExceptionHandler(ServiceUnavailableException.class)
  public ResponseEntity<ErrorResponse> handleUnavailableService(ServiceUnavailableException ex) {
    log.error("Servicio no disponible | status=503 error=service_unavailable mensaje={}", ex.getMessage(), ex);
    return build(HttpStatus.SERVICE_UNAVAILABLE, "service_unavailable", "Servicio caído. Reintentar después.");
  }

  @ExceptionHandler({CannotCreateTransactionException.class, DataAccessResourceFailureException.class})
  public ResponseEntity<ErrorResponse> handleDatabaseException(Exception ex) {
    log.error("Fallo de conexión o transacción con base de datos | status=503 error=service_unavailable exception={} mensaje={}",
      ex.getClass().getSimpleName(), ex.getMessage(), ex);
    return build(HttpStatus.SERVICE_UNAVAILABLE, "service_unavailable", "El servicio está temporalmente caído. Reintentar después.");
  }

  protected ResponseEntity<ErrorResponse> build(HttpStatus status, String error, String message) {
    return this.build(status, error, message, null);
  }

  protected ResponseEntity<ErrorResponse> build(HttpStatus status, String error, String message, Map<String, List<String>> details) {
    return ResponseEntity.status(status).body(new ErrorResponse(error, message, details, Instant.now()));
  }
}
