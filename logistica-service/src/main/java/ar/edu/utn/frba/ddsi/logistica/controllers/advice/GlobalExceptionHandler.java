package ar.edu.utn.frba.ddsi.logistica.controllers.advice;

import ar.edu.utn.frba.ddsi.common.controllers.advice.GlobalExceptionHandlerBase;
import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import com.mongodb.DuplicateKeyException;
import com.mongodb.ErrorCategory;
import com.mongodb.MongoWriteException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends GlobalExceptionHandlerBase {
  @ExceptionHandler(MongoWriteException.class)
  public ResponseEntity<ErrorResponse> handleMongoWrite(MongoWriteException ex) {
    if (ex.getError() != null && ex.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) {
      log.warn("Clave duplicada en MongoDB | status=409 error=conflict mensaje={}", ex.getMessage());
      return build(HttpStatus.CONFLICT, "conflict", "Ya existe un registro con ese identificador único (patente duplicada)");
    }
    log.error("Error de escritura en MongoDB | status=500 error=internal_server mensaje={}", ex.getMessage(), ex);
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "internal_server", "Error de persistencia en la base de datos");
  }

  @ExceptionHandler(DuplicateKeyException.class)
  public ResponseEntity<ErrorResponse> handleDuplicateKey(DuplicateKeyException ex) {
    log.warn("Clave duplicada en MongoDB | status=409 error=conflict mensaje={}", ex.getMessage());
    return build(HttpStatus.CONFLICT, "conflict", "Ya existe un registro con ese identificador único (patente duplicada)");
  }
}

