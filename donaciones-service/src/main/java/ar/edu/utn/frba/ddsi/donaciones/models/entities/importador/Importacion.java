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

  @Column(name = "total_registros")
  private Integer totalRegistros = 0;

  @Column(name = "porcentaje")
  private Integer porcentaje = 0;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado", length = 20)
  private EstadoImportacion estado = EstadoImportacion.EN_PROCESO;

  public void incrementarExitos(int cantidad) {
    this.exitos = (this.exitos != null ? this.exitos : 0) + cantidad;
  }

  public void incrementarFallos(int cantidad) {
    this.fallos = (this.fallos != null ? this.fallos : 0) + cantidad;
  }

  public void calcularPorcentaje() {
    if (this.estado == EstadoImportacion.FINALIZADA) {
      this.porcentaje = 100;
      return;
    }
    if (this.totalRegistros != null && this.totalRegistros > 0) {
      int procesados = (this.exitos != null ? this.exitos : 0) + (this.fallos != null ? this.fallos : 0);
      int calc = (int) Math.round(((double) procesados / this.totalRegistros) * 100);
      this.porcentaje = Math.min(99, Math.max(0, calc));
    }
  }

  public Integer getPorcentaje() {
    if (this.estado == EstadoImportacion.FINALIZADA) {
      return 100;
    }
    if (this.porcentaje != null && this.porcentaje > 0) {
      return this.porcentaje;
    }
    if (this.totalRegistros != null && this.totalRegistros > 0) {
      int procesados = (this.exitos != null ? this.exitos : 0) + (this.fallos != null ? this.fallos : 0);
      return Math.min(99, (int) Math.round(((double) procesados / this.totalRegistros) * 100));
    }
    return this.porcentaje != null ? this.porcentaje : 0;
  }

  public void finalizar() {
    this.estado = EstadoImportacion.FINALIZADA;
    this.porcentaje = 100;
  }

  public void marcarError() {
    this.estado = EstadoImportacion.ERROR;
  }
}
