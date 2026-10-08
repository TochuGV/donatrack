package ar.edu.utn.frba.ddsi.donaciones.models.entities.representante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Entity
@Table(name = "Representante")
public class Representante {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombre", columnDefinition = "VARCHAR(50)", nullable = false)
  private String nombre;

  @Column(name = "apellido", columnDefinition = "VARCHAR(50)", nullable = false)
  private String apellido;

  @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "medioContactoId")
  private MedioContacto medioContacto;

  public Representante(String nombre, String apellido, MedioContacto medioContacto){
    this.nombre = nombre;
    this.apellido = apellido;
    this.medioContacto = medioContacto;
  }

  public void actualizarMedioContacto(MedioContacto medioContacto) {
    if (medioContacto == null) throw new IllegalArgumentException("El medio de contacto no puede ser nulo.");
    this.medioContacto = medioContacto;
  }
}