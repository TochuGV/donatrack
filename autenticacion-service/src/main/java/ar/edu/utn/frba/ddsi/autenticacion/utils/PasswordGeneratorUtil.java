package ar.edu.utn.frba.ddsi.autenticacion.utils;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class PasswordGeneratorUtil {
  private static final String CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
  private static final int LENGTH = 12;
  private final SecureRandom random = new SecureRandom();

  public String generate() {
    StringBuilder password = new StringBuilder(LENGTH);
    for (int i = 0; i < LENGTH; i++) {
      password.append(CHARACTERS.charAt(this.random.nextInt(CHARACTERS.length())));
    }
    return password.toString();
  }
}
