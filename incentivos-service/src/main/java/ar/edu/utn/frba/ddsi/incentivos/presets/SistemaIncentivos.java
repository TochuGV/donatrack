package ar.edu.utn.frba.ddsi.incentivos.presets;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Foto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.TipoMision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.regla.ReglaFactory;
import lombok.Getter;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class SistemaIncentivos { // Aca se establecen todas las instancias de categorías, misiones e insignias con las que vamos a trabajar
  @Getter
  private Categoria categoriaInicial;

  public SistemaIncentivos() {
    this.inicializarRecompensas();
  }

  private void inicializarRecompensas() {
    Insignia insigniaRacha = new Insignia("Racha Solidaria", new Foto("Por donar durante varios meses consecutivos."));
    Insignia insigniaCompletitud = new Insignia("Explorador de Causas", new Foto("Por hacer donaciones en diversas categorías distintas."));
    Insignia insigniaHabil = new Insignia("Gran Donador", new Foto("Por realizar una donación que supere cierta cantidad de bienes."));
    Insignia insigniaExitosas = new Insignia("Impacto Real", new Foto("Por lograr cierta cantidad donaciones recibidas exitosamente por la entidad."));

    Mision racha = new Mision(TipoMision.RACHA, 3, ReglaFactory.crear(TipoMision.RACHA), insigniaRacha);
    Mision completitud = new Mision(TipoMision.COMPLETITUD, 5, ReglaFactory.crear(TipoMision.COMPLETITUD), insigniaCompletitud);
    Mision habilDonador = new Mision(TipoMision.HABIL_DONADOR, 1, ReglaFactory.crear(TipoMision.HABIL_DONADOR), insigniaHabil); // TODO: Se cambio a 1 para testing
    Mision donacionesExitosas = new Mision(TipoMision.DONACIONES_EXITOSAS, 10, ReglaFactory.crear(TipoMision.DONACIONES_EXITOSAS), insigniaExitosas);

    Categoria transformador = new Categoria("Transformador", null, List.of(donacionesExitosas));
    Categoria sostenedor = new Categoria("Sostenedor", transformador, List.of(racha));

    this.categoriaInicial = new Categoria("Colaborador", sostenedor, List.of(habilDonador, completitud));
  }
}