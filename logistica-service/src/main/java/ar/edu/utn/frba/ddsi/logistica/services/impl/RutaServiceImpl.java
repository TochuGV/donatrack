package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.RoutingResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RutaResponse;
import ar.edu.utn.frba.ddsi.logistica.mappers.RutaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.GeneradorRutas;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Parada;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import ar.edu.utn.frba.ddsi.logistica.services.RutaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class RutaServiceImpl implements RutaService{
  private final RutaRepository repository;
  private final CamionRepository camionRepository;
  private final EntregaService entregaService;
  private final GeneradorRutas generadorRutas;
  private final RutaMapper mapper;

  public RutaServiceImpl(RutaRepository repository, CamionRepository camionRepository, EntregaService entregaService, GeneradorRutas generadorRutas, RutaMapper mapper) {
    this.repository = repository;
    this.camionRepository = camionRepository;
    this.entregaService = entregaService;
    this.generadorRutas = generadorRutas;
    this.mapper = mapper;
  }

  @Override
  public List<RutaResponse> getAll() {
    return null/*this.repository.findAll().stream().map(this.mapper::toResponse).toList();*/;
  }

  @Override
  public void generarRutas() {
    List<Camion> camionesDisponibles = this.camionRepository.findAll().
        stream().filter(Camion::isDisponible).toList();

    List<EntregaDTO> entregasPendientes = entregaService.obtenerEntregasPendientes();
    List<EntregaDTO> entregasDelDia = entregaService.obtenerEntregasDelDia();

    List<EntregaDTO> entregas = new ArrayList<>(entregasPendientes);
    entregas.addAll(entregasDelDia);

    if (entregas.isEmpty()) {
      log.warn("No hay entregas para enviar al generador de rutas.");
      return;
    }

    int loteSize = 100;
    int cantidadLote = (int) Math.ceil(((double) (entregas.toArray().length) / loteSize));

    for (int i = 0; i < cantidadLote; i++) {
      int inicio = i * loteSize;
      int fin = Math.min(inicio + loteSize, entregas.size());
      List<EntregaDTO> loteEntrega = entregas.subList(inicio, fin);

      log.info("Enviando las entregas del dia y los camiones disponibles al componente externo...");
      try {
        this.generadorRutas.generarRutas(loteEntrega, camionesDisponibles);
      } catch (Exception e) {
        log.warn("Error al interactuar con el generador de rutas: {}", e.getMessage());
      }
    }
  }

  @Override
  public void procesarRutasGeneradas(RoutingResponse payload) {
    List<RoutingResponse.Route> rutasDTO = payload.data().routes();
    List<Ruta> rutasGeneradas = rutasDTO.stream()
        .map(route -> {
          Camion camion = camionRepository.findById(Long.parseLong(route.truckId()))
              .orElseThrow(() -> new RuntimeException("Camion no encontrado: " + route.truckId()));
          return mapper.toEntity(route, camion);
        })
        .toList();

    List<RoutingResponse.UnassignedDelivery> unassignedDeliveries = payload.data().unassignedDeliveries();
    if (unassignedDeliveries != null && !unassignedDeliveries.isEmpty()) {
      // TODO: En principio no habria que hacer nada, ya que ya estan en el repo y con estado pendiente
    }

    rutasGeneradas.forEach(this.repository::save);
  }
/*
  private void asignarEntregasDeRutas(List<Ruta> rutas) {
    List<Long> entregasId = rutas.stream()
        .flatMap(ruta -> ruta.getParadas().stream().map(Parada::getIdEntregaAsociada))
        .toList();

    this.entregaService.asignarEntregas(entregasId);
  }*/
}
