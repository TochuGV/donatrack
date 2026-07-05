package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.clients.DonacionesRestClient;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.RutaService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RutaServiceImpl implements RutaService{
  private final RutaRepository repository;
  private final CamionRepository camionRepository;
  private final DonacionesRestClient client;
  public RutaServiceImpl(RutaRepository repository, CamionRepository camionRepository, DonacionesRestClient client) {
    this.repository = repository;
    this.camionRepository = camionRepository;
    this.client = client;
  }

  @Override
  public void generarRutas() {
    System.out.println("INICIO DE CRON" );
    List<Camion> camionesDisponibles = this.camionRepository.findAll().
        stream().filter(Camion::isDisponible).toList();
    List<EntregaDTO> entregasDelDia = client.buscarEntregasDelDia();
    System.out.println("ENTREGAS DEL DIA" + entregasDelDia);
    //TODO: instanciar y persistir Entregas (crear repo de entregas)
    //TODO: usar los nuevos ids de entregas para armar el DTO request al componente externo
  }
}
