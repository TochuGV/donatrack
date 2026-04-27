package ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import java.util.ArrayList;
import java.util.List;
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
  private List<String> representantes = new ArrayList<>();
  private List<Necesidad> necesidades = new ArrayList<>();


  public Necesidad findNecesidadById(Long id) {
    return necesidades.stream().filter(n -> n.getNecesidadId() == id).toList().getFirst();
  }

  public List<Necesidad> findAll() {
    return this.getNecesidades();
  }

  public void agregarNecesidad(Necesidad necesidad) {
    this.necesidades.add(necesidad);
  }

  public void deleteNecesidadById(long iD) {
    if (this.necesidades.stream().noneMatch(n -> n.getNecesidadId() == iD)) {
      throw new IllegalArgumentException("Necesidad no encontrada");
    }
    this.necesidades.removeIf(n -> n.getNecesidadId() == iD);
  }

  public List<String> obtenerRepresentantes() {
    return this.getRepresentantes();
  }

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
}
