package ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;

import java.util.List;

public record PersonaJuridicaResponse(
        Long id,
        String razonSocial,
        String tipo,
        DocumentoDTO documento,
        List<MedioContactoDTO> contactos,
        DireccionDTO direccion,
        UbicacionDTO ubicacion,
        RubroDTO rubro,
        List<RepresentanteDTO> representantes
){}