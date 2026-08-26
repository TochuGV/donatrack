package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ReferenciaExternaRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PersonaJuridicaMapper {
  public PersonaJuridica toEntity(PersonaJuridicaCreateRequestDTO request) {
    return new PersonaJuridica(
      request.razonSocial(),
      toEntity(request.documento()),
      toEntity(request.contactos())
    );
  }

  public PersonaJuridicaResponseDTO toResponse(PersonaJuridica persona) {
    return new PersonaJuridicaResponseDTO(
      persona.getId(),
      persona.getRazonSocial(),
      toResponse(persona.getDocumento()),
      toResponse(persona.obtenerMediosContacto())
    );
  }

  public ReferenciaExternaRequestDTO toDTO(PersonaJuridica persona) {
    return new ReferenciaExternaRequestDTO(
      persona.getId(),
      "JURIDICA",
      persona.getRazonSocial(),
      this.toResponse(persona.obtenerMediosContacto().getFirst())
      );
  }

  private MedioContactoDTO toResponse(MedioContacto medioContacto) {
    return new MedioContactoDTO(
      medioContacto.getTipo().toString(),
      medioContacto.getValor()
    );
  }

  private Documento toEntity(DocumentoDTO dto) {
    return new Documento(TipoDocumento.valueOf(dto.tipo()), dto.numero());
  }

  public List<MedioContacto> toEntity(List<MedioContactoDTO> contactos) {
    if (contactos == null || contactos.isEmpty()) {
      return new ArrayList<>();
    }

    return contactos.stream()
            .map(dto -> new MedioContacto(dto.valor(), TipoMedioContacto.valueOf(dto.tipo()), false))
            .toList();
  }

  private DocumentoDTO toResponse(Documento documento) {
    return new DocumentoDTO(documento.getTipo().name(), documento.getValor());
  }

  private List<MedioContactoDTO> toResponse(List<MedioContacto> contactos) {
    return contactos.stream()
            .map(c -> new MedioContactoDTO(c.getTipo().name(), c.getValor()))
            .toList();
  }
}