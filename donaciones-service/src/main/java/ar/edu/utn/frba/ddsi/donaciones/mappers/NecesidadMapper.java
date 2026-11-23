package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.CategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.SubcategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;
import org.springframework.stereotype.Component;

@Component
public class NecesidadMapper {
  public NecesidadResponse toResponse(Necesidad necesidad) {
    return new NecesidadResponse(
        necesidad.getId(),
        necesidad.getCantidadObjetivo(),
        necesidad.getProgresoObjetivo(),
        this.toResponse(necesidad.getSubcategoria()),
        necesidad.getDescripcion(),
        necesidad.getPeriodo() != null ? necesidad.getPeriodo().toString() : null,
        this.toResponse(necesidad.getEntidadBeneficiaria()),
        necesidad.getFechaVencimiento()
    );
  }

  private SubcategoriaDTO toResponse(Subcategoria subcategoria) {
    return new SubcategoriaDTO(
        subcategoria.getNombre(),
        this.toResponse(subcategoria.getCategoria()),
        subcategoria.getUnidadDePeso() != null ? subcategoria.getUnidadDePeso().toString() : null
    );
  }

  private CategoriaDTO toResponse(Categoria categoria) {
    return new CategoriaDTO(
      categoria.getNombre(),
      categoria.getTipoDeProducto().toString()
    );
  }

  private EntidadBeneficiariaDTO toResponse(EntidadBeneficiaria entidadBeneficiaria) {
    return new EntidadBeneficiariaDTO(
        entidadBeneficiaria.getId(),
        entidadBeneficiaria.getRazonSocial()
    );
  }

  public Necesidad toEntity(NecesidadCreateRequest request, EntidadBeneficiaria entidad, Subcategoria subcategoria) {
    return new Necesidad(
        subcategoria,
        request.descripcion(),
        request.periodo() != null ? Periodo.valueOf(request.periodo().toUpperCase()) : null,
        request.cantidadObjetivo(),
        entidad
    );
  }
}
