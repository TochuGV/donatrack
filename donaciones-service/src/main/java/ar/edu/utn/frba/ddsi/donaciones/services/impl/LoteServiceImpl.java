package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.ItemBienDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.DonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.TipoDeProducto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.LoteDeDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Segmentador;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.LoteRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.LoteService;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Service
public class LoteServiceImpl implements LoteService {
  private final LoteRepository loteRepository;
  private final DonacionRepository donacionRepository;
  private final DonacionMapper mapper;
  private final Segmentador segmentador;
  private final SubcategoriaRepository subcategoriaRepository;
  private final CategoriaRepository categoriaRepository; //TOdO: puede volar
  private final PersonaJuridicaRepository personaJuridicaRepository;
  private final PersonaHumanaRepository personaHumanaRepository;

  public LoteServiceImpl(LoteRepository loteRepository, DonacionRepository donacionRepository, DonacionMapper mapper, Segmentador segmentador, SubcategoriaRepository subcategoriaRepository, CategoriaRepository categoriaRepository, PersonaJuridicaRepository personaJuridicaRepository, PersonaHumanaRepository personaHumanaRepository) {
    this.loteRepository = loteRepository;
    this.donacionRepository = donacionRepository;
    this.mapper = mapper;
    this.segmentador = segmentador;
    this.subcategoriaRepository = subcategoriaRepository;
    this.categoriaRepository = categoriaRepository;
    this.personaJuridicaRepository = personaJuridicaRepository;
    this.personaHumanaRepository = personaHumanaRepository;
  }

  @Override
  public LoteDeDonacionResponse registrarCarga(LoteDeDonacionRequest request) {
    this.validateCreateRequest(request); //TODO: SACAR ESTO. ID UNICO?

    List<ItemBien> items = construirItems(request.bienes());
    LoteDeDonacion loteDeDonacion = construirLoteDeDonacion(request, items);

    List<DonacionSegmentada> donaciones = segmentador.segmentarCarga(loteDeDonacion);
    loteDeDonacion.setDonacionesSegmentadas(donaciones);
    loteRepository.save(loteDeDonacion);
    donacionRepository.saveAll(donaciones);
    return mapper.toResponse(loteDeDonacion);
  }

  private LoteDeDonacion construirLoteDeDonacion(LoteDeDonacionRequest request, List<ItemBien> items) {
    if (request.idDonanteHumano() != null) {
      PersonaHumana donante = this.personaHumanaRepository.findById(request.idDonanteHumano())
          .orElseThrow(() -> new IllegalArgumentException("No se encontró a ninguna persona humana con el ID: " + request.idDonanteHumano()));
      //PersonaHumana donante = null; // para testing
      return new LoteDeDonacion(donante, request.descripcion(), items);
    } else {
      PersonaJuridica donante = this.personaJuridicaRepository.findById(request.idDonanteJuridico())
          .orElseThrow(() -> new IllegalArgumentException("No se encontró a ninguna persona humana con el ID: " + request.idDonanteJuridico()));
      //PersonaJuridica donante = null;
      return new LoteDeDonacion(donante, request.descripcion(), items);
    }
  }

  //estos metodos de aca se tendrian que pasar al mapper, el tema es que llaman a distintos services
  private ItemBien construirItemBien(ItemBienDTO itemRequest) {
    Subcategoria subcategoria = this.subcategoriaRepository.findById(itemRequest.idSubcategoria()).get();
    //Categoria categoriaMock = new Categoria("generico", TipoDeProducto.GENERICO);
    //categoriaMock.setId(0L);
    //Subcategoria subcategoria = new Subcategoria("generica", categoriaMock);
    //subcategoria.setId(0L);
    return this.mapper.toEntity(itemRequest, subcategoria);
  }

  private List<ItemBien> construirItems(List<ItemBienDTO> itemsRequest) {
    return itemsRequest.stream()
        .map(this::construirItemBien)
        .collect(toList());
  }

  private void validateCreateRequest(LoteDeDonacionRequest request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.descripcion() == null || request.descripcion().isBlank())
      throw new BusinessException("La razón social es obligatoria");
    if (request.idDonanteHumano() != null && request.idDonanteJuridico() != null)
      throw new BusinessException("Solo debe ingresarse un ID de donante.");
    if (request.idDonanteHumano() == null && request.idDonanteJuridico() == null)
      throw new BusinessException("El ID del donante es obligatorio.");
    if (request.bienes() == null || request.bienes().isEmpty())
      throw new BusinessException("Debe proporcionar al menos un item bien.");
  }
}
