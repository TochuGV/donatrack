package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PersonaJuridicaMapper {
  public PersonaJuridica toEntity(PersonaJuridicaCreateRequestDTO request) {
    return new PersonaJuridica(
            request.razonSocial(),
            toDocumento(request.documento()),
            toMediosContacto(request.contactos())
    );
  }

  public PersonaJuridicaResponseDTO toResponse(PersonaJuridica persona) {
    return new PersonaJuridicaResponseDTO(
            persona.getId(),
            persona.getRazonSocial(),
            persona.getTipo().name(), // 'name()' sirve para convertir un valor de un 'enum' a un texto plano.
            toDocumentoDTO(persona.getDocumento()),
            toMediosContactoDTO(persona.obtenerMediosContacto())
    );
  }

  private Documento toDocumento(DocumentoDTO dto) {
    return new Documento(TipoDocumento.valueOf(dto.tipo()), dto.numero());
  }

  public List<MedioContacto> toMediosContacto(List<MedioContactoDTO> contactos) {
    if (contactos == null || contactos.isEmpty()) {
      return new ArrayList<>();
    }

    return contactos.stream()
            .map(dto -> new MedioContacto(dto.valor(), TipoMedioContacto.valueOf(dto.tipo()), dto.esPreferido()))
            .toList();
  }

  private DocumentoDTO toDocumentoDTO(Documento documento) {
    return new DocumentoDTO(documento.getTipo().name(), documento.getValor());
  }

  private List<MedioContactoDTO> toMediosContactoDTO(List<MedioContacto> contactos) {
    return contactos.stream()
            .map(c -> new MedioContactoDTO(c.getTipo().name(), c.getValor(), c.isEsPreferido()))
            .toList();
  }
}