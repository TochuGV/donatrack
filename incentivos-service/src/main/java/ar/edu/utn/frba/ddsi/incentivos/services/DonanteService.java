package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.donante.DonanteResponseDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.InsigniaResponseDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.MetricasDonanteResponseDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.MisionCompletadaResponseDTO;
import java.util.List;

public interface DonanteService {
  MetricasDonanteResponseDTO findMetricas(Long id);
  List<MisionCompletadaResponseDTO> findMisionesCompletadas(Long id);
  List<InsigniaResponseDTO> findInsignias(Long id);
  List<DonanteResponseDTO> getAll();
}
