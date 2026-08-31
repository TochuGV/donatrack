package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosNecesidades;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface NecesidadRepository extends JpaRepository<Necesidad, Long> {
  void deleteByEntidadBeneficiaria(EntidadBeneficiaria entidad);

  default List<Necesidad> getAllFiltered(FiltrosNecesidades filtros) {
    // Llamamos al findAll() que nos regala JpaRepository para traerlas de MySQL
    return findAll().stream()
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
}