package ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EntidadBeneficiaria {
  private Long id;
  private String razonSocial;
  private Direccion direccion;
  private String telefono;
  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  private List<Representante> representantes = new ArrayList<>();

  public EntidadBeneficiaria(String razonSocial, Direccion direccion, String telefono, List<Representante> representantes) {
    if (razonSocial == null || razonSocial.isBlank()) {
      throw new IllegalArgumentException("La razón social es obligatoria.");
    }
    if (direccion == null) {
      throw new IllegalArgumentException("La dirección es obligatoria.");
    }
    if (telefono == null || telefono.isBlank()) {
      throw new IllegalArgumentException("El teléfono es obligatorio.");
    }

    this.razonSocial = razonSocial;
    this.direccion = direccion;
    this.telefono = telefono;
    representantes.forEach(this::agregarRepresentante);

    // En este constructor, se valida que al menos se ingrese un representante en el momento de la creación de una entidad beneficiaria.
    // No tiene porque ser así necesariamente.
  }

  public List<Representante> obtenerRepresentantes() {
    return Collections.unmodifiableList(this.representantes);
  }

  public void agregarRepresentante(Representante representante) {
    if (representante == null) throw new IllegalArgumentException("El representante no puede ser nulo.");
    this.representantes.add(representante);
  }

  public void reemplazarRepresentantes(List<Representante> representantes) {
    this.representantes.clear();
    this.representantes.addAll(representantes);
  }

  public void cambiarTelefono(String telefono) {
    this.telefono = telefono;
  }

}
