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
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class ImportacionMapper {
  public ImportacionResponse toResponse(Importacion importacion) {
    return new ImportacionResponse(
      importacion.getId(),
      importacion.getFecha(),
      importacion.getExitos(),
      importacion.getFallos(),
      importacion.obtenerHumanos().stream().map(this::toResponse).toList(),
      importacion.obtenerJuridicas().stream().map(this::toResponse).toList()
    );
  }

  public PersonaHumanaResponse toResponse(PersonaHumana persona) {
    return new PersonaHumanaResponse(
      persona.getId(),
      persona.getNombre(),
      persona.getApellido(),
      toResponse(persona.getDocumento()),
      toResponseHumana(persona.obtenerMediosContacto()),
      this.toDTO(persona.getDireccion()),
      this.toDTO(persona.getDireccion().getUbicacion()),
      persona.getGenero().toString(),
      persona.getFechaNacimiento()
    );
  }

  public PersonaJuridicaResponse toResponse(PersonaJuridica persona) {
    return new PersonaJuridicaResponse(
      persona.getId(),
      persona.getRazonSocial(),
      persona.getTipo() == null ? null : persona.getTipo().name(),
      toResponse(persona.getDocumento()),
      toResponse(persona.obtenerMediosContacto()),
      toDTO(persona.getDireccion()),
      toDTO(persona.getDireccion().getUbicacion()),
      persona.getRubro() == null ? null
          : new RubroDTO(persona.getRubro().getNombre(), persona.getRubro().getDescripcion()),
      null
    );
  }

  public DireccionDTO toDTO(Direccion direccion){
    return new DireccionDTO(
      direccion.getCalle(),
      direccion.getAltura(),
      direccion.getCiudad(),
      direccion.getProvincia(),
      direccion.getPais()
    );
  }

  public UbicacionDTO toDTO(Ubicacion ubicacion){
    return new UbicacionDTO(
      ubicacion.getLatitud(),
      ubicacion.getLongitud()
    );
  }

  private DocumentoDTO toResponse(Documento documento) {
    return new DocumentoDTO(documento.getTipo().name(), documento.getValor());
  }

  private List<MedioContactoHumanoDTO> toResponseHumana(List<MedioContacto> contactos) {
    return contactos.stream()
      .map(c -> new MedioContactoHumanoDTO(c.getTipo().name(), c.getValor(), c.isEsPreferido()))
      .toList();
  }

  private List<MedioContactoDTO> toResponse(List<MedioContacto> contactos) {
    return contactos.stream()
      .map(c -> new MedioContactoDTO(c.getTipo().name(), c.getValor()))
      .toList();
  }
}
