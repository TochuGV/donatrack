package ar.edu.utn.frba.ddsi.notificaciones.models.repositories;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.EstadoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

  @Query("SELECT DISTINCT n FROM Notificacion n " +
      "JOIN n.historialEstadosNotificacion h " +
      "WHERE (:tipo IS NULL OR :idDest IS NULL OR (n.destinatario.id.tipoDestinatario = :tipo AND n.destinatario.id.id = :idDest)) " +
      "AND h.fechaFin IS NULL " +
      "AND h.estado IN :estadosVisibles") // <-- Ahora evalúa contra una lista
  Page<Notificacion> findByDestinatario(
      @Param("tipo") TipoDestinatario tipo,
      @Param("idDest") Long idDest,
      @Param("estadosVisibles") List<EstadoNotificacion> estadosVisibles,
      Pageable pageable
  );
}
