package ar.edu.utn.frba.ddsi.donaciones.utils.filtros;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.RegistroEstadoDonacion;
import jakarta.persistence.criteria.Join;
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
        // CUIDADO ACÁ: Asumo que usas la fecha del Lote (que es cuando se registró)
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

      // Hacemos el JOIN con la tabla historial
      Join<DonacionSegmentada, RegistroEstadoDonacion> historialJoin = root.join("historialEstadosDonacion");

      // El estado es el actual si coincide y su fecha de finalización es NULL
      return cb.and(
          cb.equal(historialJoin.get("estadoDonacion"), estado),
          cb.isNull(historialJoin.get("fechaDeFinalizacion"))
      );
    };
  }
}