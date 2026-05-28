package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
@AllArgsConstructor
@Getter
public class MetricasAsignacion {
  private Map<Long, Integer> donacionesPorEntidadBeneficiaria;
  private Map<Long, Integer> donacionesPorNecesidad;
  //si hay mas algoritmos que requieren mas datosExternos, agregamos mas atributos aca,
  //y reducimos los parametros que se pasan al metodo de buscarCandidatos;
}
