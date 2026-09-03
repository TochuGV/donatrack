package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "Categoria")
public class Categoria {
  @Setter
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombre", columnDefinition = "VARCHAR(50)", nullable = false)
  private String nombre;

  @Enumerated(EnumType.STRING)
  @Column(name = "tipoProducto", columnDefinition = "VARCHAR(10)", nullable = false)
  private TipoDeProducto tipoDeProducto;

  public Categoria(String nombre, TipoDeProducto tipoDeProducto) {
    this.nombre = nombre;
    this.tipoDeProducto = tipoDeProducto;
  }
}
