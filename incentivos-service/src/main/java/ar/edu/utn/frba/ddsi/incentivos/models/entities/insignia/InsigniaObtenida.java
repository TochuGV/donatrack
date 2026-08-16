package ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class InsigniaObtenida {
  private Insignia insignia;
  private Imagen imagen;

  public InsigniaObtenida(Insignia insignia) {
    this.insignia = insignia;
  }
}
