package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.dto.direccion.UbicacionDTO;
import ar.edu.utn.frba.ddsi.logistica.events.dto.UbicacionEvent;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UbicacionMockPublisher {
  private static final long INTERVALO_AVANCE_MILISEGUNDOS = 10_000;
  private static final long ESPERA_EN_PARADA_MILISEGUNDOS = 60_000;

  private final RabbitTemplate rabbitTemplate;
  private final CalculoUbicacionMock calculoUbicacion;
  @Value("${donatrack.events.exchange}")
  private String exchange;
  @Value("${donatrack.events.routing-keys.ubicacion}")
  private String routingKey;
  private final Map<String, EstadoSimulacion> simulaciones = new ConcurrentHashMap<>();

  public void iniciar(String patente, Ubicacion ubicacionInicial, List<Ubicacion> ubicacionesParadas) {
    if (patente == null) {
      log.warn("No se inicia la simulación de ubicación: patente inválida");
      return;
    }
    detener(patente);

    List<Ubicacion> paradas = ubicacionesParadas == null ? List.of() : ubicacionesParadas.stream()
        .filter(Objects::nonNull)
        .map(ubicacion -> new Ubicacion(ubicacion.getLatitud(), ubicacion.getLongitud()))
        .toList();
    if (ubicacionInicial == null || paradas.isEmpty()) {
      log.warn("No se inicia la simulación de ubicación: ubicación inicial o paradas inválidas para {}", patente);
      return;
    }

    simulaciones.put(patente, new EstadoSimulacion(
        new Ubicacion(ubicacionInicial.getLatitud(), ubicacionInicial.getLongitud()), paradas));
    log.info("Iniciada simulación de ubicación para el camión {}", patente);
  }

  public void detener(String patente) {
    if (patente == null) return;
    if (simulaciones.remove(patente) != null) {
      log.info("Detenida simulación de ubicación para el camión {}", patente);
    }
  }

  @Scheduled(initialDelay = INTERVALO_AVANCE_MILISEGUNDOS, fixedDelay = INTERVALO_AVANCE_MILISEGUNDOS)
  public void publicarAvances() {
    simulaciones.forEach(this::publicarSiguienteUbicacion);
  }

  private void publicarSiguienteUbicacion(String patente, EstadoSimulacion estado) {
    if (simulaciones.get(patente) != estado || System.currentTimeMillis() < estado.reanudarEn) return;

    Ubicacion destino = estado.paradas.get(estado.indiceParada);
    Ubicacion siguiente = calculoUbicacion.calcularSiguienteUbicacion(estado.ubicacionActual, destino);
    UbicacionEvent evento = new UbicacionEvent(
        new UbicacionDTO(siguiente.getLatitud(), siguiente.getLongitud()), patente);
    try {
      rabbitTemplate.convertAndSend(exchange, routingKey, evento);
    } catch (AmqpException e) {
      log.error("No se pudo publicar la ubicación del camión {}. Se reintentará.", patente, e);
      return;
    }

    estado.ubicacionActual = siguiente;
    if (!calculoUbicacion.llegoA(siguiente, destino)) return;

    estado.indiceParada++;
    if (estado.indiceParada == estado.paradas.size()) {
      simulaciones.remove(patente, estado);
      log.info("La simulación del camión {} llegó a la última parada", patente);
      return;
    }

    estado.reanudarEn = System.currentTimeMillis() + ESPERA_EN_PARADA_MILISEGUNDOS;
    log.info("El camión {} llegó a una parada; se pausa la simulación por un minuto", patente);
  }

  private static final class EstadoSimulacion {
    private Ubicacion ubicacionActual;
    private final List<Ubicacion> paradas;
    private int indiceParada;
    private long reanudarEn;

    private EstadoSimulacion(Ubicacion ubicacionActual, List<Ubicacion> paradas) {
      this.ubicacionActual = ubicacionActual;
      this.paradas = paradas;
    }
  }

}
