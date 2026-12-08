package ar.edu.utn.frba.ddsi.frontend.utils;

import java.util.regex.Pattern;

public final class ImagenesUrl {
  private static final String DEFAULT_PUBLIC_BASE_URL = "/uploads";
  private static volatile String publicBaseUrl = DEFAULT_PUBLIC_BASE_URL;

  // Whitelist estricta:
  // 1) KEY: clave relativa (ej. "bienes/uuid.png", "entregas/uuid.webp") o legacy de un segmento ("uuid.jpg")
  private static final Pattern KEY_PATTERN =
      Pattern.compile("^(?!.*\\.\\.)(?:[a-zA-Z0-9_-]+/)*[a-zA-Z0-9_][a-zA-Z0-9_.-]*$");
  // 2) PATH: ruta relativa al origen con un solo "/" inicial, sin ".." ni "//" ni barras invertidas ni whitespace
  private static final Pattern PATH_PATTERN =
      Pattern.compile("^(?!.*\\.\\.)(?!.*//)/[a-zA-Z0-9_./-]+$");
  // 3) HTTPS: URL https:// estricta, sin "..", sin barras invertidas, sin espacios ni caracteres de control
  private static final Pattern HTTPS_PATTERN =
      Pattern.compile("^(?!.*\\.\\.)https://[a-zA-Z0-9](?:[a-zA-Z0-9.-]*[a-zA-Z0-9])?(?::[0-9]{1,5})?(?:/[a-zA-Z0-9._~/%@!$&'()*+,;=:-]*)?(?:\\?[a-zA-Z0-9._~/%@!$&'()*+,;=:-]*)?$");

  private ImagenesUrl() {}

  public static void configurarPublicBaseUrl(String baseUrl) {
    if (baseUrl == null || baseUrl.isBlank()) {
      publicBaseUrl = DEFAULT_PUBLIC_BASE_URL;
      return;
    }
    String limpia = baseUrl.trim();
    while (limpia.endsWith("/") && limpia.length() > 1) {
      limpia = limpia.substring(0, limpia.length() - 1);
    }
    publicBaseUrl = limpia;
  }

  public static String obtenerPublicBaseUrl() {
    return publicBaseUrl;
  }

  public static String normalizar(String url) {
    if (url == null || url.isBlank()) {
      return null;
    }
    String t = url.trim();
    String base = publicBaseUrl;
    String prefijoBase = base.endsWith("/") ? base : base + "/";

    // 4) Prefijo publicBaseUrl + clave válida (garantiza idempotencia incluso con http://localhost:10000 en Azurite)
    if (t.startsWith(prefijoBase)) {
      String resto = t.substring(prefijoBase.length());
      if (KEY_PATTERN.matcher(resto).matches()) {
        return t;
      }
      return null;
    }

    if (HTTPS_PATTERN.matcher(t).matches()) {
      return t;
    }

    if (PATH_PATTERN.matcher(t).matches()) {
      return t;
    }

    if (KEY_PATTERN.matcher(t).matches()) {
      return prefijoBase + t;
    }

    return null;
  }
}
