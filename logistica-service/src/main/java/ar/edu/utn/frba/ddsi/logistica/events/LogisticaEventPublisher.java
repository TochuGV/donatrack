package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.events.dto.*;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.MedioContacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Parada;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Direccion;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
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

  public LogisticaEventPublisher(
    RabbitTemplate rabbitTemplate,
    @Value("${donatrack.events.exchange}") String exchange,
    @Value("${donatrack.events.routing-keys.ruta-inicio.donante}") String rutaInicioDonanteRoutingKey,
    @Value("${donatrack.events.routing-keys.ruta-inicio.entidad-beneficiaria}") String rutaInicioEntidadBeneficiariaRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-exitosa.donante}") String entregaExitosaDonanteRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-exitosa.entidad-beneficiaria}") String entregaExitosaEntidadBeneficiariaRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-no-satisfactoria.donante}") String entregaNoSatisfactoriaDonanteRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-no-satisfactoria.entidad-beneficiaria}") String entregaNoSatisfactoriaEntidadBeneficiariaRoutingKey,
    @Value("${donatrack.events.routing-keys.entrega-no-satisfactoria.admin}") String entregaNoSatisfactoriaAdminRoutingKey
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
      InicioDeRutaDonanteEvent event = toInicioDeRutaDonanteEvent(donante, donaciones, enlaceSeguimiento);
      try {
        this.rabbitTemplate.convertAndSend(exchange, rutaInicioDonanteRoutingKey, event);
      } catch (AmqpException e) {
        System.err.println("Hubo un error enviando el evento de inicio de ruta para los donantes a RabbitMQ: " + e.getMessage());
      }
    });

    entidadesBeneficiarias.forEach((entidad, donaciones) -> {
      InicioDeRutaEntidadBeneficiariaEvent event = toInicioDeRutaEntidadBeneficiariaEvent(entidad, donaciones, enlaceSeguimiento);
      try {
        this.rabbitTemplate.convertAndSend(exchange, rutaInicioEntidadBeneficiariaRoutingKey, event);
      } catch (AmqpException e) {
        System.err.println("Hubo un error enviando el evento de inicio de ruta para las entidades beneficiarias a RabbitMQ: " + e.getMessage());
      }
    });
  }

  public void publicarNotificacionEntregaExitosa(Entrega entrega, Ruta ruta) {
    Map<Contacto, List<Donacion>> donantes = entrega.obtenerDonaciones().stream()
      .collect(Collectors.groupingBy(Donacion::getDonante));

    Map<Contacto, List<Donacion>> entidadesBeneficiarias = entrega.obtenerDonaciones().stream()
      .collect(Collectors.groupingBy(Donacion::getEntidadBeneficiaria));

    donantes.forEach((donante, donaciones) -> {
      EntregaExitosaDonanteEvent event = toEntregaExitosaDonanteEvent(entrega, ruta, donante, donaciones);
      try {
        this.rabbitTemplate.convertAndSend(exchange, entregaExitosaDonanteRoutingKey, event);
      } catch (AmqpException e) {
        System.err.println("Hubo un error enviando el evento de entrega exitosa para los donantes a RabbitMQ: " + e.getMessage());
      }
    });

    entidadesBeneficiarias.forEach((entidad, donaciones) -> {
      EntregaExitosaEntidadBeneficiariaEvent event = toEntregaExitosaEntidadBeneficiariaEvent(entrega, ruta, entidad, donaciones);
      try {
        this.rabbitTemplate.convertAndSend(exchange, entregaExitosaEntidadBeneficiariaRoutingKey, event);
      } catch (AmqpException e) {
        System.err.println("Hubo un error enviando el evento de entrega exitosa para las entidades beneficiarias a RabbitMQ: " + e.getMessage());
      }
    });
  }

  public void publicarNotificacionEntregaNoSatisfactoria(Entrega entrega, String motivo) {
    Map<Contacto, List<Donacion>> donantes = entrega.obtenerDonaciones().stream()
      .collect(Collectors.groupingBy(Donacion::getDonante));

    Map<Contacto, List<Donacion>> entidadesBeneficiarias = entrega.obtenerDonaciones().stream()
      .collect(Collectors.groupingBy(Donacion::getEntidadBeneficiaria));

    donantes.forEach((donante, donaciones) -> {
      EntregaNoSatisfactoriaDonanteEvent event = toEntregaNoSatisfactoriaDonanteEvent(entrega, donante, donaciones, motivo);
      try {
        this.rabbitTemplate.convertAndSend(exchange, entregaNoSatisfactoriaDonanteRoutingKey, event);
      } catch (AmqpException e) {
        System.err.println("Hubo un error enviando el evento de entrega fallida al donante: " + e.getMessage());
      }
    });

    entidadesBeneficiarias.forEach((entidad, donaciones) -> {
      EntregaNoSatisfactoriaEntidadBeneficiariaEvent event = toEntregaNoSatisfactoriaEntidadBeneficiariaEvent(entrega, entidad, donaciones, motivo);
      try {
        this.rabbitTemplate.convertAndSend(exchange, entregaNoSatisfactoriaEntidadBeneficiariaRoutingKey, event);
      } catch (AmqpException e) {
        System.err.println("Hubo un error enviando el evento de entrega fallida a la entidad beneficiaria: " + e.getMessage());
      }
    });

    EntregaNoSatisfactoriaAdminEvent event = toEntregaNoSatisfactoriaAdminEvent(entrega, motivo);
    try {
      this.rabbitTemplate.convertAndSend(exchange, entregaNoSatisfactoriaAdminRoutingKey, event);
    } catch (AmqpException e) {
      System.err.println("Hubo un error enviando la alerta de entrega fallida a los administradores: " + e.getMessage());
    }
  }

  private InicioDeRutaDonanteEvent toInicioDeRutaDonanteEvent(Contacto donante, List<Donacion> donaciones, String enlace) {
    return new InicioDeRutaDonanteEvent(
      donante.getAlias(),
      toEvent(donante.getMedioContacto()),
      toEvent(donaciones),
      enlace
    );
  }

  private InicioDeRutaEntidadBeneficiariaEvent toInicioDeRutaEntidadBeneficiariaEvent(Contacto entidadBeneficiaria, List<Donacion> donaciones, String enlace) {
    return new InicioDeRutaEntidadBeneficiariaEvent(
      entidadBeneficiaria.getAlias(),
      toEvent(entidadBeneficiaria.getMedioContacto()),
      toEvent(donaciones),
      enlace
    );
  }

  private EntregaExitosaDonanteEvent toEntregaExitosaDonanteEvent(Entrega entrega, Ruta ruta, Contacto donante, List<Donacion> donaciones) {
    return new EntregaExitosaDonanteEvent(
      toEvent(entrega),
      donante.getAlias(),
      toEvent(donante.getMedioContacto()),
      toEvent(donaciones),
      toEvent(entrega, ruta.getCamionAsociado()),
      donaciones.getFirst().getEntidadBeneficiaria().getAlias()
    );
  }

  private EntregaExitosaEntidadBeneficiariaEvent toEntregaExitosaEntidadBeneficiariaEvent(Entrega entrega, Ruta ruta, Contacto entidad, List<Donacion> donaciones) {
    return new EntregaExitosaEntidadBeneficiariaEvent(
      toEvent(entrega),
      entidad.getAlias(),
      toEvent(entidad.getMedioContacto()),
      toEvent(donaciones),
      toEvent(entrega, ruta.getCamionAsociado()),
      donaciones.getFirst().getDonante().getAlias()
    );
  }

  private EntregaNoSatisfactoriaDonanteEvent toEntregaNoSatisfactoriaDonanteEvent(Entrega entrega, Contacto donante, List<Donacion> donaciones, String motivo) {
    return new EntregaNoSatisfactoriaDonanteEvent(
      toEvent(entrega),
      donante.getAlias(),
      toEvent(donante.getMedioContacto()),
      toEvent(donaciones),
      motivo
    );
  }

  private EntregaNoSatisfactoriaEntidadBeneficiariaEvent toEntregaNoSatisfactoriaEntidadBeneficiariaEvent(Entrega entrega, Contacto entidad, List<Donacion> donaciones, String motivo) {
    return new EntregaNoSatisfactoriaEntidadBeneficiariaEvent(
      toEvent(entrega),
      entidad.getAlias(),
      toEvent(entidad.getMedioContacto()),
      toEvent(donaciones),
      motivo
    );
  }

  private EntregaNoSatisfactoriaAdminEvent toEntregaNoSatisfactoriaAdminEvent(Entrega entrega, String motivo) {
    return new EntregaNoSatisfactoriaAdminEvent(
      toEvent(entrega),
      motivo
    );
  }

  private DonacionEvent toEvent(Donacion donacion) {
    return new DonacionEvent(
      donacion.getId()
    );
  }

  private List<DonacionEvent> toEvent(List<Donacion> donaciones) {
    return donaciones.stream()
      .map(this::toEvent)
      .toList();
  }

  private ComprobanteEntregaEvent toEvent(Entrega entrega, Camion camion) {
    LocalDateTime fechaInicioEstadoFinal = entrega.estadoActual().getFechaInicio();

    return new ComprobanteEntregaEvent(
      fechaInicioEstadoFinal.toLocalDate().toString(),
      fechaInicioEstadoFinal.toLocalTime().toString(),
      toEvent(camion)
    );
  }

  private CamionEvent toEvent(Camion camion) {
    return new CamionEvent(
      camion.getId(),
      camion.getPatente()
    );
  }

  private EntregaEvent toEvent(Entrega entrega) {
    return new EntregaEvent(
      entrega.getId(),
      toEvent(entrega.getDestino())
    );
  }

  private DireccionEvent toEvent(Direccion direccion) {
    return new DireccionEvent(
      direccion.getCalle()
    );
  }

  private MedioContactoEvent toEvent(MedioContacto medio) {
    return new MedioContactoEvent(
      medio.getTipo().name(),
      medio.getValor()
    );
  }
}
