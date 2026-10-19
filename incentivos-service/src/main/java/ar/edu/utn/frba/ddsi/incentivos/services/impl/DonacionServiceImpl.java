package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.incentivos.clients.DonacionesRestClient;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.LoteDeDonacionDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.NovedadDonacionesDTO;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.ServiceUnavailableException;
import ar.edu.utn.frba.ddsi.incentivos.mappers.DonacionMapper;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.services.DonacionService;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class DonacionServiceImpl implements DonacionService {
  private final DonacionesRestClient client;
  private final DonanteService donanteService;
  private final DonacionMapper mapper;


  public DonacionServiceImpl(DonacionesRestClient client, DonanteService donanteService, DonacionMapper mapper) {
    this.client = client;
    this.donanteService = donanteService;
    this.mapper = mapper;
  }

  @Transactional
  @Override
  public void recibirNovedad(NovedadDonacionesDTO request) {
    List<Long> ids = request.ids();

    List<DonacionResponse> donacionesDTO = client.buscarPorIds(ids);
    log.info("DONACIONES RECIBIDAS : {}", donacionesDTO);
    for (DonacionResponse donacionResponse : donacionesDTO) {
      try {
        this.procesarUnaDonacion(donacionResponse);
      } catch (ServiceUnavailableException e) {
        throw new ServiceUnavailableException("Hubo un error para la publicacion de un evento", e);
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
