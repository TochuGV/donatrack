package ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class EntidadBeneficiaria {
  private String razonSocial;
  private String direccion;
  private String telefono; // ??
  private List<String> representantes;
  private List<Necesidad> necesidades;
}
