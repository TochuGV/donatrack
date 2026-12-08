package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante.MedioContactoDTO;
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