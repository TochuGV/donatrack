package ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "CategoriaCompletada")
public class CategoriaCompletada {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "categoriaId", nullable = false)
  private Categoria categoria;

  @Column(name = "fecha", nullable = false)
  private LocalDate fecha;

  @ManyToOne
  @JoinColumns({
          @JoinColumn(name = "donanteId", referencedColumnName = "id"),
          @JoinColumn(name = "tipoDonante", referencedColumnName = "tipoDonante")
  })
  private Donante donante;

  public CategoriaCompletada(Categoria categoria, LocalDate fecha, Donante donante) {
    this.categoria = categoria;
    this.fecha = fecha;
    this.donante = donante;
  }
}
