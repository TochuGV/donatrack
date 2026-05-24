package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.DonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.TipoDeProducto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.LoteDeDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Segmentador;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.LoteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaJuridicaService;
import ar.edu.utn.frba.ddsi.donaciones.services.SubcategoriaService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.stream.Collectors.toList;


@Service
public class DonacionServiceImpl implements DonacionService {

  private final DonacionRepository donacionRepository;
  private final Segmentador segmentador;
  private final DonacionMapper mapper;
  private final LoteRepository loteRepository;
  private final SubcategoriaService subcategoriaService;
  private final CategoriaService categoriaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final PersonaHumanaService personaHumanaService;

  public DonacionServiceImpl(DonacionRepository donacionRepository, Segmentador segmentador, DonacionMapper mapper, LoteRepository loteRepository, SubcategoriaService subcategoriaService, CategoriaService categoriaService, PersonaJuridicaService personaJuridicaService, PersonaHumanaService personaHumanaService) {
    this.donacionRepository = donacionRepository;
    this.segmentador = segmentador;
    this.mapper = mapper;
    this.loteRepository = loteRepository;
    this.subcategoriaService = subcategoriaService;
    this.categoriaService = categoriaService;
    this.personaHumanaService = personaHumanaService;
    this.personaJuridicaService = personaJuridicaService;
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

  private LoteDeDonacion construirLoteDeDonacion (LoteDeDonacionRequest request, List<ItemBien> items) {
    if(request.idDonanteHumano() != null){
      PersonaHumana donante = this.personaHumanaService.buscarPorId(request.idDonanteHumano());
      //PersonaHumana donante = null; // para testing
      return new LoteDeDonacion(donante, request.descripcion(), items);
    }else{
      PersonaJuridica donante = this.personaJuridicaService.buscarPorId(request.idDonanteJuridico());
      return new LoteDeDonacion(donante, request.descripcion(), items);
    }
  }

  //estos metodos de aca se tendrian que pasar al mapper, el tema es que llaman a distintos services
  private ItemBien construirItemBien (ItemBienDTO itemRequest){
    //Subcategoria subcategoria = this.subcategoriaService.getSubcategoriaPorId(itemRequest.idSubcategoria());
    Categoria categoriaMock = new Categoria("generico", TipoDeProducto.GENERICO, 1L);
    Subcategoria subcategoria = new Subcategoria("generica", categoriaMock, 1L);
    return this.mapper.toItemBien(itemRequest, subcategoria);
  }

  private List<ItemBien> construirItems (List<ItemBienDTO> itemsRequest) {
    return itemsRequest.stream()
            .map(this::construirItemBien)
            .collect(toList());
  }

  @Override
  public List<DonacionResponse> getAllDonaciones() {
    //debe haber una mejor forma de optimizar esto
    return donacionRepository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  /*
  public static ItemBien fromDTO(ItemBienDTO dto) {
    Bien bien = new Bien(
        dto.getDescripcion(),
        dto.getCantidad(),
        dto.getIdSubCategoria(),
        dto.getFoto(),
        dto.getCondicion(),
        dto.getEstadoFisico()
    );
    return new ItemBien(bien, dto.getCantidad());
  }*/


  @Override
  public DonacionResponse getDonacionPorId(Long idDonacion) {
    //return (donacionRepository.findById(idDonacion).get());
    //return mapper.toResponse(donacionRepository.findById(idDonacion).get());
    return mapper.toResponse(donacionRepository.findById(idDonacion).orElseThrow(IllegalArgumentException::new));
  }

  @Override
  public DonacionResponse cambiarEstadoDonacionPorId(Long idDonacion, CambiarEstadoDonacionRequest request) {
    this.validateUpdateRequest(request);

    this.donacionRepository.findById(idDonacion).orElseThrow(IllegalArgumentException::new);
    EstadoDonacion nuevoEstado = EstadoDonacion.valueOf(request.nuevoEstado());
    DonacionSegmentada donacionModificada = this.donacionRepository.patchEstadoById(idDonacion, nuevoEstado, request.motivo())
        .orElseThrow(IllegalArgumentException::new);
    return mapper.toResponse(donacionModificada);
  }

  @Override
  public DonacionResponse delete(Long idDonacion) {
    return mapper.toResponse(donacionRepository.delete(idDonacion).orElseThrow(IllegalArgumentException::new));
  }

  @Override
  public Long getIdDonantePorIdDonacion(Long idDonacion) {
    return donacionRepository.findById(idDonacion).get().obtenerIdDonante();
  }

  @Override
  public List<DonacionResponse> getAllFilteredDonaciones(FiltrosDonacion filtros) {
    //return donacionRepository.getAllFiltered(filtros).stream().map(donacionSegmentada -> this.mapper.toResponse(donacionSegmentada)).toList();
    return donacionRepository.getAllFiltered(filtros).stream().map(this.mapper::toResponse).toList();
  }

  private void validateCreateRequest(LoteDeDonacionRequest request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.descripcion() == null || request.descripcion().isBlank()) throw new BusinessException("La razón social es obligatoria");
    if (request.idDonanteHumano() == null && request.idDonanteJuridico() == null) throw new BusinessException("El ID del donante es obligatorio.");
    if (request.bienes() == null || request.bienes().isEmpty()) throw new BusinessException("Debe proporcionar al menos un item bien.");
  }

  private void validateUpdateRequest(CambiarEstadoDonacionRequest request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.nuevoEstado() == null) throw new BusinessException("El nuevo estado es obligatorio.");
    if (request.motivo() == null || request.motivo().isBlank()) throw new BusinessException("Debe proporcionar un motivo para el cambio.");
  }
}