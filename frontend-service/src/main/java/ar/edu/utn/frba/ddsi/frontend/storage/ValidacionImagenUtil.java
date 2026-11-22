package ar.edu.utn.frba.ddsi.frontend.storage;

import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ValidacionImagenUtil {

  private static final Map<String, ResultadoValidacion> MIME_PERMITIDOS = Map.of(
      "image/jpeg", new ResultadoValidacion("image/jpeg", ".jpg"),
      "image/jpg", new ResultadoValidacion("image/jpeg", ".jpg"),
      "image/png", new ResultadoValidacion("image/png", ".png"),
      "image/webp", new ResultadoValidacion("image/webp", ".webp")
  );

  private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of(
      ".jpg", ".jpeg", ".png", ".webp"
  );

  private ValidacionImagenUtil() {}

  public record ResultadoValidacion(String contentType, String extension) {}

  public static ResultadoValidacion validar(MultipartFile archivo, long maxSizeBytes) {
    if (archivo == null || archivo.isEmpty()) {
      throw new IllegalArgumentException("No se seleccionó ninguna imagen para subir.");
    }

    if (maxSizeBytes > 0 && archivo.getSize() > maxSizeBytes) {
      long maxMb = Math.max(1L, maxSizeBytes / (1024L * 1024L));
      throw new IllegalArgumentException(
          "La imagen supera el tamaño máximo permitido de " + maxMb + " MB. Elegí un archivo más liviano."
      );
    }

    String rawContentType = archivo.getContentType();
    if (rawContentType == null || rawContentType.isBlank()) {
      throw new IllegalArgumentException("Formato de imagen no válido. Subí un archivo JPG, PNG o WebP.");
    }

    String normalizedContentType = rawContentType.trim().toLowerCase(Locale.ROOT);
    ResultadoValidacion resultado = MIME_PERMITIDOS.get(normalizedContentType);
    if (resultado == null) {
      throw new IllegalArgumentException("Formato de imagen no válido. Subí un archivo JPG, PNG o WebP.");
    }

    String originalFilename = archivo.getOriginalFilename();
    if (originalFilename != null && originalFilename.contains(".")) {
      String ext = originalFilename.substring(originalFilename.lastIndexOf('.')).trim().toLowerCase(Locale.ROOT);
      if (!EXTENSIONES_PERMITIDAS.contains(ext)) {
        throw new IllegalArgumentException("La extensión del archivo no es válida. Subí una imagen JPG, PNG o WebP.");
      }
    }

    return resultado;
  }
}
