package ar.edu.utn.frba.ddsi.notificaciones.events;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.DestinatarioEvent;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.donaciones.*;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.incentivos.*;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.logistica.*;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificadorService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificacionesListener {
  private final NotificadorService notificadorService;
  private final GeneradorMensajes generador;
  private static final Logger logger = LoggerFactory.getLogger(NotificacionesListener.class);

  @RabbitListener(queues = "${donatrack.events.queues.inactividad}")
  public void onDonanteInactivo(DonanteInactivoEvent evento) {
    notificar(evento.destinatario(), generador.generar(evento));
  }

  @RabbitListener(queues = "${donatrack.events.queues.asignacion-entidad}")
  public void onAsignacionEntidadBeneficiaria(DonacionAsignadaEntidadEvent evento) {
    notificar(evento.destinatario(), generador.generar(evento));
  }

  @RabbitListener(queues = "${donatrack.events.queues.asignacion-donante}")
  public void onAsignacionDonante(DonacionAsignadaDonanteEvent evento) {
    notificar(evento.destinatario(), generador.generar(evento));
  }

  @RabbitListener(queues = "${donatrack.events.queues.mision-cumplida}")
  public void onMisionCumplida(MisionCumplidaEvent evento) {
    notificar(evento.destinatario(), generador.generar(evento));
  }

  @RabbitListener(queues = "${donatrack.events.queues.cambio-categoria}")
  public void onCambioCategoria(CategoriaCambiadaEvent evento) {
    notificar(evento.destinatario(), generador.generar(evento));
  }

  @RabbitListener(queues = "${donatrack.events.queues.ruta-inicio-donante}")
  public void onInicioRutaDonante(InicioDeRutaDonanteEvent evento) {
    notificar(evento.destinatario(), generador.generar(evento));
  }

  @RabbitListener(queues = "${donatrack.events.queues.ruta-inicio-entidad-beneficiaria}")
  public void onInicioRutaEntidadBeneficiaria(InicioDeRutaEntidadBeneficiariaEvent evento) {
    notificar(evento.destinatario(), generador.generar(evento));
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-exitosa-donante}")
  public void onEntregaExitosaDonante(EntregaExitosaDonanteEvent evento) {
    notificar(evento.destinatario(), generador.generar(evento));
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-exitosa-entidad-beneficiaria}")
  public void onEntregaExitosaEntidadBeneficiaria(EntregaExitosaEntidadBeneficiariaEvent evento) {
    notificar(evento.destinatario(), generador.generar(evento));
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-no-satisfactoria-donante}")
  public void onEntregaNoSatisfactoriaDonante(EntregaNoSatisfactoriaDonanteEvent evento) {
    notificar(evento.destinatario(), generador.generar(evento));
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-no-satisfactoria-entidad-beneficiaria}")
  public void onEntregaNoSatisfactoriaEntidadBeneficiaria(EntregaNoSatisfactoriaEntidadBeneficiariaEvent evento) {
    notificar(evento.destinatario(), generador.generar(evento));
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-no-satisfactoria-admin}")
  public void onEntregaNoSatisfactoriaAdmin(EntregaNoSatisfactoriaAdminEvent evento) {
    // TODO: Se podrían incluir el listado donaciones que no fueron entregadas.
    // Actualmente no hay destinatario/medio incluido en este evento.
    logger.warn("Entrega no satisfactoria para administrador: {}", generador.generar(evento));
  }

  @RabbitListener(queues = "${donatrack.events.queues.mensaje-bienvenida-donante}")
  public void onMensajeBienvenidaDonante(MensajeBienvenidaEvent evento) {
    notificar(evento.destinatario(), generador.generar(evento));
  }

  @RabbitListener(queues = "${donatrack.events.queues.mensaje-bienvenida-entidad}")
  public void onMensajeBienvenidaEntidad(MensajeBienvenidaEvent evento) {
    notificar(evento.destinatario(), generador.generar(evento));
  }
  
  private void notificar(DestinatarioEvent destinatario, String mensaje) {
    logger.info("Notificando a un destinatario de tipo {} con id {}: {}", destinatario.tipoDestinatario(), destinatario.id(), mensaje);
    notificadorService.notificar(destinatario, mensaje);
  }
}
