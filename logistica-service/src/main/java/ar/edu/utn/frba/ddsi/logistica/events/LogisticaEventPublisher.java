package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaExitosaDonanteEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaExitosaEntidadBeneficiariaEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaNoSatisfactoriaAdminEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaNoSatisfactoriaDonanteEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaNoSatisfactoriaEntidadBeneficiariaEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.InicioDeRutaDonanteEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.InicioDeRutaEntidadBeneficiariaEvent;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ServiceUnavailableException;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Parada;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
public class LogisticaEventPublisher {
  private static final String RUTA_MAPA_SEGUIMIENTO_DONANTE = "/donantes/mapa-seguimiento";
  private static final String RUTA_MAPA_SEGUIMIENTO_ENTIDAD = "/entidades-beneficiarias/mapa-seguimiento";
  private static final String RUTA_ADMIN_DONACIONES_FALLIDAS = "/admin/historial-donaciones?estado=ENTREGA_FALLIDA";

  private final RabbitTemplate rabbitTemplate;
  private final String exchange;
  private final String rutaInicioDonanteRoutingKey;
  private final String rutaInicioEntidadBeneficiariaRoutingKey;
  private final String entregaExitosaDonanteRoutingKey;
  private final String entregaExitosaEntidadBeneficiariaRoutingKey;
  private final String entregaNoSatisfactoriaDonanteRoutingKey;
  private final String entregaNoSatisfactoriaEntidadBeneficiariaRoutingKey;
  private final String entregaNoSatisfactoriaAdminRoutingKey;
  private final String frontendBaseUrl;
  private final LogisticaEventMapper mapper;

