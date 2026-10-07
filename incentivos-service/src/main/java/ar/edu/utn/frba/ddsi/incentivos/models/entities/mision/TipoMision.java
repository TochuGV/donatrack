package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

public enum TipoMision {
  RACHA{
    @Override
    public String descripcionMision(Integer cantidadObjetivo){
      return "Realiza una donacion durante " + cantidadObjetivo + " meses consecutivos !";
    }
  },
  COMPLETITUD{
    @Override
    public String descripcionMision(Integer cantidadObjetivo){
      return "Realiza donaciones de " + cantidadObjetivo + " categorias distintas !";
    }
  },
  HABIL_DONADOR{
    @Override
    public String descripcionMision(Integer cantidadObjetivo){
      return "Realiza una donacion que supere " + cantidadObjetivo + " cantidad de bienes !";
    }
  },
  DONACIONES_EXITOSAS{
    @Override
    public String descripcionMision(Integer cantidadObjetivo){
      return "Logra " + cantidadObjetivo + " donaciones  que sean recibidas exitosamente por una entidad beneficiaria!";
    }
  };

  public abstract String descripcionMision(Integer cantidadObjetivo);

}