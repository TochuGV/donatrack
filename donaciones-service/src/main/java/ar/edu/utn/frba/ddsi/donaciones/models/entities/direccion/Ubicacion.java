package ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Embeddable
public class Ubicacion {
  @Column(name = "latitud", columnDefinition = "FLOAT", nullable = false)
  private Double latitud;
  @Column(name = "longitud", columnDefinition = "FLOAT", nullable = false)
  private Double longitud;
}