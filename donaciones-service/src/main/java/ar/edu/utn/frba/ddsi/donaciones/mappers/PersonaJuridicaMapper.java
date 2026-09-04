package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ReferenciaExternaRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.MedioContactoEntidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaResponseDTO;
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
  public PersonaJuridica toEntity(PersonaJuridicaCreateRequestDTO request, UbicacionDTO ubicacionDTO) {
    return new PersonaJuridica(
      request.razonSocial(),
      toEntity(request.documento()),
      TipoPersonaJuridica.valueOf(request.tipo()),
      toEntity(request.rubro()),
      toEntityContactos(request.contactos()),
      toEntityRepresentantes(request.representantes()),
      toEntity(request.direccion(), ubicacionDTO)
    );
  }

  private Rubro toEntity(RubroDTO rubroDTO) {
    return new Rubro(
      rubroDTO.nombre(),
      rubroDTO.descripcion()
    );
  }

  private List<Representante> toEntityRepresentantes(List<RepresentanteDTO> representantes) {
    if (representantes == null || representantes.isEmpty())
      return new ArrayList<>();

    return representantes.stream()
      .map(dto -> new Representante(
        dto.nombre(),
        dto.apellido(),
        toEntity(dto.medioDeContacto())
      )).toList();
  }

  private MedioContacto toEntity(MedioContactoDTO request) {
    return new MedioContacto(
      request.valor(),
      TipoMedioContacto.valueOf(request.tipo().toUpperCase())
    );
  }

  public PersonaJuridicaResponseDTO toResponse(PersonaJuridica persona) {
    return new PersonaJuridicaResponseDTO(
      persona.getId(),
      persona.getRazonSocial(),
      toResponse(persona.getDocumento()),
      toResponse(persona.obtenerMediosContacto()),
      toResponse(persona.getDireccion()),
      toResponse(persona.getDireccion().getUbicacion())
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

  public List<MedioContacto> toEntityContactos(List<MedioContactoDTO> contactos) {
    if (contactos == null || contactos.isEmpty()) {
      return new ArrayList<>();
    }

    return contactos.stream()
            .map(dto -> new MedioContacto(dto.valor(), TipoMedioContacto.valueOf(dto.tipo()), false))
            .toList();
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

  private DocumentoDTO toResponse(Documento documento) {
    return new DocumentoDTO(documento.getTipo().name(), documento.getValor());
  }

  private List<MedioContactoDTO> toResponse(List<MedioContacto> contactos) {
    return contactos.stream()
            .map(c -> new MedioContactoDTO(c.getTipo().name(), c.getValor()))
            .toList();
  }

  public DireccionDTO toResponse(Direccion direccion){
    return new DireccionDTO(
      direccion.getCalle(),
      direccion.getAltura(),
      direccion.getCiudad(),
      direccion.getProvincia(),
      direccion.getPais()
    );
  }

  public UbicacionDTO toResponse(Ubicacion ubicacion){
    return new UbicacionDTO(
      ubicacion.getLatitud(),
      ubicacion.getLongitud()
    );
  }

  public PersonaJuridica toEntityImportada(PersonaJuridicaResponseDTO juridicaDTO) {
    return new PersonaJuridica(
      juridicaDTO.razonSocial(),
      this.toEntity(juridicaDTO.documento()),
      this.toEntityContactos(juridicaDTO.contactos())
    );
  }
}