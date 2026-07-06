package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.events.dto.*;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.MedioContacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.RegistroEstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Parada;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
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
    //String enlaceSeguimiento = ruta.getEnlaceSeguimiento(); // TODO: Hay que agregar el atributo al método
    List<Donacion> donacionesTotales = ruta.obtenerParadas().stream()
      .map(Parada::getEntregaAsociada)
      .flatMap(entrega -> entrega.obtenerDonaciones().stream())
      .toList();

    Map<Contacto, List<Donacion>> donantes = donacionesTotales.stream()
      .collect(Collectors.groupingBy(Donacion::getDonante));

    Map<Contacto, List<Donacion>> entidadesBeneficiarias = donacionesTotales.stream()
      .collect(Collectors.groupingBy(Donacion::getEntidadBeneficiaria));

    donantes.keySet().forEach(donante -> {
      InicioDeRutaDonanteEvent event = toInicioDeRutaDonanteEvent(donante, "EnlaceSeguimiento");
      try {
        this.rabbitTemplate.convertAndSend(exchange, rutaInicioDonanteRoutingKey, event);
      } catch (AmqpException e) {
        System.err.println("Hubo un error enviando el evento de inicio de ruta para los donantes a RabbitMQ: " + e.getMessage());
      }
    });

    entidadesBeneficiarias.keySet().forEach(entidad -> {
      InicioDeRutaEntidadBeneficiariaEvent event = toInicioDeRutaEntidadBeneficiariaEvent(entidad, "EnlaceSeguimiento");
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
      donaciones.forEach(donacion -> {
        EntregaExitosaDonanteEvent event = toEntregaExitosaDonanteEvent(entrega, ruta, donante, donacion);
        try {
          this.rabbitTemplate.convertAndSend(exchange, entregaExitosaDonanteRoutingKey, event);
        } catch (AmqpException e) {
          System.err.println("Hubo un error enviando el evento de entrega exitosa para los donantes a RabbitMQ: " + e.getMessage());
        }
      });
    });

    entidadesBeneficiarias.forEach((entidad, donaciones) -> {
      donaciones.forEach(donacion -> {
        EntregaExitosaEntidadBeneficiariaEvent event = toEntregaExitosaEntidadBeneficiariaEvent(entrega, ruta, entidad, donacion);
        try {
          this.rabbitTemplate.convertAndSend(exchange, entregaExitosaEntidadBeneficiariaRoutingKey, event);
        } catch (AmqpException e) {
          System.err.println("Hubo un error enviando el evento de entrega exitosa para las entidades beneficiarias a RabbitMQ: " + e.getMessage());
        }
      });
    });
  }

  private InicioDeRutaDonanteEvent toInicioDeRutaDonanteEvent(Contacto donante, String enlace) {
    return new InicioDeRutaDonanteEvent(
      donante.getAlias(),
      toEvent(donante.getMedioContacto()),
      enlace
    );
  }

  private InicioDeRutaEntidadBeneficiariaEvent toInicioDeRutaEntidadBeneficiariaEvent(Contacto entidadBeneficiaria, String enlace) {
    return new InicioDeRutaEntidadBeneficiariaEvent(
      entidadBeneficiaria.getAlias(),
      toEvent(entidadBeneficiaria.getMedioContacto()),
      enlace
    );
  }

  private EntregaExitosaDonanteEvent toEntregaExitosaDonanteEvent(Entrega entrega, Ruta ruta, Contacto donante, Donacion donacion) {
    return new EntregaExitosaDonanteEvent(
      entrega.getId(),
      donante.getAlias(),
      toEvent(donante.getMedioContacto()),
      toEvent(donacion),
      toEvent(entrega, ruta.getCamionAsociado()),
      donacion.getEntidadBeneficiaria().getAlias()
    );
  }

  private EntregaExitosaEntidadBeneficiariaEvent toEntregaExitosaEntidadBeneficiariaEvent(Entrega entrega, Ruta ruta, Contacto entidad, Donacion donacion) {
    return new EntregaExitosaEntidadBeneficiariaEvent(
      entrega.getId(),
      entidad.getAlias(),
      toEvent(entidad.getMedioContacto()),
      toEvent(donacion),
      toEvent(entrega, ruta.getCamionAsociado()),
      donacion.getDonante().getAlias()
    );
  }

  private DonacionEvent toEvent(Donacion donacion) {
    return new DonacionEvent(
      donacion.getId()
    );
  }

  private ComprobanteEntregaEvent toEvent(Entrega entrega, Camion camion) {
    LocalDateTime fechaFinEstadoFinal = entrega.estadoActual().getFechaFin();

    return new ComprobanteEntregaEvent(
      fechaFinEstadoFinal.toLocalDate().toString(),
      fechaFinEstadoFinal.toLocalTime().toString(),
      toEvent(camion)
    );
  }

  private CamionEvent toEvent(Camion camion) {
    return new CamionEvent(
      camion.getId(),
      camion.getPatente()
    );
  }

  private MedioContactoEvent toEvent(MedioContacto medio) {
    return new MedioContactoEvent(
      medio.getTipo().name(),
      medio.getValor()
    );
  }
}
