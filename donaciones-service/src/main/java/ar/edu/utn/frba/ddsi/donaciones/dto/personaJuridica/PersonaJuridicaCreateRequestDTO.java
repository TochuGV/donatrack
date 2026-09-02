package ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;

import java.util.List;

public record PersonaJuridicaCreateRequestDTO(
        String razonSocial,
        DocumentoDTO documento,
        String tipo,
        RubroDTO rubro,
        List<MedioContactoDTO> contactos,
        List<RepresentanteDTO> representantes,
        DireccionDTO direccion
) {}