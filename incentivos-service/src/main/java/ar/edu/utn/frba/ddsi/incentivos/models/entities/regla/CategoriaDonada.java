package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "CategoriaDonada")
public class CategoriaDonada {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "categoriaDonada", columnDefinition = "VARCHAR(50)", nullable = false)
  private String categoriaDonada;

  @ManyToOne
  @JoinColumn(name = "reglaId", nullable = false)
  private ReglaCompletitud regla;

  public CategoriaDonada(String categoriaDonada, ReglaCompletitud regla) {
    this.categoriaDonada = categoriaDonada;
    this.regla = regla;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof CategoriaDonada that)) return false;
    return categoriaDonada != null && categoriaDonada.equals(that.categoriaDonada);
  }

  @Override
  public int hashCode() {
    return categoriaDonada != null ? categoriaDonada.hashCode() : 0;
  }
}
