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
    return "¡No hiciste donaciones en los últimos 20 días! ¡Te extrañamos!";
  }

  public String generar(DonacionAsignadaEntidadEvent evento) {
    return "Se les asignó una nueva donación para cubrir la necesidad: " + evento.descripcionNecesidad(); // TODO: No necesitaría la donación en particular?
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
      "¡El camión ya inició su recorrido! Tus donaciones (%s) están en camino.\nPodés seguir el trayecto en: %s",
      donaciones(evento.donaciones()),
      enlace(evento.enlaceSeguimiento())
    );
  }

  public String generar(InicioDeRutaEntidadBeneficiariaEvent evento) {
    return String.format(
      "¡El camión ya inició su recorrido! Las donaciones (%s) van en camino a tu establecimiento.\nPodés seguir el trayecto en: %s",
      donaciones(evento.donaciones()),
      enlace(evento.enlaceSeguimiento())
    );
  }

  public String generar(EntregaExitosaDonanteEvent evento) {
    return String.format(
      "¡Muchas gracias por tu aporte! Tu entrega fue recibida con éxito por %s (%s).\nDonaciones entregadas: %s\nComprobante: %s",
      entidad(evento.entidadBeneficiaria()),
      destino(evento.entrega()),
      donaciones(evento.donaciones()),
      comprobante(evento.comprobante())
    );
  }

  public String generar(EntregaExitosaEntidadBeneficiariaEvent evento) {
    return String.format(
      "¡Recibiste una entrega! La entrega en tu establecimiento (%s) fue recibida correctamente.\nDonante: %s\nDonaciones recibidas: %s\nComprobante: %s",
      destino(evento.entrega()),
      evento.donante() != null && !evento.donante().isBlank() ? evento.donante() : "No informado",
      donaciones(evento.donaciones()),
      comprobante(evento.comprobante())
    );
  }

  public String generar(EntregaNoSatisfactoriaDonanteEvent evento) {
    return String.format(
      "No se pudo concretar la entrega para %s (%s).\nTus donaciones (%s) serán reprogramadas para un próximo traslado.\nMotivo: %s",
      entidad(evento.entidadBeneficiaria()),
      destino(evento.entrega()),
      donaciones(evento.donaciones()),
      evento.motivo()
    );
  }

  public String generar(EntregaNoSatisfactoriaEntidadBeneficiariaEvent evento) {
    return String.format(
      "No se pudo concretar la entrega en tu establecimiento (%s).\nDonaciones asociadas: %s\nMotivo: %s",
      destino(evento.entrega()),
      donaciones(evento.donaciones()),
      evento.motivo()
    );
  }

  public String generar(EntregaNoSatisfactoriaAdminEvent evento) {
    return String.format(
      "ALERTA: Entrega fallida (#%s)\nEntidad beneficiaria: %s (%s)\nDonaciones afectadas: %s\nMotivo: %s\nGestioná el reingreso al depósito en: %s",
      evento.entrega().id(),
      entidad(evento.entidadBeneficiaria()),
      destino(evento.entrega()),
      donaciones(evento.donaciones()),
      evento.motivo(),
      enlace(evento.enlaceGestion())
    );
  }

  public String generar(MensajeBienvenidaEvent evento) {
    return String.format(
      "¡Te damos la bienvenida a DonaTrack!\nEstas son tus credenciales:\nUsuario: %s\nContraseña: %s",
      evento.nombre(),
      evento.contrasenia()
    );
  }

  private String donaciones(List<DonacionEvent> donaciones) {
    if (donaciones == null || donaciones.isEmpty()) {
      return "Sin detalle";
    }
    return donaciones.stream()
      .map(donacion -> "#" + donacion.id())
      .collect(Collectors.joining(", "));
  }

  private String destino(EntregaEvent entrega) {
    if (entrega == null || entrega.destino() == null || entrega.destino().calle() == null || entrega.destino().calle().isBlank()) {
      return "Dirección no disponible";
    }

    DireccionEvent dir = entrega.destino();
    StringBuilder sb = new StringBuilder(dir.calle().trim());
    if (dir.altura() != null) {
      sb.append(" ").append(dir.altura());
    }
    if (dir.ciudad() != null && !dir.ciudad().isBlank()) {
      sb.append(", ").append(dir.ciudad().trim());
    }
    if (dir.provincia() != null && !dir.provincia().isBlank()
        && (dir.ciudad() == null || !dir.provincia().trim().equalsIgnoreCase(dir.ciudad().trim()))) {
      sb.append(", ").append(dir.provincia().trim());
    }
    return sb.toString();
  }

  private String entidad(String entidadBeneficiaria) {
    return (entidadBeneficiaria != null && !entidadBeneficiaria.isBlank())
      ? entidadBeneficiaria
      : "Entidad no informada";
  }

  private String enlace(String enlaceSeguimiento) {
    return (enlaceSeguimiento != null && !enlaceSeguimiento.isBlank())
      ? enlaceSeguimiento
      : "Enlace no disponible";
  }

  private String comprobante(ComprobanteEntregaEvent comprobante) {
    if (comprobante == null) return "N/A";
    String hora = LocalTime.parse(comprobante.hora()).format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    String fechaHora = comprobante.fecha() + " " + hora;
    String camionResponsable = (comprobante.camion() != null) ? comprobante.camion().patente() : "Desconocido"; // FIXME: Por ahora solo es la patente.
    return String.format("%s (Camión: %s)", fechaHora, camionResponsable);
  }
}
