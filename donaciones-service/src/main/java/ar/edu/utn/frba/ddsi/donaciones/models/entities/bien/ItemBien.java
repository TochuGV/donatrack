package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.utils.ClaveAgrupacion;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "ItemBien")
public class ItemBien {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  @Embedded
  private Bien bien;

  @Column(name = "cantidad", columnDefinition = "INTEGER", nullable = false)
  private Integer cantidad;

  public ClaveAgrupacion obtenerClaveAgrupacion() {
    return bien.obtenerClaveAgrupacion();
  }

  public Medida obtenerVolumenTotal() {
    return new Medida(bien.obtenerVolumen().getValor() * cantidad, Unidad.CENTIMETRO_CUB);
  }

  public Medida obtenerPesoTotal() {
    double pesoUnitario = (bien.getPeso() != null && bien.getPeso().getValor() != null)
        ? bien.getPeso().getValor()
        : 0.0;
    double pesoRedondeado = BigDecimal.valueOf(pesoUnitario)
        .multiply(BigDecimal.valueOf(cantidad))
        .setScale(2, RoundingMode.HALF_UP)
        .doubleValue();
    return new Medida(pesoRedondeado, Unidad.KILOGRAMOS);
  }

  public Subcategoria obtenerSubcategoria() {
    return bien.getSubcategoria();
  }

  public String obtenerDescripcion() {
    return bien.getDescripcion();
  }

  public ItemBien(Bien bien, Integer cantidad) {
    this.bien = bien;
    this.cantidad = cantidad;
  }
}
