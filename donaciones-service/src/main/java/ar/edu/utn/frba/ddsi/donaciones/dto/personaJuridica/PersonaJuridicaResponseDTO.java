package ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;

import java.util.List;

public record PersonaJuridicaResponseDTO(
        Long id,
        String razonSocial,
        DocumentoDTO documento,
        List<MedioContactoDTO> contactos,
        DireccionDTO direccion,
        UbicacionDTO ubicacion
){}