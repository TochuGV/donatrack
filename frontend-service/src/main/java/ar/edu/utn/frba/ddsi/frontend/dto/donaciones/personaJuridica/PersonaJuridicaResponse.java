package ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaJuridica;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaDonante.MedioContactoDTO;
import java.util.List;

public record PersonaJuridicaResponse(
        Long id,
        String razonSocial,
        DocumentoDTO documento,
        List<MedioContactoDTO> contactos,
        DireccionDTO direccion,
        UbicacionDTO ubicacion
){}