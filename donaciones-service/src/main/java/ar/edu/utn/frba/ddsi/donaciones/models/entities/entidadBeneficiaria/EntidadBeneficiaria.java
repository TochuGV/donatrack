package ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor(access  = AccessLevel.PROTECTED)
@Getter
@Setter
@Entity
@Table(name = "EntidadBeneficiaria")
public class EntidadBeneficiaria {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "razonSocial", columnDefinition = "VARCHAR(50)", nullable = false)
  private String razonSocial;

  @Column(name = "descripcion", columnDefinition = "TEXT", nullable = false)
  private String descripcion;

  @Embedded
  private Direccion direccion;

  @Column(name = "telefono", columnDefinition = "VARCHAR(20)", nullable = false)
  private String telefono;

  @Embedded
  private Foto foto;

  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @JoinColumn(name = "entidadBeneficiariaId", referencedColumnName = "id")
  private List<Representante> representantes = new ArrayList<>();

  @Setter(AccessLevel.NONE)
  @Column(name = "usuarioId", unique = true)
  private Long usuarioId;

  public EntidadBeneficiaria(String razonSocial, String descripcion,Direccion direccion, String telefono, Foto foto,List<Representante> representantes) {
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
    this.descripcion = descripcion;
    this.direccion = direccion;
    this.telefono = telefono;
    this.foto = foto;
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

  public void vincularUsuario(Long usuarioId) {
    if (usuarioId == null) {
      throw new IllegalArgumentException("El usuario es obligatorio.");
    }
    if (this.usuarioId != null && !this.usuarioId.equals(usuarioId)) {
      throw new IllegalStateException("Ya está vinculado a otro usuario.");
    }
    this.usuarioId = usuarioId;
  }
}
