package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.regla.Regla;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
@Table(name = "Mision")
public class Mision {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(name = "tipoMision", columnDefinition = "VARCHAR(25)", nullable = false)
  private TipoMision tipo;

  @Column(name = "cantidadObjetivo", nullable = false)
  private Integer cantidadObjetivo;

  @ManyToOne
  @JoinColumn(name = "reglaId", nullable = false)
  private Regla regla;

  @ManyToOne
  @JoinColumn(name = "insigniaId", nullable = false)
  private Insignia insignia;

  public Mision (TipoMision tipo, Integer cantidadObjetivo, Regla regla, Insignia insignia) {
    this.tipo = tipo;
    this.cantidadObjetivo = cantidadObjetivo;
    this.regla = regla;
    this.insignia = insignia;
  }

  public String obtenerDescripcion() {
    return this.tipo.descripcionMision(this.cantidadObjetivo);
  }
}
