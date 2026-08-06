package ar.edu.utn.frba.ddsi.notificaciones.events;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.DestinatarioEvent;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.donaciones.*;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.incentivos.*;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.logistica.*;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificadorService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificacionesListener {
  private final NotificadorService notificadorService;
  private final NotificacionesEventMapper mapper;
  private final GeneradorMensajes generador;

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
    System.err.println(generador.generar(evento));
  }
  
  private void notificar(DestinatarioEvent destinatario, String mensaje) {
    notificadorService.notificar(this.mapper.toEntity(destinatario), mensaje);
  }
}
