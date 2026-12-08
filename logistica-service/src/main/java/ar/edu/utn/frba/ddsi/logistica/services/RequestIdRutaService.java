package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RequestIdRutaResponse;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RequestIdRutaService {
  List<RequestIdRutaResponse> getAll();
  Page<RequestIdRutaResponse> getAllPendientes(Pageable pageable);
}
