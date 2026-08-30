package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.utils.ClaveAgrupacion;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "ItemBien")
public class ItemBien {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  @OneToOne(cascade = CascadeType.ALL)
  @JoinColumn(name = "bienId")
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
    return new Medida(bien.getPeso().getValor() * cantidad, Unidad.KILOGRAMOS);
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
