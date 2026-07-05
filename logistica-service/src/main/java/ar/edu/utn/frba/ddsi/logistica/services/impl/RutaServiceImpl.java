package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import ar.edu.utn.frba.ddsi.logistica.services.RutaService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RutaServiceImpl implements RutaService{
  private final RutaRepository repository;
  private final CamionRepository camionRepository;
  private final EntregaService entregaService;
  public RutaServiceImpl(RutaRepository repository, CamionRepository camionRepository, EntregaService entregaService) {
    this.repository = repository;
    this.camionRepository = camionRepository;
    this.entregaService = entregaService;
  }

  @Override
  public void generarRutas() {
    List<Camion> camionesDisponibles = this.camionRepository.findAll().
        stream().filter(Camion::isDisponible).toList();
    List<EntregaDTO> entregasDelDia = entregaService.obtenerEntregasDelDia();

  }
}
