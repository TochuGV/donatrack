package ar.edu.utn.frba.ddsi.notificaciones.events;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.donaciones.DonacionAsignadaDonanteEvent;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.donaciones.DonacionAsignadaEntidadEvent;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.donaciones.DonanteInactivoEvent;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.donaciones.MensajeBienvenidaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.incentivos.CategoriaCambiadaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.incentivos.MisionCumplidaEvent;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.logistica.*;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class GeneradorMensajes {
  public String generar(DonanteInactivoEvent evento) {
    return "¡No has realizado donaciones en los últimos 20 dias! ¡Te extrañamos!";
  }

  public String generar(DonacionAsignadaEntidadEvent evento) {
    return "Se les ha asignado una nueva donación para cubrir la necesidad: " + evento.descripcionNecesidad(); // TODO: No necesitaría la donación en particular?
  }

  public String generar(DonacionAsignadaDonanteEvent evento) {
    return "Una donación fue asignada a: " + evento.razonSocialEntidad(); // TODO: No necesitaría la donación en particular?
  }

  public String generar(MisionCumplidaEvent evento) {
    return "¡Felicidades! Completaste la misión: " + evento.nombreMision();
  }

  public String generar(CategoriaCambiadaEvent evento) {
    return "¡Excelente! Ascendiste a categoría: " + evento.nombreNuevaCategoria();
  }

  public String generar(InicioDeRutaDonanteEvent evento) {
    return String.format(
      "¡El camión ya inició su recorrido! Tus donaciones (%s) están en camino. Podés seguir el trayecto en: %s",
      donaciones(evento.donaciones()),
      enlace(evento.enlaceSeguimiento())
    );
  }

  public String generar(InicioDeRutaEntidadBeneficiariaEvent evento) {
    return String.format(
      "¡El camión ya inició su recorrido! Las donaciones (%s) van en camino a su establecimiento. Podés seguir el trayecto en: %s",
      donaciones(evento.donaciones()),
      enlace(evento.enlaceSeguimiento())
    );
  }

  public String generar(EntregaExitosaDonanteEvent evento) {
    return String.format(
      "¡La entrega fue recibida! Tu entrega (#%d) con destino a %s fue completada correctamente. Entidad beneficiaria: %s. Donaciones entregadas: (%s). Comprobante: %s",
      evento.entrega().id(), // FIXME: Está bien utilizar el atributo ID en este caso?
      destino(evento.entrega()),
      evento.entidadBeneficiaria(),
      donaciones(evento.donaciones()),
      comprobante(evento.comprobante())
    );
  }

  public String generar(EntregaExitosaEntidadBeneficiariaEvent evento) {
    return String.format(
      "¡Recibiste una entrega! La entrega (#%d) con destino a %s fue recibida correctamente. Donante: %s. Donaciones recibidas: (%s). Comprobante: %s",
      evento.entrega().id(), // FIXME: Está bien utilizar el atributo ID en este caso?
      destino(evento.entrega()),
      evento.donante(),
      donaciones(evento.donaciones()),
      comprobante(evento.comprobante())
    );
  }

  public String generar(EntregaNoSatisfactoriaDonanteEvent evento) {
    return String.format(
      "No se pudo completar la entrega (#%d) con destino a %s. Tus donaciones afectadas: (%s). Motivo: %s",
      evento.entrega().id(), // FIXME: Está bien utilizar el atributo ID en este caso?
      destino(evento.entrega()),
      donaciones(evento.donaciones()),
      evento.motivo()
    );
  }

  public String generar(EntregaNoSatisfactoriaEntidadBeneficiariaEvent evento) {
    return String.format(
      "No se pudo completar la entrega (#%d) con destino a %s. Las donaciones esperadas: (%s). Motivo: %s",
      evento.entrega().id(), // FIXME: Está bien utilizar el atributo ID en este caso?
      destino(evento.entrega()),
      donaciones(evento.donaciones()),
      evento.motivo()
    );
  }

  public String generar(EntregaNoSatisfactoriaAdminEvent evento) {
    return String.format(
      "ALERTA: Entrega fallida (#%d) con destino a %s. Motivo: %s",
      evento.entrega().id(), // Acá está bien utilizar el ID, ya que le llega a un administrador.
      destino(evento.entrega()),
      evento.motivo()
    );
  }

  public String generar(MensajeBienvenidaEvent evento) {
    return String.format(
      "Bienvenido a la plataforma de DonaTrack!\nEstas son sus credenciales:\nUsuario: %s\nContraseña: %s",
      evento.nombre(),
      evento.contrasenia()
    );
  }

  private String donaciones(List<DonacionEvent> donaciones) {
    return donaciones.stream()
      .map(donacion -> "#" + donacion.id())
      .collect(Collectors.joining(", "));
  }

  private String destino(EntregaEvent entrega) {
    return entrega.destino().calle(); // FIXME: Por ahora solo es la calle.
  }

  private String enlace(String enlaceSeguimiento) {
    return enlaceSeguimiento != null ? enlaceSeguimiento : "Enlace no disponible";
  }

  private String comprobante(ComprobanteEntregaEvent comprobante) {
    if (comprobante == null) return "N/A";
    String hora = LocalTime.parse(comprobante.hora()).format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    String fechaHora = comprobante.fecha() + " " + hora;
    String camionResponsable = (comprobante.camion() != null) ? comprobante.camion().patente() : "Desconocido"; // FIXME: Por ahora solo es la patente.
    return String.format("%s (Camión: %s)", fechaHora, camionResponsable);
  }
}
