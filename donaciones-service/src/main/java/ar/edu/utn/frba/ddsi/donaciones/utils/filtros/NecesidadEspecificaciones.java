package ar.edu.utn.frba.ddsi.donaciones.utils.filtros;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import org.springframework.data.jpa.domain.Specification;
import java.time.LocalDate;

public class NecesidadEspecificaciones {

  public static Specification<Necesidad> esRecurrente(Boolean recurrente) {
    return (root, query, cb) -> {
      if (recurrente == null) {
        return cb.conjunction();
      }
      return Boolean.TRUE.equals(recurrente)
          ? cb.isNotNull(root.get("periodo"))
          : cb.isNull(root.get("periodo"));
    };
  }

  public static Specification<Necesidad> conFechaFinalizacion(LocalDate fecha) {
    return (root, query, cb) -> fecha == null ?
        cb.conjunction() :
        cb.equal(root.get("fechaFinal"), fecha);
  }

  public static Specification<Necesidad> conFechaVencimiento(LocalDate fecha) {
    return (root, query, cb) -> fecha == null ?
        cb.conjunction() :
        cb.equal(root.get("fechaVencimiento"), fecha);
  }

  public static Specification<Necesidad> estaActiva() {
    return (root, query, cb) -> cb.isNull(root.get("fechaFinal"));
  }

  public static Specification<Necesidad> conEntidad(Long entidadId) {
    return (root, query, cb) -> entidadId == null ?
        cb.conjunction() :
        cb.equal(root.get("entidadBeneficiaria").get("id"), entidadId);
  }

  public static Specification<Necesidad> noEsRecurrenteVencida() {
    return noEsRecurrenteVencida(LocalDate.now());
  }

  public static Specification<Necesidad> noEsRecurrenteVencida(LocalDate fechaReferencia) {
    LocalDate hoy = fechaReferencia != null ? fechaReferencia : LocalDate.now();
    return (root, query, cb) -> cb.or(
        cb.isNull(root.get("periodo")),
        cb.isNull(root.get("fechaVencimiento")),
        cb.greaterThanOrEqualTo(root.get("fechaVencimiento"), hoy),
        cb.isNull(root.get("fechaFinal"))
    );
  }
}