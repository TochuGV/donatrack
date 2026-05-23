package ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EntidadBeneficiaria {
  private Long id;
  private String razonSocial;
  private Direccion direccion;
  private String telefono;
  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  private List<Representante> representantes = new ArrayList<>();

  public List<Representante> obtenerRepresentantes() {
    return Collections.unmodifiableList(this.representantes);
  }

  public void reemplazarRepresentantes(List<Representante> representantes) {
    this.representantes.addAll(representantes);
  }

  public void cambiarTelefono(String telefono) {
    this.telefono = telefono;
  }

  /*
  public void eliminarRepresentante(String nombre, String apellido) {
    Representante representante = this.representantes.stream().filter(r ->
            r.getNombre().equals(nombre) && r.getApellido().equals(apellido))
        .findAny()
        .orElseThrow(() -> new IllegalArgumentException("No se encontró el representante con esos criterios"));
    this.representantes.remove(representante);
  */
}
