package ar.edu.utn.frba.ddsi.frontend.utils;

public final class ImagenesUrl {
  private static final String DEFAULT_PUBLIC_BASE_URL = "/uploads";
  private static volatile String publicBaseUrl = DEFAULT_PUBLIC_BASE_URL;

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
      return url;
    }
    String t = url.trim();
    boolean usable = t.startsWith("http://") || t.startsWith("https://")
        || t.startsWith("/") || t.startsWith("data:");
    if (usable) {
      return t;
    }
    String base = publicBaseUrl;
    return base.endsWith("/") ? base + t : base + "/" + t;
  }
}
