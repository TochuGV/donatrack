package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;

public interface EntregaService {
  List<EntregaDTO> obtenerEntregasDelDia();
  List<EntregaDTO> obtenerEntregasPendientes();
  List<EntregaResponse> getAll();
  EntregaResponse getById(Long id);
  EntregaResponse cambiarEstadoEntrega(Long id, CambioEstadoEntregaRequest request);
  void delete(Long id);
  Entrega asignarEntrega(Long id);
}
