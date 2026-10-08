package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor //Lo necesito para un metodo en bien para instanciar uno
public class Rubro {
  @Column(name="nombreRubro",  columnDefinition = "VARCHAR(50)", nullable = false)
  private String nombre;
  @Column(name="descripcionRubro",  columnDefinition = "TEXT", nullable = false)
  private String descripcion;
}