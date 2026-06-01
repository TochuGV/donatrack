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
            this.toSubcategoriaDTO(necesidad.getSubcategoria()),
            necesidad.getDescripcion(),
            necesidad.getPeriodo() != null ? necesidad.getPeriodo().toString() : null,
            this.toEntidadBeneficiariaDTO(necesidad.getEntidadBeneficiaria())
    );
  }

  private EntidadBeneficiariaDTO toEntidadBeneficiariaDTO(EntidadBeneficiaria entidadBeneficiaria) {
    return new EntidadBeneficiariaDTO(
            entidadBeneficiaria.getId(),
            entidadBeneficiaria.getRazonSocial()
    );
  }

  public Necesidad toEntity(NecesidadCreateRequestDTO request, EntidadBeneficiaria entidad) {
    return new Necesidad(
            this.toEntity(request.subcategoria()),
            request.descripcion(),
            request.periodo() != null ? Periodo.valueOf(request.periodo().toUpperCase()) : null,
            request.cantidadObjetivo(),
            entidad
    );
  }
  //TODO: PUEDE QUE HAYA QUE SACAR ESTOS MAPPERS
  public Subcategoria toEntity(SubcategoriaDTO request) {
    Categoria categoria = this.toEntity(request.categoria());
    return new Subcategoria(
        request.nombre(),
        categoria
    );
  }

  public Categoria toEntity(CategoriaDTO request) {
    return new Categoria(
            request.nombre(),
            TipoDeProducto.valueOf(request.tipoDeProducto().toString())
    );
  }

  public SubcategoriaDTO toSubcategoriaDTO(Subcategoria subcategoria) {
    return new SubcategoriaDTO(
            subcategoria.getNombre(),
            this.toCategoriaDTO(subcategoria.getCategoria())
    );
  }

  private CategoriaDTO toCategoriaDTO(Categoria categoria) {
    return new CategoriaDTO(
            categoria.getNombre(),
            categoria.getTipoDeProducto()
    );
  }
}
