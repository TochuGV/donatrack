package ar.edu.utn.frba.ddsi.logistica.models.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas.RequestIdRuta;
import java.util.List;
import java.util.Optional;

public interface RequestIdRutaRepository {
  List<RequestIdRuta> findAll();
  Optional<RequestIdRuta> findById(String requestId);
  RequestIdRuta save(RequestIdRuta requestId);
  List<RequestIdRuta> findAllPendientes();
  void saveAll(List<RequestIdRuta> requests);
  long countPendientes();
}
