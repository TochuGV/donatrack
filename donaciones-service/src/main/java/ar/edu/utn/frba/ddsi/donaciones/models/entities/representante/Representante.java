package ar.edu.utn.frba.ddsi.donaciones.models.entities.representante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

  @OneToOne
  @JoinColumn(name = "medioContactoId")
  private MedioContacto medioContacto;
  //AVISO: NO SE PUEDE HACER QUE MEDIO DE CONTACTO SEA UNA ENTIDAD Y QUE SEA EMBEBIBLE A LA VEZ
  //ESTO HAY QUE CAMBIARLO YA SEA EN DOMINIO O EN PERSISTENCIA
}
