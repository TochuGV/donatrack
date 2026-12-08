package ar.edu.utn.frba.ddsi.frontend.web.admin.dto;

public record DonacionHistorialViewDTO(
    Long id,
    String codigo,
    String descripcion,
    String categoria,
    String subcategoria,
    Integer cantidad,
    Double pesoTotal,
    String unidadMedida,
    String pesoConUnidad,
    String donante,
    String estadoRaw,
    String estadoLabel,
    String estadoBadgeClass,
    String fechaRegistro,
    boolean puedeEditar,
    String fotoUrl
) {}
