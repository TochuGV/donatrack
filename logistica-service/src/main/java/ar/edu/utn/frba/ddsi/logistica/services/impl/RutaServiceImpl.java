package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.RoutingResponse;
import ar.edu.utn.frba.ddsi.logistica.mappers.RutaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.GeneradorRutas;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import ar.edu.utn.frba.ddsi.logistica.services.RutaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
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
  public void generarRutas() {
    List<Camion> camionesDisponibles = this.camionRepository.findAll().
        stream().filter(Camion::isDisponible).toList();
    List<EntregaDTO> entregasDelDia = entregaService.obtenerEntregasDelDia();
    log.info("Enviando las entregas del dia y los camiones disponibles al componente externo...");
    try {
      this.generadorRutas.generarRutas(entregasDelDia, camionesDisponibles);
    } catch (Exception e) {
      log.warn("Error al interactuar con el generador de rutas: {}", e.getMessage());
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
      // TODO
    }

    rutasGeneradas.forEach(this.repository::save);
  }

  private void asignarEntregasDeRutas(List<Ruta> rutas) {
    // TODO
  }
}
