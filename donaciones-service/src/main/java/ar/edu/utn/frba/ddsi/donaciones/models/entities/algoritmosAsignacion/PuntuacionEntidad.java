package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class PuntuacionEntidad {
  private EntidadBeneficiaria entidad;
  private double puntaje;

}
