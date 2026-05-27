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

@Component
public class NecesidadMapper {
  public NecesidadResponseDTO toResponse(Necesidad necesidad) {
    return new NecesidadResponseDTO(
        necesidad.getId(),
        necesidad.getCantidadObjetivo(),
        this.toSubcategoriaDTO(necesidad.getSubCategoria()),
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
    Subcategoria subcategoria = this.toEntity(request.subcategoria());

    return new Necesidad(
        null,
        subcategoria,
        request.descripcion(),
        request.periodo() != null ? Periodo.valueOf(request.periodo().toUpperCase()) : null,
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
        null //TODO: No esta bien instanciar con el Id, es tarea del repo
    );
  }

  public Categoria toEntity(CategoriaDTO request) {
    return new Categoria(
        request.nombre(),
        TipoDeProducto.valueOf(request.tipoDeProducto().toUpperCase()),
        null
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
        categoria.getTipoDeProducto().toString()
    );
  }
}
