package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.mappers.ViajeMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.viaje.Viaje;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Parada;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.ViajeRepository;
import ar.edu.utn.frba.ddsi.logistica.services.ViajeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ViajeServiceImpl implements ViajeService {
  private final ViajeRepository repository;
  private final CamionRepository camionRepository;
  private final ViajeMapper mapper;

  @Override
  public List<ViajeResponse> getAll(Boolean activo, Long entidadId, Long humanoId, Long juridicaId) {
    long idsInformados = Stream.of(entidadId, humanoId, juridicaId)
        .filter(Objects::nonNull)
        .count();
    if (idsInformados > 1) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "Solo se puede informar uno entre entidadId, humanoId y juridicaId."
      );
    }

    return this.repository.findAll().stream()
        .filter(viaje -> activo == null || viaje.isActivo() == activo)
        .filter(viaje -> idsInformados == 0 || this.coincideId(viaje, entidadId, humanoId, juridicaId))
        .map(this.mapper::toResponse)
        .toList();
  }

  @Override
  public ViajeResponse getById(String id) {
    Viaje viaje = this.repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró ningún viaje con el ID: " + id));
    return this.mapper.toResponse(viaje);
  }

  @Override
  public ViajeResponse getByPatente(String patente) {
    return this.mapper.toResponse(this.findViajeActivoByPatente(patente));
  }

  @Override
  public void actualizarViaje(String patente, Ubicacion nuevaUbicacion) {
    Viaje viaje = this.findViajeActivoByPatente(patente);
    viaje.actualizarUbicacion(nuevaUbicacion);
    this.repository.save(viaje);
  }

  private Viaje findViajeActivoByPatente(String patente) {
    Camion camion = this.camionRepository.findByPatente(patente)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró ningún camión con patente: " + patente));

    return this.repository.findAll().stream()
        .filter(Viaje::isActivo)
        .filter(viaje -> viaje.getRuta() != null && viaje.getRuta().getCamionAsociado() != null)
        .filter(viaje -> camion.getId().equals(viaje.getRuta().getCamionAsociado().getId()))
        .findFirst()
        .orElseThrow(() -> new ResourceNotFoundException(
            "No se encontró ningún viaje activo para la patente: " + patente));
  }

  private boolean coincideId(Viaje viaje, Long entidadId, Long humanoId, Long juridicaId) {
    return obtenerDonaciones(viaje).anyMatch(donacion ->
        (entidadId != null && entidadId.equals(donacion.getIdEntidad()))
            || (humanoId != null && humanoId.equals(donacion.getIdDonanteHumano()))
            || (juridicaId != null && juridicaId.equals(donacion.getIdDonanteJuridico()))
    );
  }

  private Stream<Donacion> obtenerDonaciones(Viaje viaje) {
    return viaje.getRuta().getParadas().stream()
        .map(Parada::getEntregaAsociada)
        .filter(Objects::nonNull)
        .flatMap(entrega -> entrega.obtenerDonaciones().stream());
  }
}


