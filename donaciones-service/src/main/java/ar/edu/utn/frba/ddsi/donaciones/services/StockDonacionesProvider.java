package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.StockDonaciones;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.conEstadoActual;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class StockDonacionesProvider {

  private final DonacionRepository donacionRepository;

  @Cacheable(value = "stockDonaciones")
  @Transactional(readOnly = true)
  public StockDonaciones obtenerStock() {
    long enDeposito = donacionRepository.count(Specification.where(conEstadoActual(EstadoDonacion.EN_DEPOSITO)));
    long vencidas = donacionRepository.count(Specification.where(conEstadoActual(EstadoDonacion.VENCIDA)));
    return new StockDonaciones(enDeposito, vencidas);
  }
}
