package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.clients.IncentivosGrpcClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.ItemBienDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.mappers.DonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.LoteDeDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Segmentador;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.LoteRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionEstadoCambiadoEvent;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.services.LoteService;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

import static java.util.stream.Collectors.toList;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoteServiceImpl implements LoteService {
  private final LoteRepository loteRepository;
  private final DonacionRepository donacionRepository;
  private final DonacionMapper mapper;
  private final Segmentador segmentador;
  private final SubcategoriaRepository subcategoriaRepository;
  private final PersonaJuridicaRepository personaJuridicaRepository;
  private final PersonaHumanaRepository personaHumanaRepository;
  private final IncentivosGrpcClient incentivosGrpcClient;
  private final ApplicationEventPublisher eventPublisher;
  private final MeterRegistry meterRegistry;

  @Override
  @Transactional //multiples escrituras y calculos que deben ser exitosos en su totalidad
  public LoteDeDonacionResponse registrarCarga(LoteDeDonacionRequest request) {

    List<ItemBien> items = construirItems(request.bienes());
    LoteDeDonacion loteDeDonacion = construirLoteDeDonacion(request, items);

    List<DonacionSegmentada> donaciones = segmentador.segmentarCarga(loteDeDonacion);
    loteDeDonacion.setDonacionesSegmentadas(donaciones);
    loteRepository.save(loteDeDonacion);
    donacionRepository.saveAll(donaciones);

    List<DonacionResponse> donacionesResponses = donaciones.stream()
        .map(this.mapper::toResponse)
        .toList();
    this.incentivosGrpcClient.enviarDonaciones(donacionesResponses);

    String tipoDonante = request.idDonanteHumano() != null ? "HUMANA" : "JURIDICA";
    this.meterRegistry.counter("donatrack.donaciones.creadas", "tipo_donante", tipoDonante)
      .increment(donaciones.size());
    log.info("Lote de donación registrado | loteId={} tipoDonante={} donaciones={}",
      loteDeDonacion.getId(), tipoDonante, donaciones.size());

    for (DonacionSegmentada d : donaciones) {
      this.eventPublisher.publishEvent(new DonacionEstadoCambiadoEvent(d.getId(), EstadoDonacion.EN_DEPOSITO));
    }

    return mapper.toResponse(loteDeDonacion);
  }

  private LoteDeDonacion construirLoteDeDonacion(LoteDeDonacionRequest request, List<ItemBien> items) {
    if (request.idDonanteHumano() != null) {
      PersonaHumana donante = this.personaHumanaRepository.findById(request.idDonanteHumano())
          .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna persona humana con el ID: " + request.idDonanteHumano()));
      return new LoteDeDonacion(donante, request.descripcion(), items);
    } else {
      PersonaJuridica donante = this.personaJuridicaRepository.findById(request.idDonanteJuridico())
          .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna persona juridica con el ID: " + request.idDonanteJuridico()));
      return new LoteDeDonacion(donante, request.descripcion(), items);
    }
  }


  private ItemBien construirItemBien(ItemBienDTO itemRequest) {
    Subcategoria subcategoria = this.subcategoriaRepository.findById(itemRequest.idSubcategoria())
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna subcategoria con el ID: " + itemRequest.idSubcategoria()));
    return this.mapper.toEntity(itemRequest, subcategoria);
  }

  private List<ItemBien> construirItems(List<ItemBienDTO> itemsRequest) {
    return itemsRequest.stream()
        .map(this::construirItemBien)
        .collect(toList());
  }

}
