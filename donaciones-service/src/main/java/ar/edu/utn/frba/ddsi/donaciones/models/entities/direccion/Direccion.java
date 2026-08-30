package ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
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
public class Direccion {
  @Embedded
  private Ubicacion ubicacion;
  @Column(name = "calle", columnDefinition = "VARCHAR(50)", nullable = false)
  private String calle;
  @Column(name = "altura", columnDefinition = "INTEGER", nullable = false)
  private Integer altura;
  @Column(name = "ciudad", columnDefinition = "VARCHAR(50)", nullable = false)
  private String ciudad;
  @Column(name = "provincia", columnDefinition = "VARCHAR(50)", nullable = false)
  private String provincia;
  @Column(name = "pais", columnDefinition = "VARCHAR(50)", nullable = false)
  private String pais;
}