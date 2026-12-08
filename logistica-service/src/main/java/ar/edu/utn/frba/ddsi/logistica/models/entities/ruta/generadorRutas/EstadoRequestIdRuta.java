package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas;

public enum EstadoRequestIdRuta {
  PENDIENTE {
    @Override
    public boolean puedeTransicionarA(EstadoRequestIdRuta nuevoEstado) { return nuevoEstado == REALIZADO || nuevoEstado == FALLIDO; }
  },
  REALIZADO {
    @Override
    public boolean puedeTransicionarA(EstadoRequestIdRuta nuevoEstado) { return false; }
  },
  FALLIDO {
    @Override
    public boolean puedeTransicionarA(EstadoRequestIdRuta nuevoEstado) { return false; }
  };

  public abstract boolean puedeTransicionarA(EstadoRequestIdRuta nuevoEstado);
}