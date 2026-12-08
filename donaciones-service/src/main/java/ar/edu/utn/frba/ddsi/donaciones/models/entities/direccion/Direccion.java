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
@Embeddable
public class Direccion {
  @Embedded
  private Ubicacion ubicacion;
  @Column(name = "calle", columnDefinition = "VARCHAR(50)")
  private String calle;
  @Column(name = "altura", columnDefinition = "INTEGER")
  private Integer altura;
  @Column(name = "ciudad", columnDefinition = "VARCHAR(50)")
  private String ciudad;
  @Column(name = "provincia", columnDefinition = "VARCHAR(50)")
  private String provincia;
  @Column(name = "pais", columnDefinition = "VARCHAR(50)")
  private String pais;

  public Direccion (Ubicacion ubicacion, String calle, Integer altura, String ciudad, String provincia, String pais) {
    this.ubicacion = ubicacion;
    this.altura = altura;
    this.calle = calle;
    this.ciudad = ciudad;
    this.pais = pais;
    this.provincia = provincia;
  }
}