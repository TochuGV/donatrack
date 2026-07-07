package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.clients.DonacionesRestClient;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.DonacionEntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.mappers.EntregaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Direccion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EntregaServiceImpl implements EntregaService {
  private final EntregaRepository repository;
  private final DonacionesRestClient client;
  private final EntregaMapper mapper;

  public EntregaServiceImpl(EntregaRepository repository, DonacionesRestClient client, EntregaMapper mapper) {
    this.repository = repository;
    this.client = client;
    this.mapper = mapper;
  }

  @Override
  public List<EntregaDTO> obtenerEntregasDelDia() {
    List<DonacionEntregaDTO> entregasDelDia = client.buscarEntregasDelDia();

    Map<Ubicacion, List<Donacion>> donacionesPorUbicacion = this.agruparDonacionesPorUbicacion(entregasDelDia);

    List<Entrega> entregas = new ArrayList<>();
    for (Map.Entry<Ubicacion, List<Donacion>> entry : donacionesPorUbicacion.entrySet()) {
      Ubicacion ubicacion = entry.getKey();
      List<Donacion> donaciones = entry.getValue();

      double pesoTotal = donaciones.stream().mapToDouble(d -> d.getPeso().getValor()).sum();
      double volumenTotal = donaciones.stream().mapToDouble(d -> d.getVolumen().getValor()).sum();

      DonacionEntregaDTO dtoRepresentativo = entregasDelDia.stream()
          .filter(dto -> mapper.toEntity(dto.ubicacion()).equals(ubicacion))
          .findFirst().get();
      Direccion destino = mapper.toEntity(dtoRepresentativo.direccion(), dtoRepresentativo.ubicacion());

      Entrega entrega = new Entrega(
          destino,
          new Medida(pesoTotal, Unidad.GRAMOS),
          new Medida(volumenTotal, Unidad.METROS_CUBICOS)
      );
      entrega.agregarDonaciones(donaciones.toArray(new Donacion[0]));
      entregas.add(entrega);

    }

    entregas.forEach(repository::save);

    return entregas.stream().map(mapper::toResponse).toList();
  }

  @Override
  public List<EntregaDTO> obtenerEntregasPendientes() {
    List<Entrega> entregasPendientes = this.repository.findAll().stream()
        .filter(e -> e.estadoActual().getEstadoEntrega() == EstadoEntrega.PENDIENTE).toList();

    return entregasPendientes.stream().map(mapper::toResponse).toList();
  }

  private Map<Ubicacion, List<Donacion>> agruparDonacionesPorUbicacion(List<DonacionEntregaDTO> entregasDelDia) {
    Map<Ubicacion, List<Donacion>> donacionesPorUbicacion = new HashMap<>();

    for (DonacionEntregaDTO dto : entregasDelDia) {
      Map<Ubicacion, Donacion> par = mapper.toEntityUbicacionDonacion(dto);
      Ubicacion ubicacion = par.keySet().iterator().next();
      Donacion donacion = par.get(ubicacion);
      donacionesPorUbicacion.computeIfAbsent(ubicacion, k -> new ArrayList<>()).add(donacion);
    }

    return donacionesPorUbicacion;
  }
/*
  @Override
  public void asignarEntregas(List<Long> entregasId){
    List<Entrega> entregas = entregasId.stream().map(id -> this.buscarPorId(id)).toList();
    entregas.forEach(entrega -> entrega.cambiarEstado(EstadoEntrega.ASIGNADA, "sin motivo"));
    entregas.forEach(repository::save);
  }*/

  private Entrega buscarPorId(Long id) {
    return this.repository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("No se encontró a ninguna entrega con el ID: " + id));
  }

  @Override
  public Entrega asignarEntrega(Long id) {
    Entrega entrega = this.buscarPorId(id);
    entrega.cambiarEstado(EstadoEntrega.ASIGNADA, "Se asigno una entrega a una ruta.");
    return this.repository.save(entrega);
  }
}