package ar.edu.utn.frba.ddsi.donaciones.exceptions;

public class BadGatewayException extends RuntimeException {
  public BadGatewayException(String message) {
    super(message);
  }
}
