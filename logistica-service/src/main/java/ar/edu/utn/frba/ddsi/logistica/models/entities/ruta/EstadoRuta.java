package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

public enum EstadoRuta {
  PENDIENTE {
    @Override
    public boolean puedeTransicionarA(EstadoRuta nuevoEstado) {
      return nuevoEstado == EN_PROCESO;
    }
  },
  EN_PROCESO {
    @Override
    public boolean puedeTransicionarA(EstadoRuta nuevoEstado) {
      return nuevoEstado == FINALIZADA;
    }
  },
  FINALIZADA {
    @Override
    public boolean puedeTransicionarA(EstadoRuta nuevoEstado) {
      return false;
    }
  };
  public abstract boolean puedeTransicionarA(EstadoRuta nuevoEstado);
};