package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

public interface TipoNecesidadEstrategia {
  public boolean estaSatisfecha();

  public Periodo getPeriodo(); // Temporal: Posible solucion
}
