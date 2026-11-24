package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.InsigniaObtenida;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "MisionCompletada")
public class MisionCompletada {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "misionId", nullable = false)
  private Mision mision;

  @Column(name = "fecha", nullable = false)
  private LocalDate fechaCompletada;

  @OneToOne(cascade = CascadeType.ALL)
  @JoinColumn(name = "insigniaCompletadaId", nullable = false)
  private InsigniaObtenida insigniaObtenida;

  @Column(name = "nroMisionCompletada", nullable = false)
  private Integer nroMisionCompletada; // Es una forma de llevar registro en que orden fue completando el donante y, a su vez, una especie de ID

  @ManyToOne
  @JoinColumns({
          @JoinColumn(name = "donanteId", referencedColumnName = "id"),
          @JoinColumn(name = "tipoDonante", referencedColumnName = "tipoDonante")
  })
  private Donante donante;

  @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "registroPublicacionId")
  private RegistroPublicacion registroPublicacion;

  public MisionCompletada(Mision mision, LocalDate fechaCompletada, InsigniaObtenida insigniaObtenida, Integer nroMisionCompletada, Donante donante) {
    this.mision = mision;
    this.fechaCompletada = fechaCompletada;
    this.insigniaObtenida = insigniaObtenida;
    this.nroMisionCompletada = nroMisionCompletada;
    this.donante = donante;
  }

  public boolean fuePublicada() {
    return this.registroPublicacion != null;
  }

  public void registrarPublicacion(RegistroPublicacion registroPublicacion) {
    this.registroPublicacion = registroPublicacion;
  }
}
