package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import java.util.List;

public interface EntregaService {
  List<EntregaDTO> obtenerEntregasDelDia();
  List<EntregaDTO> obtenerEntregasPendientes();
  Entrega asignarEntrega(Long id);

}
