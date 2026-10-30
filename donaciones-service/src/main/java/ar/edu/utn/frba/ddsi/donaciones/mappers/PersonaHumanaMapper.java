package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.DonanteActivacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ReferenciaExternaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaImportadaRequest;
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
      request.genero() != null ? Genero.valueOf(request.genero()) : null,
      request.direccion() != null ? toEntity(request.direccion(), ubicacionDTO) : null,
      toEntity(request.contactos())
    );
  }

  public PersonaHumana toEntity(PersonaHumanaImportadaRequest request) {
    return new PersonaHumana(
      request.nombre(),
      request.apellido(),
      toEntity(request.documento()),
      toEntity(request.contactos())
    );
  }

  public PersonaHumanaResponse toResponse(PersonaHumana persona) {
    if (persona == null) return null;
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

  public DonanteActivacionResponse toActivacionResponse(PersonaHumana persona) {
    if (persona == null) {
      return new DonanteActivacionResponse(false, "HUMANA", null, false, null, null, null, null, null, List.of());
    }
    String tipoDoc = persona.getDocumento() != null && persona.getDocumento().getTipo() != null
        ? persona.getDocumento().getTipo().name() : "DNI";
    String numDoc = persona.getDocumento() != null ? persona.getDocumento().getValor() : null;

    List<MedioContactoHumanoDTO> contactos = persona.obtenerMediosContacto().stream()
        .map(m -> new MedioContactoHumanoDTO(
            m.getTipo() != null ? m.getTipo().name() : "CORREO",
            m.getValor(),
            m.isEsPreferido()
        ))
        .toList();

    return new DonanteActivacionResponse(
        true,
        "HUMANA",
        persona.getId(),
        persona.getUsuarioId() != null,
        persona.getNombre(),
        persona.getApellido(),
        null,
        tipoDoc,
        numDoc,
        contactos
    );
  }

  public ReferenciaExternaRequest toDTO (PersonaHumana persona) {
    if (persona == null) return null;
    return new ReferenciaExternaRequest(
      persona.getId(),
      "HUMANA",
      persona.getNombre(),
      this.toResponse(persona.obtenerMedioContactoPreferido())
    );
  }

  private MedioContactoDTO toResponse (MedioContacto medioContacto) {
    if (medioContacto == null) return null;
    return new MedioContactoDTO(
      medioContacto.getTipo() != null ? medioContacto.getTipo().toString() : null,
      medioContacto.getValor()
    );
  }

  private Documento toEntity(DocumentoDTO dto) {
    if (dto == null) return null;
    return new Documento(dto.tipo() != null ? TipoDocumento.valueOf(dto.tipo()) : null, dto.numero());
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
    if (documento == null) return null;
    return new DocumentoDTO(
      documento.getTipo() != null ? documento.getTipo().name() : null,
      documento.getValor()
    );
  }

  private List<MedioContactoHumanoDTO> toResponse(List<MedioContacto> contactos) {
    if (contactos == null) return List.of();
    return contactos.stream()
            .map(c -> new MedioContactoHumanoDTO(
              c.getTipo() != null ? c.getTipo().name() : null,
              c.getValor(),
              c.isEsPreferido()
            ))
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
    if (direccion == null) return null;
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
    if (ubicacion == null) return null;
    return new Ubicacion(
      ubicacion.latitud(),
      ubicacion.longitud()
    );
  }

  public PersonaHumana toEntityImportada(PersonaHumanaResponse humanaDTO) {
    if (humanaDTO == null) return null;
    PersonaHumana persona = new PersonaHumana(
      humanaDTO.nombre(),
      humanaDTO.apellido(),
      this.toEntity(humanaDTO.documento()),
      this.toEntity(humanaDTO.contactos())
    );
    persona.setId(humanaDTO.id());
    return persona;
  }
}
