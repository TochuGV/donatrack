package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

public enum TipoMision {
  RACHA("Racha solidaria") {
    @Override
    public String descripcionMision(Integer cantidadObjetivo) {
      return "Realizá una donación durante " + cantidadObjetivo
          + (cantidadObjetivo == 1 ? " mes consecutivo." : " meses consecutivos.");
    }
  },
  COMPLETITUD("Completitud") {
    @Override
    public String descripcionMision(Integer cantidadObjetivo) {
      return "Realizá donaciones en " + cantidadObjetivo
          + (cantidadObjetivo == 1 ? " categoría distinta." : " categorías distintas.");
    }
  },
  HABIL_DONADOR("Hábil donador") {
    @Override
    public String descripcionMision(Integer cantidadObjetivo) {
      return "Realizá una donación que supere "
          + (cantidadObjetivo == 1 ? "1 bien." : cantidadObjetivo + " bienes.");
    }
  },
  DONACIONES_EXITOSAS("Donaciones exitosas") {
    @Override
    public String descripcionMision(Integer cantidadObjetivo) {
      return "Lográ " + cantidadObjetivo
          + (cantidadObjetivo == 1
              ? " donación recibida exitosamente por una entidad beneficiaria."
              : " donaciones recibidas exitosamente por entidades beneficiarias.");
    }
  };

  private final String nombre;

  TipoMision(String nombre) {
    this.nombre = nombre;
  }

  public String getNombre() {
    return this.nombre;
  }

  public abstract String descripcionMision(Integer cantidadObjetivo);
}