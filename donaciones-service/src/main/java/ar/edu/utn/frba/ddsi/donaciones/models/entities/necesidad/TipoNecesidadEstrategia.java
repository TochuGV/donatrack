package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

public interface TipoNecesidadEstrategia {
  public boolean estaSatisfecha();

  public String getClave();

  public void updatePeriodo(Periodo perido);

  public void updateEvento(TipoDeEvento evento);
}
