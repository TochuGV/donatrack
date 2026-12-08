package ar.edu.utn.frba.ddsi.logistica.models.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EntregaRepository {
  Entrega save(Entrega entrega);
  List<Entrega> findAll();
  Optional<Entrega> findById(String id);
  void delete(Entrega entrega);
  Optional<String> findByDonacionId(Long donacionId);
  Page<Entrega> findEntregasByEntidadId(Long entidadId, List<EstadoEntrega> estados, Pageable pageable);
  Page<Entrega> findEntregasEnTrasladoByEntidadId(Long entidadId, Pageable pageable);
  Page<Donacion> findDonacionesEnTrasladoByDonanteId(Long humanoId, Long juridicaId, Pageable pageable);
}
