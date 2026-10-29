package ar.edu.utn.frba.ddsi.donaciones.models.entities.importador;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@NoArgsConstructor(access = AccessLevel.PUBLIC)
@Getter
@Setter
@Entity
@Table(name = "Importacion")
public class Importacion {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "fecha", columnDefinition = "DATE", nullable = false)
  private LocalDate fecha = LocalDate.now();

  @Column(name = "exitos", columnDefinition = "INTEGER", nullable = false)
  private Integer exitos = 0;

  @Column(name = "fallos", columnDefinition = "INTEGER", nullable = false)
  private Integer fallos = 0;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado", length = 20)
  private EstadoImportacion estado = EstadoImportacion.EN_PROCESO;

  public void incrementarExitos(int cantidad) {
    this.exitos = (this.exitos != null ? this.exitos : 0) + cantidad;
  }

  public void incrementarFallos(int cantidad) {
    this.fallos = (this.fallos != null ? this.fallos : 0) + cantidad;
  }

  public void finalizar() {
    this.estado = EstadoImportacion.FINALIZADA;
  }

  public void marcarError() {
    this.estado = EstadoImportacion.ERROR;
  }
}
