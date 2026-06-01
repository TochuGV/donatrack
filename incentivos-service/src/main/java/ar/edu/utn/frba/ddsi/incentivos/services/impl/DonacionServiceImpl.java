package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.incentivos.clients.DonacionesRestClient;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.LoteDeDonacionDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.NotificacionDonacionDTO;
import ar.edu.utn.frba.ddsi.incentivos.mappers.DonacionMapper;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.ReferenciaExterna;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.services.DonacionService;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import org.springframework.stereotype.Service;

@Service
public class DonacionServiceImpl implements DonacionService {
  private final DonacionesRestClient client;
  private final DonanteService donanteService;
  private final DonacionMapper mapper;

  public DonacionServiceImpl(DonacionesRestClient client, DonanteService donanteService, DonacionMapper mapper) {
    this.client = client;
    this.donanteService = donanteService;
    this.mapper = mapper;
  }

  @Override
  public void recibirNotificacion(NotificacionDonacionDTO request) {
    String endpoint = request.endpoint();
    DonacionDTO donacionDTO = client.buscarPorUrl(endpoint);

    LoteDeDonacionDTO lote = donacionDTO.lote();
    Long id;
    TipoDonante tipoDonante;

    if (lote.idDonanteHumano() != null) {
      id = lote.idDonanteHumano();
      tipoDonante = TipoDonante.HUMANA;
    } else {
      id = lote.idDonanteJuridico();
      tipoDonante = TipoDonante.JURIDICA;
    }
    ReferenciaExterna referencia = new ReferenciaExterna(id, tipoDonante);
    donanteService.procesarDonacion(referencia, mapper.toEntity(donacionDTO));
  }
}
