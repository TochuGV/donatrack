package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "Subcategoria")
public class Subcategoria {
  @Setter
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombre", columnDefinition = "VARCHAR(50)", nullable = false)
  private String nombre;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name="categoriaId")
  private Categoria categoria;

  @Enumerated(EnumType.STRING)
  @Column(name = "unidadDePeso", columnDefinition = "VARCHAR(6)",nullable = false)
  private Unidad unidadDePeso; //para saber si el peso se mide con gramos o litros

  public Subcategoria(String nombre, Categoria categoria, Unidad unidadDePeso) {
    this.nombre = nombre;
    this.categoria = categoria;
    this.unidadDePeso = unidadDePeso;
  }
}
