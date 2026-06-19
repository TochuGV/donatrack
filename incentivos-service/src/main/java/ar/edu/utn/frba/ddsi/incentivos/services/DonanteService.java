package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.ReferenciaExterna;
import java.util.List;

public interface DonanteService {
  List<DonanteResponseDTO> getAll();
  MetricasDonanteResponseDTO findMetricas(Long id);
  List<MisionCompletadaResponseDTO> findMisionesCompletadas(Long id);
  List<InsigniaResponseDTO> findInsignias(Long id);
  void procesarDonacion(ReferenciaExterna referenciaExterna, Donacion donacion);
  void recibirNuevoDonante(ReferenciaExternaDTO request);
  void actualizarImagenMision(Long id, Integer nroMision, ImagenDTO request);
}
