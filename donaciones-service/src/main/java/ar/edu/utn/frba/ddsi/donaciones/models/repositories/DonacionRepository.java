package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.MetricasDonanteDonacionesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.landing.DonacionImpactoResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DonacionRepository extends
    JpaRepository<DonacionSegmentada, Long>,
    JpaSpecificationExecutor<DonacionSegmentada> {

  @Query("""
      SELECT new ar.edu.utn.frba.ddsi.donaciones.dto.landing.DonacionImpactoResponse(
          d.id,
          c.nombre,
          s.nombre,
          SUM(ib.cantidad),
          COALESCE(NULLIF(d.foto.urlFoto, ''), MAX(NULLIF(ib.bien.foto.urlFoto, ''))),
          e.razonSocial
      )
      FROM DonacionSegmentada d
      JOIN d.subCategoria s
      JOIN s.categoria c
      JOIN d.bienesAsociados ib
      JOIN d.historialEstadosDonacion h
      LEFT JOIN d.necesidadAsignada n
      LEFT JOIN n.entidadBeneficiaria e
      WHERE h.estadoDonacion = :estado
        AND h.fechaDeFinalizacion IS NULL
        AND h.fechaDeRegistro >= :desde
      GROUP BY d.id, c.nombre, s.nombre, d.foto.urlFoto, e.razonSocial, h.fechaDeRegistro, n.periodo
      HAVING COALESCE(NULLIF(d.foto.urlFoto, ''), MAX(NULLIF(ib.bien.foto.urlFoto, ''))) IS NOT NULL
      ORDER BY
        CASE WHEN n.periodo IS NULL THEN 1 ELSE 0 END DESC,
        CASE WHEN NULLIF(d.foto.urlFoto, '') IS NOT NULL THEN 1 ELSE 0 END DESC,
        SUM(ib.cantidad) DESC,
        h.fechaDeRegistro DESC
      """)
  List<DonacionImpactoResponse> buscarImpactoPorEstado(
          @Param("estado") EstadoDonacion estado,
          @Param("desde") LocalDateTime desde,
          Pageable pageable
  );

  default List<DonacionImpactoResponse> findTopDonacionesImpacto(
          LocalDateTime desde, Pageable pageable) {
    return buscarImpactoPorEstado(EstadoDonacion.ENTREGADA, desde, pageable);
  }

  @Query("""
      SELECT d
      FROM DonacionSegmentada d
      LEFT JOIN FETCH d.subCategoria s
      LEFT JOIN FETCH s.categoria c
      JOIN d.necesidadAsignada n
      JOIN d.historialEstadosDonacion h
      WHERE n.entidadBeneficiaria.id = :entidadId
        AND h.estadoDonacion = :estado
        AND h.fechaDeFinalizacion IS NULL
      ORDER BY h.fechaDeRegistro DESC, d.id DESC
      """)
  Slice<DonacionSegmentada> findByEntidadBeneficiariaIdAndEstadoActual(
          @Param("entidadId") Long entidadId,
          @Param("estado") EstadoDonacion estado,
          Pageable pageable
  );

  @Query("""
      SELECT (COUNT(d) > 0)
      FROM DonacionSegmentada d
      JOIN d.necesidadAsignada n
      JOIN n.entidadBeneficiaria e
      WHERE d.id = :donacionId
        AND e.usuarioId = :usuarioId
      """)
  boolean perteneceAEntidadDelUsuario(
          @Param("donacionId") Long donacionId,
          @Param("usuarioId") Long usuarioId
  );

  @Query("""
      SELECT new ar.edu.utn.frba.ddsi.donaciones.dto.donacion.MetricasDonanteDonacionesResponse(
          COUNT(d.id),
          COUNT(DISTINCT e.id)
      )
      FROM DonacionSegmentada d
      JOIN d.loteDonacion l
      LEFT JOIN d.necesidadAsignada n
      LEFT JOIN n.entidadBeneficiaria e
      WHERE l.donanteHumano.id = :donanteId
      """)
  MetricasDonanteDonacionesResponse obtenerMetricasPorDonanteHumano(@Param("donanteId") Long donanteId);

  @Query("""
      SELECT new ar.edu.utn.frba.ddsi.donaciones.dto.donacion.MetricasDonanteDonacionesResponse(
          COUNT(d.id),
          COUNT(DISTINCT e.id)
      )
      FROM DonacionSegmentada d
      JOIN d.loteDonacion l
      LEFT JOIN d.necesidadAsignada n
      LEFT JOIN n.entidadBeneficiaria e
      WHERE l.donanteJuridico.id = :donanteId
      """)
  MetricasDonanteDonacionesResponse obtenerMetricasPorDonanteJuridico(@Param("donanteId") Long donanteId);
}
