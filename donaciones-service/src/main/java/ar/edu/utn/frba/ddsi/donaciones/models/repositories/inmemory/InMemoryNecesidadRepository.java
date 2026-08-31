/*package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosNecesidades;
import java.time.LocalDate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryNecesidadRepository implements NecesidadRepository {
  private final List<Necesidad> necesidades = new ArrayList<>();
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

  @Override
  public List<Necesidad> findAll() {
    return new ArrayList<>(necesidades);
  }

  @Override
  public Optional<Necesidad> findById(Long id) {
    return necesidades.stream().
        filter(necesidad -> necesidad.getId().equals(id)).findFirst();
  }

  @Override
  public Necesidad save(Necesidad necesidad) {
    if (necesidad.getId() == null) {
      necesidad.setId(generadorId.siguiente());
      necesidades.add(necesidad);
    }
    return necesidad;
  }

  @Override
  public void delete(Necesidad necesidad) {
    necesidades.removeIf(c -> c.getId().equals(necesidad.getId()));
  }

  @Override
  public void deleteByEntidadBeneficiaria(EntidadBeneficiaria entidad) {
    this.necesidades.removeIf(necesidad ->
        necesidad.getEntidadBeneficiaria().equals(entidad)
    );
  }

  @Override
  public List<Necesidad> getAllFiltered(FiltrosNecesidades filtros) {
    return necesidades.stream()
        .filter(n -> filtros.getEsRecurrente() == null || n.esRecurrente().equals(filtros.getEsRecurrente()))
        .filter(n -> {
          if (filtros.getEstaSatisfecha() == null || filtros.getCantidadesRecibidas() == null)
            return true;
          Integer cantidadRecibida = filtros.getCantidadesRecibidas().getOrDefault(n.getId(), 0);
          return n.estaSatisfecha(cantidadRecibida).equals(filtros.getEstaSatisfecha());
        })
        .filter(n -> filtros.getEstaVencida() == null || n.estaVencida().equals(filtros.getEstaVencida()))
        .filter(n -> {
          if (filtros.getFechaFinalizacion() == null) return true;
          LocalDate fechaFinal = n.getFechaFinal();
          return fechaFinal != null && fechaFinal.equals(filtros.getFechaFinalizacion());
        })
        .filter(n -> filtros.getEntidadId() == null || n.getEntidadBeneficiaria().getId().equals(filtros.getEntidadId()))
        .toList();
  }
}*/