package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;

import java.util.List;

public interface DonanteService {
  List<DonanteResponseDTO> findAll();
  MetricasDonanteResponseDTO findMetricas(Long id, TipoDonante tipoDonante);
  List<MisionCompletadaResponseDTO> findMisionesCompletadas(Long id, TipoDonante tipoDonante);
  List<InsigniaResponseDTO> findInsignias(Long id, TipoDonante tipoDonante);
  void procesarDonacion(Long id, TipoDonante tipoDonante, Donacion donacion);
  void recibirNuevoDonante(ReferenciaExternaDTO request);
  void actualizarImagenMision(Long id, TipoDonante tipoDonante, Integer nroMision, ImagenDTO request);
}
