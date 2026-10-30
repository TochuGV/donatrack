package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.DonanteActivacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ReferenciaExternaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaImportadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.RubroDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Ubicacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.Rubro;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.TipoPersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PersonaJuridicaMapper {
  public PersonaJuridica toEntity(PersonaJuridicaCreateRequest request, UbicacionDTO ubicacionDTO) {
    return new PersonaJuridica(
      request.razonSocial(),
      toEntity(request.documento()),
      request.tipo() != null ? TipoPersonaJuridica.valueOf(request.tipo()) : null,
      toEntity(request.rubro()),
      toEntityContactos(request.contactos()),
      toEntityRepresentantes(request.representantes()),
      request.direccion() != null ? toEntity(request.direccion(), ubicacionDTO) : null
    );
  }

  public PersonaJuridica toEntity(PersonaJuridicaImportadaRequest request) {
    return new PersonaJuridica(
      request.razonSocial(),
      toEntity(request.documento()),
      toEntityContactos(request.contactos())
    );
  }

  public Rubro toEntity(RubroDTO rubroDTO) {
    if (rubroDTO == null) return null;
    return new Rubro(
      rubroDTO.nombre(),
      rubroDTO.descripcion()
    );
  }

  public List<Representante> toEntityRepresentantes(List<RepresentanteDTO> representantes) {
    if (representantes == null || representantes.isEmpty())
      return new ArrayList<>();

    return representantes.stream()
      .map(dto -> new Representante(
        dto.nombre(),
        dto.apellido(),
        toEntity(dto.medioDeContacto())
      )).toList();
  }

  public MedioContacto toEntity(MedioContactoDTO request) {
    if (request == null) return null;
    return new MedioContacto(
      request.valor(),
      TipoMedioContacto.valueOf(request.tipo().toUpperCase())
    );
  }

  public PersonaJuridicaResponse toResponse(PersonaJuridica persona) {
    if (persona == null) return null;
    return new PersonaJuridicaResponse(
      persona.getId(),
      persona.getRazonSocial(),
      persona.getTipo() == null ? null : persona.getTipo().name(),
      toResponse(persona.getDocumento()),
      toResponse(persona.obtenerMediosContacto()),
      toResponse(persona.getDireccion()),
      persona.getDireccion() == null ? null : toResponse(persona.getDireccion().getUbicacion()),
      persona.getRubro() == null ? null : toResponse(persona.getRubro()),
      toResponseRepresentantes(persona.obtenerRepresentantes())
    );
  }

  public DonanteActivacionResponse toActivacionResponse(PersonaJuridica persona) {
    if (persona == null) {
      return new DonanteActivacionResponse(false, "JURIDICA", null, false, null, null, null, null, null, List.of());
    }
    String tipoDoc = persona.getDocumento() != null && persona.getDocumento().getTipo() != null
        ? persona.getDocumento().getTipo().name() : "CUIT";
    String numDoc = persona.getDocumento() != null ? persona.getDocumento().getValor() : null;

    List<MedioContactoHumanoDTO> contactos = persona.obtenerMediosContacto().stream()
        .map(m -> new MedioContactoHumanoDTO(
            m.getTipo() != null ? m.getTipo().name() : "CORREO",
            m.getValor(),
            false
        ))
        .toList();

    return new DonanteActivacionResponse(
        true,
        "JURIDICA",
        persona.getId(),
        persona.getUsuarioId() != null,
        null,
        null,
        persona.getRazonSocial(),
        tipoDoc,
        numDoc,
        contactos
    );
  }

  private RubroDTO toResponse(Rubro rubro) {
    if (rubro == null) return null;
    return new RubroDTO(rubro.getNombre(), rubro.getDescripcion());
  }

  private List<RepresentanteDTO> toResponseRepresentantes(List<Representante> representantes) {
    if (representantes == null || representantes.isEmpty()) {
      return new ArrayList<>();
    }
    return representantes.stream()
        .map(representante -> new RepresentanteDTO(
            representante.getNombre(),
            representante.getApellido(),
            toResponse(representante.getMedioContacto()),
            representante.getId()))
        .toList();
  }

  public ReferenciaExternaRequest toDTO(PersonaJuridica persona) {
    if (persona == null) return null;
    MedioContacto primerContacto = persona.obtenerMediosContacto() != null && !persona.obtenerMediosContacto().isEmpty()
        ? persona.obtenerMediosContacto().getFirst()
        : null;
    return new ReferenciaExternaRequest(
      persona.getId(),
      "JURIDICA",
      persona.getRazonSocial(),
      this.toResponse(primerContacto)
      );
  }

  private MedioContactoDTO toResponse(MedioContacto medioContacto) {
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

  public List<MedioContacto> toEntityContactos(List<MedioContactoDTO> contactos) {
    if (contactos == null || contactos.isEmpty()) {
      return new ArrayList<>();
    }

    return contactos.stream()
            .map(dto -> new MedioContacto(dto.valor(), TipoMedioContacto.valueOf(dto.tipo()), false))
            .toList();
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

  private DocumentoDTO toResponse(Documento documento) {
    if (documento == null) return null;
    return new DocumentoDTO(
      documento.getTipo() != null ? documento.getTipo().name() : null,
      documento.getValor()
    );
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

  public DireccionDTO toResponse(Direccion direccion){
    if (direccion == null) return null;
    return new DireccionDTO(
      direccion.getCalle(),
      direccion.getAltura(),
      direccion.getCiudad(),
      direccion.getProvincia(),
      direccion.getPais()
    );
  }

  public UbicacionDTO toResponse(Ubicacion ubicacion){
    if (ubicacion == null) return null;
    return new UbicacionDTO(
      ubicacion.getLatitud(),
      ubicacion.getLongitud()
    );
  }

  public PersonaJuridica toEntityImportada(PersonaJuridicaResponse juridicaDTO) {
    if (juridicaDTO == null) return null;
    PersonaJuridica persona = new PersonaJuridica(
      juridicaDTO.razonSocial(),
      this.toEntity(juridicaDTO.documento()),
      this.toEntityContactos(juridicaDTO.contactos())
    );
    persona.setId(juridicaDTO.id());
    return persona;
  }
}
