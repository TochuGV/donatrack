package ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EntidadBeneficiaria {
  private long entidadId; // temporal, solo para la implementacion de esta primera entrega
  private String razonSocial;
  private String direccion;
  private String telefono; // ??
  private List<String> representantes = new ArrayList<>();
  private List<Necesidad> necesidades = new ArrayList<>();


  public Necesidad findNecesidadById(Long id) {
    return necesidades.stream().filter(n -> n.getNecesidadId() == id).toList().getFirst();
  }

}
