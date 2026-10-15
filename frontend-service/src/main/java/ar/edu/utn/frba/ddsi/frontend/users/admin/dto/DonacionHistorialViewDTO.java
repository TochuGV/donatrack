package ar.edu.utn.frba.ddsi.frontend.users.admin.dto;

public record DonacionHistorialViewDTO(
    Long id,
    String codigo,
    String descripcion,
    String categoria,
    String subcategoria,
    Integer cantidad,
    String unidadMedida,
    String donante,
    String estadoRaw,
    String estadoLabel,
    String estadoBadgeClass,
    String fechaRegistro,
    boolean puedeEditar
) {}
