package ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "InsigniaObtenida")
public class InsigniaObtenida {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "insigniaId", nullable = false)
  private Insignia insignia;

  @Setter
  @Embedded
  private Imagen imagen;

  public InsigniaObtenida(Insignia insignia) {
    this.insignia = insignia;
  }
}
