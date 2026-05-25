package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class EntidadBeneficiariaMapper {
  public EntidadResponseDTO toResponse(EntidadBeneficiaria entidad) {
    return new EntidadResponseDTO(
        entidad.getEntidadId(),
        entidad.getRazonSocial(),
        entidad.getDireccion(),
        entidad.getTelefono(),
        entidad.obtenerRepresentantes()
    );
  }


  public EntidadBeneficiaria toEntity(EntidadCreateRequest request) {
    if (request.representantes() == null) {
      throw new IllegalArgumentException("Necesita agregar si o si un representante");
    }

    List<Representante> representantes = request.representantes().stream().map(this::toEntity).toList();

    return new EntidadBeneficiaria(
        0L,
        request.razonSocial(),
        request.direccion(),
        request.telefono(),
        representantes
    );
  }

  public Representante toEntity(RepresentanteDTO request) {

    MedioContacto medioContacto = this.toEntity(request.medioDeContacto());

    return new Representante(
        request.nombre(),
        request.apellido(),
        medioContacto
    );
  }

  public MedioContacto toEntity(MedioContactoDTO request) {
    return new MedioContacto(
        request.valor(),
        TipoMedioContacto.valueOf(request.tipo().toUpperCase()),
        request.esPreferido()
    );
  }
}
