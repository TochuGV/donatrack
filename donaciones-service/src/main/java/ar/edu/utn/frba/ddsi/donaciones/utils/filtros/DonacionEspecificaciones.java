package ar.edu.utn.frba.ddsi.donaciones.utils.filtros;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.RegistroEstadoDonacion;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import java.util.Objects;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class DonacionEspecificaciones {

  public static Specification<DonacionSegmentada> conIdDonante(Long idDonante, String tipo) {
    return (root, query, cb) -> {
      if (idDonante == null) return cb.conjunction();

      // Navegamos hacia el Lote de Donación
      Join<Object, Object> loteJoin = root.join("loteDonacion");

      if(Objects.equals(tipo, "HUMANA")){
        return cb.equal(loteJoin.get("donanteHumano").get("id"), idDonante);
      }else{
        return cb.equal(loteJoin.get("donanteJuridico").get("id"), idDonante);
      }
    };
  }

  public static Specification<DonacionSegmentada> conCategoria(Long idCategoria) {
    return (root, query, cb) -> idCategoria == null ?
      cb.conjunction() :
      cb.equal(root.get("subCategoria").get("categoria").get("id"), idCategoria);
  }

  public static Specification<DonacionSegmentada> conSubcategoria(Long idSubcategoria) {
    return (root, query, cb) -> idSubcategoria == null ?
        cb.conjunction() :
        cb.equal(root.get("subCategoria").get("id"), idSubcategoria);
  }

  public static Specification<DonacionSegmentada> conNecesidad(Long idNecesidad) {
    return (root, query, cb) -> idNecesidad == null ?
        cb.conjunction() :
        cb.equal(root.get("necesidadAsignada").get("id"), idNecesidad);
  }

  public static Specification<DonacionSegmentada> conEntidad(Long idEntidad) {
    return (root, query, cb) -> idEntidad == null ?
        cb.conjunction() :
        // Navegamos desde la Donacion hacia la Necesidad para llegar a la Entidad
        cb.equal(root.get("necesidadAsignada").get("entidadBeneficiaria").get("id"), idEntidad);
  }

  public static Specification<DonacionSegmentada> creadaDesde(LocalDateTime desde) {
    return (root, query, cb) -> desde == null ?
        cb.conjunction() :
        cb.greaterThanOrEqualTo(root.get("loteDonacion").get("fechaRegistro"), desde);
  }

  public static Specification<DonacionSegmentada> creadaHasta(LocalDateTime hasta) {
    return (root, query, cb) -> hasta == null ?
        cb.conjunction() :
        cb.lessThanOrEqualTo(root.get("loteDonacion").get("fechaRegistro"), hasta);
  }

  public static Specification<DonacionSegmentada> conEstadoActual(EstadoDonacion estado) {
    return (root, query, cb) -> {
      if (estado == null) return cb.conjunction();

      Join<DonacionSegmentada, RegistroEstadoDonacion> historialJoin = root.join("historialEstadosDonacion");

      // El estado es el actual si coincide y su fecha de finalización es NULL
      return cb.and(
          cb.equal(historialJoin.get("estadoDonacion"), estado),
          cb.isNull(historialJoin.get("fechaDeFinalizacion"))
      );
    };
  }

  public static Specification<DonacionSegmentada> conTexto(String texto) {
    return (root, query, cb) -> {
      if (texto == null || texto.isBlank()) return cb.conjunction();

      String escaped = texto.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
      String pattern = "%" + escaped.toLowerCase(java.util.Locale.ROOT) + "%";

      Join<Object, Object> loteJoin = root.join("loteDonacion", jakarta.persistence.criteria.JoinType.LEFT);
      Join<Object, Object> humanoJoin = loteJoin.join("donanteHumano", jakarta.persistence.criteria.JoinType.LEFT);
      Join<Object, Object> juridicoJoin = loteJoin.join("donanteJuridico", jakarta.persistence.criteria.JoinType.LEFT);
      Join<Object, Object> subcatJoin = root.join("subCategoria", jakarta.persistence.criteria.JoinType.LEFT);

      jakarta.persistence.criteria.Predicate idMatch = cb.disjunction();
      String cleanIdStr = texto.trim().replace("#", "").replace("DS-", "").replace("ds-", "");
      try {
        Long idBuscado = Long.parseLong(cleanIdStr);
        idMatch = cb.equal(root.get("id"), idBuscado);
      } catch (NumberFormatException ignored) {}

      return cb.or(
          cb.like(cb.lower(loteJoin.get("descripcion")), pattern),
          cb.like(cb.lower(humanoJoin.get("nombre")), pattern),
          cb.like(cb.lower(humanoJoin.get("apellido")), pattern),
          cb.like(cb.lower(juridicoJoin.get("razonSocial")), pattern),
          cb.like(cb.lower(subcatJoin.get("nombre")), pattern),
          idMatch
      );
    };
  }

  public static Specification<DonacionSegmentada> conEstadoActualDesde(EstadoDonacion estado, LocalDateTime desde) {
    return (root, query, cb) -> {
      if (estado == null) return cb.conjunction();

      Join<DonacionSegmentada, RegistroEstadoDonacion> historialJoin = root.join("historialEstadosDonacion");

      Predicate estadoActivo = cb.and(
          cb.equal(historialJoin.get("estadoDonacion"), estado),
          cb.isNull(historialJoin.get("fechaDeFinalizacion"))
      );

      if (desde == null) {
        return estadoActivo;
      }

      return cb.and(
          estadoActivo,
          cb.greaterThanOrEqualTo(historialJoin.get("fechaDeRegistro"), desde)
      );
    };
  }

  public static Specification<DonacionSegmentada> paraEntidadBeneficiaria(Long entidadId) {
    return (root, query, cb) -> entidadId == null
        ? cb.conjunction()
        : cb.equal(root.get("necesidadAsignada").get("entidadBeneficiaria").get("id"), entidadId);
  }

}