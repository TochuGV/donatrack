package ar.edu.utn.frba.ddsi.frontend.utils;

public final class ImagenesUrl {
  private static final String PREFIJO_UPLOADS = "/uploads/";

  private ImagenesUrl() {}

  public static String normalizar(String url) {
    if (url == null || url.isBlank()) return url;
    String t = url.trim();
    boolean usable = t.startsWith("http://") || t.startsWith("https://")
            || t.startsWith("/") || t.startsWith("data:");
    return usable ? t : PREFIJO_UPLOADS + t;
  }
}
