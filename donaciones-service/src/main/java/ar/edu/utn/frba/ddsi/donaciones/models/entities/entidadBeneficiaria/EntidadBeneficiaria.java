package ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import java.lang.annotation.Repeatable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EntidadBeneficiaria {
  private Long entidadId; // temporal, solo para la implementacion de esta primera entrega
  private String razonSocial;
  private String direccion;
  private String telefono; // ??
  @Getter(AccessLevel.NONE)
  private List<Representante> representantes = new ArrayList<>();
  //private List<Necesidad> necesidades = new ArrayList<>();

  public List<Representante> obtenerRepresentantes() {
    return Collections.unmodifiableList(this.representantes);
  }

  public void agregarRepresentante(Representante representante) {
    this.representantes.add(representante);
  }

  public void cambiarTelefono(String telefono) {
    this.telefono = telefono;
  }

  public void eliminarRepresentante(Representante representante) {
    this.representantes.remove(representante);
  }




  /*
  public Necesidad encontrarNecesidad(Long id) {
    return necesidades
            .stream()
            .filter(n -> n.getNecesidadId() == id)
            .toList()
            .getFirst();
  }

  public List<Necesidad> obtenerNecesidades() {
    return Collections.unmodifiableList(this.necesidades);
  }

  public void agregarNecesidad(Necesidad necesidad) {
    this.necesidades.add(necesidad);
  }

  public void borrarNecesidad(Long id) {
    if (this.necesidades.stream().noneMatch(n -> n.getNecesidadId() == id)) {
      throw new IllegalArgumentException("Necesidad no encontrada");
    }
    this.necesidades.removeIf(n -> n.getNecesidadId() == id);
  }
*/
/*
  public void actualizarDatos(EntidadUpdateRequest request) {
    if (request.razonSocial() != null) {
      this.razonSocial = request.razonSocial();
    }
    if (request.direccion() != null) {
      this.direccion = request.direccion();
    }
    if (request.telefono() != null) {
      this.telefono = request.telefono();
    }
    if (request.representantes() != null) {
      this.representantes = request.representantes();
    }
  }
  */
}
