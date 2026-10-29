package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ImportacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.RubroDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Ubicacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.importador.Importacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class ImportacionMapper {

  private final PersonaHumanaMapper mapperHumana;
  private final PersonaJuridicaMapper mapperJuridica;

  public ImportacionMapper() {
    this(null, null);
  }

  @Autowired
  public ImportacionMapper(PersonaHumanaMapper mapperHumana, PersonaJuridicaMapper mapperJuridica) {
    this.mapperHumana = mapperHumana;
    this.mapperJuridica = mapperJuridica;
  }

  public ImportacionResponse toResponse(Importacion importacion) {
    if (importacion == null) return null;
    return new ImportacionResponse(
      importacion.getId(),
      importacion.getFecha(),
      importacion.getExitos(),
      importacion.getFallos(),
      importacion.obtenerHumanos() != null
          ? importacion.obtenerHumanos().stream().map(this::toResponse).toList()
          : List.of(),
      importacion.obtenerJuridicas() != null
          ? importacion.obtenerJuridicas().stream().map(this::toResponse).toList()
          : List.of()
    );
  }

  public PersonaHumanaResponse toResponse(PersonaHumana persona) {
    if (persona == null) return null;
    if (this.mapperHumana != null) {
      return this.mapperHumana.toResponse(persona);
    }
    return new PersonaHumanaResponse(
      persona.getId(),
      persona.getNombre(),
      persona.getApellido(),
      toResponse(persona.getDocumento()),
      toResponseHumana(persona.obtenerMediosContacto()),
      this.toDTO(persona.getDireccion()),
      persona.getDireccion() != null ? this.toDTO(persona.getDireccion().getUbicacion()) : null,
      persona.getGenero() != null ? persona.getGenero().toString() : null,
      persona.getFechaNacimiento()
    );
  }

  public PersonaJuridicaResponse toResponse(PersonaJuridica persona) {
    if (persona == null) return null;
    if (this.mapperJuridica != null) {
      return this.mapperJuridica.toResponse(persona);
    }
    return new PersonaJuridicaResponse(
      persona.getId(),
      persona.getRazonSocial(),
      persona.getTipo() == null ? null : persona.getTipo().name(),
      toResponse(persona.getDocumento()),
      toResponse(persona.obtenerMediosContacto()),
      toDTO(persona.getDireccion()),
      persona.getDireccion() != null ? toDTO(persona.getDireccion().getUbicacion()) : null,
      persona.getRubro() == null ? null
          : new RubroDTO(persona.getRubro().getNombre(), persona.getRubro().getDescripcion()),
      null
    );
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

  private DocumentoDTO toResponse(Documento documento) {
    if (documento == null) return null;
    return new DocumentoDTO(
      documento.getTipo() != null ? documento.getTipo().name() : null,
      documento.getValor()
    );
  }

  private List<MedioContactoHumanoDTO> toResponseHumana(List<MedioContacto> contactos) {
    if (contactos == null) return List.of();
    return contactos.stream()
      .map(c -> new MedioContactoHumanoDTO(
        c.getTipo() != null ? c.getTipo().name() : null,
        c.getValor(),
        c.isEsPreferido()
      ))
      .toList();
  }

  private List<MedioContactoDTO> toResponse(List<MedioContacto> contactos) {
    if (contactos == null) return List.of();
    return contactos.stream()
      .map(c -> new MedioContactoDTO(
        c.getTipo() != null ? c.getTipo().name() : null,
        c.getValor()
      ))
      .toList();
  }
}
