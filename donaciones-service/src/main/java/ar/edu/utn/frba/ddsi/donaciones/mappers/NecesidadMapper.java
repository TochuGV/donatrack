package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.CategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.SubcategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.TipoDeProducto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class NecesidadMapper {
  public NecesidadResponseDTO toResponse(Necesidad necesidad) {
    return new NecesidadResponseDTO(
        necesidad.getId(),
        necesidad.getCantidadObjetivo(),
        necesidad.getProgresoObjetivo(),
        this.toResponse(necesidad.getSubcategoria()),
        necesidad.getDescripcion(),
        necesidad.getPeriodo() != null ? necesidad.getPeriodo().toString() : null,
        this.toResponse(necesidad.getEntidadBeneficiaria())
    );
  }

  private SubcategoriaDTO toResponse(Subcategoria subcategoria) {
    return new SubcategoriaDTO(
      subcategoria.getNombre(),
      this.toResponse(subcategoria.getCategoria())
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

  public Necesidad toEntity(NecesidadCreateRequestDTO request, EntidadBeneficiaria entidad, Subcategoria subcategoria) {
    return new Necesidad(
        subcategoria,
        request.descripcion(),
        request.periodo() != null ? Periodo.valueOf(request.periodo().toUpperCase()) : null,
        request.cantidadObjetivo(),
        entidad
    );
  }
}
