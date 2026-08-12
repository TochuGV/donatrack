package ar.edu.utn.frba.ddsi.logistica.models.entities.entrega;

public enum EstadoEntrega {
  PENDIENTE {
    @Override
    public boolean puedeTransicionarA(EstadoEntrega nuevoEstado) {
      return nuevoEstado == ASIGNADA;
    }
  },
  ASIGNADA {
    @Override
    public boolean puedeTransicionarA(EstadoEntrega nuevoEstado) {
      return nuevoEstado == EN_TRASLADO;
    }
  },
  EN_TRASLADO {
    @Override
    public boolean puedeTransicionarA(EstadoEntrega nuevoEstado) {
      return nuevoEstado == ENTREGADA || nuevoEstado == NO_RECIBIDA;
    }
  },
  ENTREGADA {
    @Override
    public boolean puedeTransicionarA(EstadoEntrega nuevoEstado) {
      return false;
    }
  },
  NO_RECIBIDA {
    @Override
    public boolean puedeTransicionarA(EstadoEntrega nuevoEstado) {
      return nuevoEstado == PENDIENTE;
    }
  };
  public abstract boolean puedeTransicionarA(EstadoEntrega nuevoEstado);
}