  public LogisticaEventPublisher(
    RabbitTemplate rabbitTemplate,
    @Value("${donatrack.events.exchange}") String exchange,
    @Value("${donatrack.events.routing-keys.ruta-inicio.donante}") String rutaInicioDonanteRoutingKey,
    @Value("${donatrack.events.routing-keys.ruta-inicio.entidad-beneficiaria}") String rutaInicioEntidadBeneficiariaRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-exitosa.donante}") String entregaExitosaDonanteRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-exitosa.entidad-beneficiaria}") String entregaExitosaEntidadBeneficiariaRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-no-satisfactoria.donante}") String entregaNoSatisfactoriaDonanteRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-no-satisfactoria.entidad-beneficiaria}") String entregaNoSatisfactoriaEntidadBeneficiariaRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-no-satisfactoria.admin}") String entregaNoSatisfactoriaAdminRoutingKey,
    @Value("${donatrack.frontend.base-url:https://donatrack.northcentralus.cloudapp.azure.com}") String frontendBaseUrl,
    LogisticaEventMapper mapper
    ) {
    this.rabbitTemplate = rabbitTemplate;
    this.exchange = exchange;
    this.rutaInicioDonanteRoutingKey = rutaInicioDonanteRoutingKey;
    this.rutaInicioEntidadBeneficiariaRoutingKey = rutaInicioEntidadBeneficiariaRoutingKey;
    this.entregaExitosaDonanteRoutingKey = entregaExitosaDonanteRoutingKey;
    this.entregaExitosaEntidadBeneficiariaRoutingKey = entregaExitosaEntidadBeneficiariaRoutingKey;
    this.entregaNoSatisfactoriaDonanteRoutingKey = entregaNoSatisfactoriaDonanteRoutingKey;
    this.entregaNoSatisfactoriaEntidadBeneficiariaRoutingKey = entregaNoSatisfactoriaEntidadBeneficiariaRoutingKey;
    this.entregaNoSatisfactoriaAdminRoutingKey = entregaNoSatisfactoriaAdminRoutingKey;
    this.frontendBaseUrl = frontendBaseUrl.replaceAll("/+$", "");
    this.mapper = mapper;
  }

  public void publicarNotificacionInicioRuta(Ruta ruta){
    String enlaceSeguimientoDonante = this.frontendBaseUrl + RUTA_MAPA_SEGUIMIENTO_DONANTE;
    String enlaceSeguimientoEntidad = this.frontendBaseUrl + RUTA_MAPA_SEGUIMIENTO_ENTIDAD;
    List<Donacion> donacionesTotales = ruta.obtenerParadas().stream()
      .map(Parada::getEntregaAsociada)
      .flatMap(entrega -> entrega.obtenerDonaciones().stream())
      .toList();

    Map<Contacto, List<Donacion>> donantes = donacionesTotales.stream()
      .collect(Collectors.groupingBy(Donacion::getDonante));

    Map<Contacto, List<Donacion>> entidadesBeneficiarias = donacionesTotales.stream()
      .collect(Collectors.groupingBy(Donacion::getEntidadBeneficiaria));

    donantes.forEach((donante, donaciones) -> {
      InicioDeRutaDonanteEvent event = this.mapper.toInicioDeRutaDonanteEvent(donante, donaciones, enlaceSeguimientoDonante);
      try {
        this.rabbitTemplate.convertAndSend(exchange, rutaInicioDonanteRoutingKey, event);
      } catch (AmqpException e) {
        log.error("Error publicando evento en RabbitMQ | tipo=ruta_inicio_donante rutaId={}", ruta.getId(), e);
        throw new ServiceUnavailableException("Hubo un error enviando el evento de inicio de ruta para los donantes a RabbitMQ: ", e);
      }
    });

    entidadesBeneficiarias.forEach((entidad, donaciones) -> {
      InicioDeRutaEntidadBeneficiariaEvent event = this.mapper.toInicioDeRutaEntidadBeneficiariaEvent(entidad, donaciones, enlaceSeguimientoEntidad);
      try {
        this.rabbitTemplate.convertAndSend(exchange, rutaInicioEntidadBeneficiariaRoutingKey, event);
      } catch (AmqpException e) {
        log.error("Error publicando evento en RabbitMQ | tipo=ruta_inicio_entidad rutaId={}", ruta.getId(), e);
        throw new ServiceUnavailableException("Hubo un error enviando el evento de inicio de ruta para las entidades beneficiarias a RabbitMQ: ", e);
      }
    });
    log.info("Eventos de inicio de ruta publicados en RabbitMQ | rutaId={} donantes={} entidades={}",
      ruta.getId(), donantes.size(), entidadesBeneficiarias.size());
  }

  public void publicarNotificacionEntregaExitosa(Entrega entrega, Ruta ruta) {
    Map<Contacto, List<Donacion>> donantes = entrega.obtenerDonaciones().stream()
      .collect(Collectors.groupingBy(Donacion::getDonante));

    Map<Contacto, List<Donacion>> entidadesBeneficiarias = entrega.obtenerDonaciones().stream()
      .collect(Collectors.groupingBy(Donacion::getEntidadBeneficiaria));

    donantes.forEach((donante, donaciones) -> {
      EntregaExitosaDonanteEvent event = this.mapper.toEntregaExitosaDonanteEvent(entrega, ruta, donante, donaciones);
      try {
        this.rabbitTemplate.convertAndSend(exchange, entregaExitosaDonanteRoutingKey, event);
      } catch (AmqpException e) {
        log.error("Error publicando evento en RabbitMQ | tipo=entrega_exitosa_donante entregaId={}", entrega.getId(), e);
        throw new ServiceUnavailableException("Hubo un error enviando el evento de entrega exitosa para los donantes a RabbitMQ: ", e);
      }
    });

    entidadesBeneficiarias.forEach((entidad, donaciones) -> {
      EntregaExitosaEntidadBeneficiariaEvent event = this.mapper.toEntregaExitosaEntidadBeneficiariaEvent(entrega, ruta, entidad, donaciones);
      try {
        this.rabbitTemplate.convertAndSend(exchange, entregaExitosaEntidadBeneficiariaRoutingKey, event);
      } catch (AmqpException e) {
        log.error("Error publicando evento en RabbitMQ | tipo=entrega_exitosa_entidad entregaId={}", entrega.getId(), e);
        throw new ServiceUnavailableException("Hubo un error enviando el evento de entrega exitosa para las entidades beneficiarias a RabbitMQ: ", e);
      }
    });
    log.info("Eventos de entrega exitosa publicados en RabbitMQ | entregaId={} donantes={} entidades={}",
      entrega.getId(), donantes.size(), entidadesBeneficiarias.size());
  }

  public void publicarNotificacionEntregaNoSatisfactoria(Entrega entrega, String motivo) {
    Map<Contacto, List<Donacion>> donantes = entrega.obtenerDonaciones().stream()
      .collect(Collectors.groupingBy(Donacion::getDonante));

    Map<Contacto, List<Donacion>> entidadesBeneficiarias = entrega.obtenerDonaciones().stream()
      .collect(Collectors.groupingBy(Donacion::getEntidadBeneficiaria));

    donantes.forEach((donante, donaciones) -> {
      EntregaNoSatisfactoriaDonanteEvent event = this.mapper.toEntregaNoSatisfactoriaDonanteEvent(entrega, donante, donaciones, motivo);
      try {
        this.rabbitTemplate.convertAndSend(exchange, entregaNoSatisfactoriaDonanteRoutingKey, event);
      } catch (AmqpException e) {
        log.error("Error publicando evento en RabbitMQ | tipo=entrega_no_satisfactoria_donante entregaId={}", entrega.getId(), e);
        throw new ServiceUnavailableException("Hubo un error enviando el evento de entrega fallida al donante: " , e);
      }
    });

    entidadesBeneficiarias.forEach((entidad, donaciones) -> {
      EntregaNoSatisfactoriaEntidadBeneficiariaEvent event = this.mapper.toEntregaNoSatisfactoriaEntidadBeneficiariaEvent(entrega, entidad, donaciones, motivo);
      try {
        this.rabbitTemplate.convertAndSend(exchange, entregaNoSatisfactoriaEntidadBeneficiariaRoutingKey, event);
      } catch (AmqpException e) {
        log.error("Error publicando evento en RabbitMQ | tipo=entrega_no_satisfactoria_entidad entregaId={}", entrega.getId(), e);
        throw new ServiceUnavailableException("Hubo un error enviando el evento de entrega fallida a la entidad beneficiaria: " , e);
      }
    });

    String enlaceGestionAdmin = this.frontendBaseUrl + RUTA_ADMIN_DONACIONES_FALLIDAS;
    EntregaNoSatisfactoriaAdminEvent event = this.mapper.toEntregaNoSatisfactoriaAdminEvent(
      entrega,
      entrega.obtenerDonaciones(),
      motivo,
      enlaceGestionAdmin
    );
    try {
      this.rabbitTemplate.convertAndSend(exchange, entregaNoSatisfactoriaAdminRoutingKey, event);
    } catch (AmqpException e) {
      log.error("Error publicando evento en RabbitMQ | tipo=entrega_no_satisfactoria_admin entregaId={}", entrega.getId(), e);
      throw new ServiceUnavailableException("Hubo un error enviando la alerta de entrega fallida a los administradores: " , e);
    }
    log.warn("Eventos de entrega no satisfactoria publicados en RabbitMQ | entregaId={} donantes={} entidades={} motivo={}",
      entrega.getId(), donantes.size(), entidadesBeneficiarias.size(), motivo);
  }
}
