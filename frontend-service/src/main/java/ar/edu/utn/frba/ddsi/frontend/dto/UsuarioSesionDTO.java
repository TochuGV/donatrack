package ar.edu.utn.frba.ddsi.frontend.dto;

import lombok.Builder;

@Builder
public record UsuarioSesionDTO(
    Long id,
    String username,
    String nombreCompleto,
    String email,
    String rol,
    String avatarUrl,
    String categoria,
    Integer cantidadNotificaciones,
    boolean autenticado,
    Long donanteId,
    String tipoDonante
) {

  public Long getDonanteId() {
    return donanteId;
  }

  public String getTipoDonante() {
    return tipoDonante;
  }

  public boolean isAutenticado() {
    return autenticado;
  }

  public String getNombreCompleto() {
    return nombreCompleto;
  }

  public String getAvatarUrl() {
    return avatarUrl;
  }

  public String getRol() {
    return rol;
  }

  public String getCategoria() {
    return categoria;
  }

  public Integer getCantidadNotificaciones() {
    return cantidadNotificaciones;
  }

  public String getEmail() {
    return email;
  }

  public String getUsername() {
    return username;
  }

  public Long getId() {
    return id;
  }

  public String getIniciales() {
    if (nombreCompleto == null || nombreCompleto.isBlank()) {
      return "--";
    }
    String[] partes = nombreCompleto.trim().split("\\s+");
    if (partes.length > 1) {
      return (partes[0].substring(0, 1) + partes[1].substring(0, 1)).toUpperCase();
    }
    return partes[0].length() > 1
        ? partes[0].substring(0, 2).toUpperCase()
        : partes[0].substring(0, 1).toUpperCase();
  }

  public String getDashboardUrl() {
    if (rol == null) {
      return "/";
    }
    return switch (rol) {
      case "DONANTE" -> "/donantes/dashboard";
      case "ADMIN" -> "/admin/historial-donaciones";
      case "ENTIDAD_BENEFICIARIA", "ENTIDAD" -> "/entidades-beneficiarias/dashboard";
      default -> "/";
    };
  }

  public String getNotificacionesUrl() {
    if (rol == null) {
      return "/notificaciones";
    }
    return switch (rol) {
      case "DONANTE" -> "/donantes/notificaciones";
      case "ADMIN" -> "/admin/notificaciones";
      case "ENTIDAD_BENEFICIARIA", "ENTIDAD" -> "/entidades-beneficiarias/notificaciones";
      default -> "/notificaciones";
    };
  }

  public String getPerfilUrl() {
    if (rol == null) {
      return null;
    }
    return switch (rol) {
      case "DONANTE" -> "/donantes/perfil";
      case "ADMIN" -> "/admin/perfil";
      case "ENTIDAD_BENEFICIARIA", "ENTIDAD" -> "/entidades-beneficiarias/perfil";
      default -> null;
    };
  }

  public static UsuarioSesionDTO mockDonante() {
    return new UsuarioSesionDTO(
        1L,
        "juanperez",
        "Juan Pérez",
        "juan.perez@donatrack.org.ar",
        "DONANTE",
        "https://i.pravatar.cc/150?img=11",
        "Colaborador",
        3,
        true,
        1L,
        "HUMANA"
    );
  }

  public static UsuarioSesionDTO mockAdmin() {
    return new UsuarioSesionDTO(
        2L,
        "admin",
        "Administrador General",
        "admin@donatrack.org.ar",
        "ADMIN",
        "https://i.pravatar.cc/150?img=68",
        null,
        1,
        true,
        null,
        null
    );
  }

  public static UsuarioSesionDTO mockEntidad() {
    return new UsuarioSesionDTO(
        3L,
        "comedor_sonrisas",
        "Comedor Escobar Sonrisas",
        "contacto@comedorsonrisas.org.ar",
        "ENTIDAD_BENEFICIARIA",
        "https://i.pravatar.cc/150?img=47",
        null,
        3,
        true,
        null,
        null
    );
  }

  public static UsuarioSesionDTO mockPublico() {
    return new UsuarioSesionDTO(
        null,
        null,
        null,
        null,
        "PUBLICO",
        null,
        null,
        0,
        false,
        null,
        null
    );
  }
}
