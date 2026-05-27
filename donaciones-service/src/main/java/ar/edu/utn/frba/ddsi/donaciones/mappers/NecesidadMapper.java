package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.CategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.SubcategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import org.springframework.stereotype.Component;

@Component
public class NecesidadMapper {
  public NecesidadResponseDTO toResponse(Necesidad necesidad) {

    return new NecesidadResponseDTO(
        necesidad.getId(),
        necesidad.getCantidadObjetivo(),
        necesidad.getSubCategoria(),
        necesidad.getDescripcion(),
        necesidad.getPeriodo()
    );
  }

  public Necesidad toEntity(NecesidadCreateRequestDTO request, EntidadBeneficiaria entidad) {
    Subcategoria subcategoria = this.toEntity(request.subcategoria());

    return new Necesidad(
        null,
        subcategoria,
        request.descripcion(),
        request.periodo(),
        true,
        request.cantidadObjetivo(),
        entidad
    );
  }

  public Subcategoria toEntity(SubcategoriaDTO request) {
    Categoria categoria = this.toEntity(request.categoria());
    return new Subcategoria(
        request.nombre(),
        categoria,
        request.subCategoriaId()
    );
  }

  public Categoria toEntity(CategoriaDTO request) {
    return new Categoria(
        request.nombre(),
        request.tipoDeProducto(),
        request.categoriaId()
    );
  }
}
