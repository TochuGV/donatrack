package ar.edu.utn.frba.ddsi.donaciones.exceptions;

public class BadGateWayException extends RuntimeException {
  public BadGateWayException(String message) {
    super(message);
  }
}
