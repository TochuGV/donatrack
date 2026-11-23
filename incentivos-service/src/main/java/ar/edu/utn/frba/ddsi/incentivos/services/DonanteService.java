package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DonanteService {
  List<DonanteResponse> findAll();
  MetricasDonanteResponse findMetricas(Long id, TipoDonante tipoDonante);
  Page<MisionCompletadaResponse> findMisionesCompletadas(Long id, TipoDonante tipoDonante, Pageable pageable);

  Page<InsigniaResponse> findInsignias(Long id, TipoDonante tipoDonante, Pageable pageable);
  void procesarDonacion(Long id, TipoDonante tipoDonante, Donacion donacion);
  void recibirNuevoDonante(ReferenciaExternaDTO request);
  void actualizarImagenMision(Long id, TipoDonante tipoDonante, Integer nroMision, ImagenDTO request);
  RegistroPublicacionResponse obtenerPublicacionMision(Long id, TipoDonante tipoDonante, Integer nroMision);
  RegistroPublicacionResponse registrarPublicacionMision(Long id, TipoDonante tipoDonante, Integer nroMision, RegistroPublicacionRequest request);
}
