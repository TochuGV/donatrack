package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EntregaService {
  List<EntregaResponse> getAll(Long entidadId, String estado);
  Page<EntregaResponse> obtenerEntregasPaginadas(Long entidadId, List<String> estados, Pageable pageable);
  Page<EntregaResponse> obtenerEntregasEnTraslado(Long entidadId, Pageable pageable);
  Page<DonacionDTO> obtenerDonacionesEnTraslado(Long humanoId, Long juridicaId, Pageable pageable);
  EntregaResponse getById(String id);
  List<EntregaDTO> obtenerEntregasDelDia();
  List<EntregaDTO> obtenerEntregasPendientes();
  Entrega asignarEntrega(String id);
  EntregaResponse cambiarEstadoEntrega(String id, CambioEstadoEntregaRequest request);
  void delete(String id);
  void limpiarEntregasEnTraslado(List<Entrega> entregas);
}
