package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import java.util.List;

public interface EntregaService {
  List<EntregaResponse> getAll(Long entidadId, String estado);
  EntregaResponse getById(String id);
  List<EntregaDTO> obtenerEntregasDelDia();
  List<EntregaDTO> obtenerEntregasPendientes();
  Entrega asignarEntrega(String id);
  EntregaResponse cambiarEstadoEntrega(String id, CambioEstadoEntregaRequest request);
  void delete(String id);
  void limpiarEntregasEnTraslado(List<Entrega> entregas);
}
