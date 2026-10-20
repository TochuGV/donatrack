package ar.edu.utn.frba.ddsi.frontend.web.admin.dto;

public record DonanteBusquedaDTO(
    Long id,
    String tipo, // "HUMANA" o "JURIDICA"
    String nombreCompleto,
    String documento,
    String contacto
) {
  public String textoBusqueda() {
    return (nombreCompleto + " " + (documento != null ? documento : "") + " " + (contacto != null ? contacto : "")).toLowerCase();
  }
}
