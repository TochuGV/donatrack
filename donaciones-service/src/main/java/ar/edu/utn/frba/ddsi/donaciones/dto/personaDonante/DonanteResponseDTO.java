package ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante;

public record DonanteResponseDTO(
        Long id,
        String nombre, // Nombre genérico, para uno es el nombre y para el otro es la razón social.
        String documento,
        String contactoPrincipal,
        String tipoDonante // "HUMANA" o "JURIDICA"
) {}