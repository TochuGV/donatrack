package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import java.util.List;

public interface EntregaService {
  List<EntregaDTO> obtenerEntregasDelDia();
  List<EntregaDTO> obtenerEntregasPendientes();
  //void asignarEntregas(List<Long> entregasId);

}
