package ar.edu.utn.frba.ddsi.notificaciones.models.repositories;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.DestinatarioId;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoDestinatario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DestinatarioRepository extends JpaRepository<Destinatario, DestinatarioId> {
  List<Destinatario> findByIdTipoDestinatario(TipoDestinatario tipoDestinatario);
}
