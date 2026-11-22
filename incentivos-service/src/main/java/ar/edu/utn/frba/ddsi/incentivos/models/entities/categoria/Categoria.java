package ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
@Table(name = "Categoria")
public class Categoria {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Setter
  @Column(name="nombre", columnDefinition = "VARCHAR(50)", nullable = false)
  private String nombre;

  @Setter
  @OneToOne
  @JoinColumn(name = "siguienteCategoriaId")
  private Categoria siguienteCategoria;

  @Getter(AccessLevel.NONE)
  @ManyToMany
  @JoinTable(name = "MisionPorCategoria", joinColumns = @JoinColumn(name="categoriaId"), inverseJoinColumns = @JoinColumn(name="misionId"))
  @OrderColumn(name = "posicion")
  private List<Mision> misiones = new ArrayList<>();

  public Categoria(String nombre, Categoria siguienteCategoria, List<Mision> misiones) {
    this.nombre = nombre;
    this.siguienteCategoria = siguienteCategoria;
    this.misiones = misiones;
  }

  public Mision obtenerPrimeraMision() {
    if (misiones != null && !misiones.isEmpty()) return misiones.getFirst();
    return null;
  }

  public Mision obtenerSiguienteMision(Mision misionActual) {
    if (misionActual == null) return null;
    int index = misiones.indexOf(misionActual);
    if (index != -1 && index + 1 < misiones.size()) return misiones.get(index + 1);
    return null;
  }

  public List<Mision> obtenerMisionesSiguientes(Mision misionActual) {
    if (misionActual == null) return null;
    int index = misiones.indexOf(misionActual);
    if (index != -1 && index + 1 < misiones.size())
      return new ArrayList<>(misiones.subList(index + 1, misiones.size()));

    return null;
  }

  public Mision obtenerMisionAnterior(Mision misionActual) {
    if (misionActual == null) return null;
    int index = misiones.indexOf(misionActual);
    if (index > 0 && index + 1 <= misiones.size()) return misiones.get(index - 1);
    return null;
  }

  public List<Mision> obtenerMisiones() {
    return Collections.unmodifiableList(this.misiones);
  }

  public boolean tieneSiguiente() {
    return this.siguienteCategoria != null;
  }
}
