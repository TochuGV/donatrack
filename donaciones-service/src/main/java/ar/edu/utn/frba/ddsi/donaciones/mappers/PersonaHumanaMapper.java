package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ReferenciaExternaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Ubicacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.TipoDocumento;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PersonaHumanaMapper {
  public PersonaHumana toEntity(PersonaHumanaCreateRequest request, UbicacionDTO ubicacionDTO) {
    return new PersonaHumana(
      request.nombre(),
      request.apellido(),
      request.fechaNacimiento(),
      toEntity(request.documento()),
      Genero.valueOf(request.genero()),
      toEntity(request.direccion(), ubicacionDTO),
      toEntity(request.contactos())
    );
  }

  public PersonaHumanaResponse toResponse(PersonaHumana persona) {
    return new PersonaHumanaResponse(
      persona.getId(),
      persona.getNombre(),
      persona.getApellido(),
      toResponse(persona.getDocumento()),
      toResponse(persona.obtenerMediosContacto()),
      this.toDTO(persona.getDireccion()),
      persona.getDireccion() == null ? null : this.toDTO(persona.getDireccion().getUbicacion()),
      persona.getGenero() == null ? null : persona.getGenero().toString(),
      persona.getFechaNacimiento()
    );
  }

  public ReferenciaExternaRequest toDTO (PersonaHumana persona) {
    return new ReferenciaExternaRequest(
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

  public DireccionDTO toDTO(Direccion direccion){
    if (direccion == null) return null;
    return new DireccionDTO(
      direccion.getCalle(),
      direccion.getAltura(),
      direccion.getCiudad(),
      direccion.getProvincia(),
      direccion.getPais()
    );
  }

  public UbicacionDTO toDTO(Ubicacion ubicacion){
    if (ubicacion == null) return null;
    return new UbicacionDTO(
      ubicacion.getLatitud(),
      ubicacion.getLongitud()
    );
  }

  public Direccion toEntity(DireccionDTO direccion, UbicacionDTO ubicacion){
    return new Direccion(
      toEntity(ubicacion),
      direccion.calle(),
      direccion.altura(),
      direccion.ciudad(),
      direccion.provincia(),
      direccion.pais()
    );
  }

  public Ubicacion toEntity(UbicacionDTO ubicacion){
    return new Ubicacion(
      ubicacion.latitud(),
      ubicacion.longitud()
    );
  }

  public PersonaHumana toEntityImportada(PersonaHumanaResponse humanaDTO) {
    return new PersonaHumana(
      humanaDTO.nombre(),
      humanaDTO.apellido(),
      this.toEntity(humanaDTO.documento()),
      this.toEntity(humanaDTO.contactos())
    );
  }
}