package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ReferenciaExternaRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PersonaHumanaMapper {
  public PersonaHumana toEntity(PersonaHumanaCreateRequestDTO request) {
    return new PersonaHumana(
      request.nombre(),
      request.apellido(),
      toEntity(request.documento()),
      toEntity(request.contactos())
    );
  }

  public PersonaHumanaResponseDTO toResponse(PersonaHumana persona) {
    return new PersonaHumanaResponseDTO(
      persona.getId(),
      persona.getNombre(),
      persona.getApellido(),
      toResponse(persona.getDocumento()),
      toResponse(persona.obtenerMediosContacto())
    );
  }

  public ReferenciaExternaRequestDTO toDTO (PersonaHumana persona) {
    return new ReferenciaExternaRequestDTO(
      persona.getId(),
      "HUMANA",
      persona.getNombre(),
      this.toResponse(persona.obtenerMedioContactoPreferido())
    );
  }

  private MedioContactoDTO toResponse (MedioContacto medioContacto) {
    return new MedioContactoDTO(
      medioContacto.getTipo().toString(),
      medioContacto.getValor()
    );
  }

  private Documento toEntity(DocumentoDTO dto) {
    return new Documento(TipoDocumento.valueOf(dto.tipo()), dto.numero());
  }

  public List<MedioContacto> toEntity(List<MedioContactoHumanoDTO> contactos) { // TODO: Revisar que este método sea público, ya que se necesita para actualizar los medios de contacto.
    if (contactos == null || contactos.isEmpty()) {
      return new ArrayList<>();
    }

    return contactos.stream()
            .map(dto -> new MedioContacto(dto.valor(), TipoMedioContacto.valueOf(dto.tipo()), dto.esPreferido()))
            .toList();
  }

  private DocumentoDTO toResponse(Documento documento) {
    return new DocumentoDTO(documento.getTipo().name(), documento.getValor());
  }

  private List<MedioContactoHumanoDTO> toResponse(List<MedioContacto> contactos) {
    return contactos.stream()
            .map(c -> new MedioContactoHumanoDTO(c.getTipo().name(), c.getValor(), c.isEsPreferido()))
            .toList();
  }
}