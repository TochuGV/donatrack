package ar.edu.utn.frba.ddsi.logistica.models.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas.RequestIdRuta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RequestIdRutaRepository {
  List<RequestIdRuta> findAll();
  Optional<RequestIdRuta> findById(String requestId);
  RequestIdRuta save(RequestIdRuta requestId);
  Page<RequestIdRuta> findAllPendientes(Pageable pageable);
  List<RequestIdRuta> findAllPendientesList();
  void saveAll(List<RequestIdRuta> requests);
  long countPendientes();
}
