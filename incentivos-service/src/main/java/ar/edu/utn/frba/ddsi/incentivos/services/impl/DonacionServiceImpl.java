package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.incentivos.clients.DonacionesRestClient;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.LoteDeDonacionDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.NovedadDonacionesDTO;
import ar.edu.utn.frba.ddsi.incentivos.mappers.DonacionMapper;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.services.DonacionService;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import ch.qos.logback.classic.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DonacionServiceImpl implements DonacionService {
  private final DonacionesRestClient client;
  private final DonanteService donanteService;
  private final DonacionMapper mapper;
  private static final Logger log = (Logger) LoggerFactory.getLogger(DonacionServiceImpl.class);

  public DonacionServiceImpl(DonacionesRestClient client, DonanteService donanteService, DonacionMapper mapper) {
    this.client = client;
    this.donanteService = donanteService;
    this.mapper = mapper;
  }

  @Override
  public void recibirNovedad(NovedadDonacionesDTO request) {
    List<Long> ids = request.ids();

    List<DonacionResponse> donacionesDTO = client.buscarPorIds(ids);

    for (DonacionResponse donacionResponse : donacionesDTO) {
      try {
        this.procesarUnaDonacion(donacionResponse);
      } catch (Exception e) {
        log.error("No se pudo procesar la donacion {}: {}", donacionResponse.idDonacion(), e.getMessage());
      }
    }
  }

  private void procesarUnaDonacion (DonacionResponse donacionResponse) {
      LoteDeDonacionDTO lote = donacionResponse.lote();
      Long id;
      TipoDonante tipoDonante;

      if (lote.idDonanteHumano() != null) {
        id = lote.idDonanteHumano();
        tipoDonante = TipoDonante.HUMANA;
      } else if (lote.idDonanteJuridico() != null) {
        id = lote.idDonanteJuridico();
        tipoDonante = TipoDonante.JURIDICA;
      } else {
        throw new IllegalArgumentException("El lote de donación no tiene un donante asociado");
      }

      donanteService.procesarDonacion(id, tipoDonante, mapper.toEntity(donacionResponse));
    }
  }
