package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.MedioContactoEntidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Pais;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class EntidadBeneficiariaMapper {
  public EntidadBeneficiariaResponseDTO toResponse(EntidadBeneficiaria entidad) {
    return new EntidadBeneficiariaResponseDTO(
        entidad.getId(),
        entidad.getRazonSocial(),
        entidad.getDireccion(),
        entidad.getTelefono(),
        entidad.obtenerRepresentantes()
    );
  }


  public EntidadBeneficiaria toEntity(EntidadBeneficiariaCreateRequestDTO request) {
    if (request.representantes() == null) {
      throw new IllegalArgumentException("Necesita agregar si o si un representante");
    }

    List<Representante> representantes = request.representantes().stream()
        .map(this::toEntity)
        .collect(Collectors.toCollection(ArrayList::new));

    return new EntidadBeneficiaria(
        null,
        request.razonSocial(),
        toDireccion(request.direccion()),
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

  public MedioContacto toEntity(MedioContactoEntidadDTO request) {
    return new MedioContacto(
        request.valor(),
        TipoMedioContacto.valueOf(request.tipo().toUpperCase()),
        request.esPreferido()
    );
  }

  private Direccion toDireccion(DireccionDTO dto) {
    return new Direccion(dto.pais(), dto.provincia(), dto.ciudad(), dto.calle(), dto.altura(), dto.piso(), dto.departamento(), dto.codigoPostal());
  }
}
