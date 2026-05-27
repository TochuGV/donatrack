package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.TipoMision;

public class ReglaFactory {
  public static Regla crear(TipoMision tipo) {
    return switch(tipo) {
      case RACHA -> new ReglaRacha();
      case COMPLETITUD -> new ReglaCompletitud();
      case HABIL_DONADOR -> new ReglaHabilDonador();
      case DONACIONES_EXITOSAS -> new ReglaDonacionesExitosas();
      default -> throw new IllegalArgumentException("Tipo de misión desconocida: " + tipo);
    };
  }
}
