package ar.edu.utn.frba.ddsi.frontend.donaciones.dto.personaJuridica;

import ar.edu.utn.frba.ddsi.frontend.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.frontend.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.frontend.donaciones.dto.personaDonante.MedioContactoDTO;
import java.util.List;

public record PersonaJuridicaResponse(
        Long id,
        String razonSocial,
        DocumentoDTO documento,
        List<MedioContactoDTO> contactos,
        DireccionDTO direccion,
        UbicacionDTO ubicacion
){}