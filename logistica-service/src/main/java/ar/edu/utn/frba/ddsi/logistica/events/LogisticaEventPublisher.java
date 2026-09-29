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
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class LogisticaEventPublisher {
  private final RabbitTemplate rabbitTemplate;
  private final String exchange;
  private final String rutaInicioDonanteRoutingKey;
  private final String rutaInicioEntidadBeneficiariaRoutingKey;
  private final String entregaExitosaDonanteRoutingKey;
  private final String entregaExitosaEntidadBeneficiariaRoutingKey;
  private final String entregaNoSatisfactoriaDonanteRoutingKey;
  private final String entregaNoSatisfactoriaEntidadBeneficiariaRoutingKey;
  private final String entregaNoSatisfactoriaAdminRoutingKey;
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
    this.mapper = mapper;
  }

  public void publicarNotificacionInicioRuta(Ruta ruta){
    String enlaceSeguimiento = ruta.getEnlaceSeguimiento();
    List<Donacion> donacionesTotales = ruta.obtenerParadas().stream()
      .map(Parada::getEntregaAsociada)
      .flatMap(entrega -> entrega.obtenerDonaciones().stream())
      .toList();

    Map<Contacto, List<Donacion>> donantes = donacionesTotales.stream()
      .collect(Collectors.groupingBy(Donacion::getDonante));

    Map<Contacto, List<Donacion>> entidadesBeneficiarias = donacionesTotales.stream()
      .collect(Collectors.groupingBy(Donacion::getEntidadBeneficiaria));

    donantes.forEach((donante, donaciones) -> {
      InicioDeRutaDonanteEvent event = this.mapper.toInicioDeRutaDonanteEvent(donante, donaciones, enlaceSeguimiento);
      try {
        this.rabbitTemplate.convertAndSend(exchange, rutaInicioDonanteRoutingKey, event);
      } catch (AmqpException e) {
        throw new ServiceUnavailableException("Hubo un error enviando el evento de inicio de ruta para los donantes a RabbitMQ: ", e);
      }
    });

    entidadesBeneficiarias.forEach((entidad, donaciones) -> {
      InicioDeRutaEntidadBeneficiariaEvent event = this.mapper.toInicioDeRutaEntidadBeneficiariaEvent(entidad, donaciones, enlaceSeguimiento);
      try {
        this.rabbitTemplate.convertAndSend(exchange, rutaInicioEntidadBeneficiariaRoutingKey, event);
      } catch (AmqpException e) {
        throw new ServiceUnavailableException("Hubo un error enviando el evento de inicio de ruta para las entidades beneficiarias a RabbitMQ: ", e);
      }
    });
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
        throw new ServiceUnavailableException("Hubo un error enviando el evento de entrega exitosa para los donantes a RabbitMQ: ", e);
      }
    });

    entidadesBeneficiarias.forEach((entidad, donaciones) -> {
      EntregaExitosaEntidadBeneficiariaEvent event = this.mapper.toEntregaExitosaEntidadBeneficiariaEvent(entrega, ruta, entidad, donaciones);
      try {
        this.rabbitTemplate.convertAndSend(exchange, entregaExitosaEntidadBeneficiariaRoutingKey, event);
      } catch (AmqpException e) {
        throw new ServiceUnavailableException("Hubo un error enviando el evento de entrega exitosa para las entidades beneficiarias a RabbitMQ: ", e);
      }
    });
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
        throw new ServiceUnavailableException("Hubo un error enviando el evento de entrega fallida al donante: " , e);
      }
    });

    entidadesBeneficiarias.forEach((entidad, donaciones) -> {
      EntregaNoSatisfactoriaEntidadBeneficiariaEvent event = this.mapper.toEntregaNoSatisfactoriaEntidadBeneficiariaEvent(entrega, entidad, donaciones, motivo);
      try {
        this.rabbitTemplate.convertAndSend(exchange, entregaNoSatisfactoriaEntidadBeneficiariaRoutingKey, event);
      } catch (AmqpException e) {
        throw new ServiceUnavailableException("Hubo un error enviando el evento de entrega fallida a la entidad beneficiaria: " , e);
      }
    });

    EntregaNoSatisfactoriaAdminEvent event = this.mapper.toEntregaNoSatisfactoriaAdminEvent(entrega, motivo);
    try {
      this.rabbitTemplate.convertAndSend(exchange, entregaNoSatisfactoriaAdminRoutingKey, event);
    } catch (AmqpException e) {
      throw new ServiceUnavailableException("Hubo un error enviando la alerta de entrega fallida a los administradores: " , e);
    }
  }
}
