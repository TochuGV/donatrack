package ar.edu.utn.frba.ddsi.autenticacion.exceptions;

public class UnauthorizedException extends RuntimeException {
  public UnauthorizedException(String message) {
    super(message);
  }
}
