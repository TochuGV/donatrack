package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

public enum EstadoDonacion {
  EN_DEPOSITO {
    @Override
    public boolean puedeTransicionarA(EstadoDonacion nuevoEstado) {
      return nuevoEstado == ASIGNACION_REALIZADA || nuevoEstado == VENCIDA;
    }
  },
  ASIGNACION_REALIZADA{
    @Override
    public boolean puedeTransicionarA(EstadoDonacion nuevoEstado) {
      return nuevoEstado == LISTA_PARA_ENTREGAR;
    }
  },
  LISTA_PARA_ENTREGAR {
    @Override
    public boolean puedeTransicionarA(EstadoDonacion nuevoEstado) {
      return nuevoEstado == EN_TRASLADO;
    }
  },
  EN_TRASLADO {
    @Override
    public boolean puedeTransicionarA(EstadoDonacion nuevoEstado) {
      return nuevoEstado == ENTREGADA || nuevoEstado == ENTREGA_FALLIDA;
    }
  },
  ENTREGADA {
    @Override
    public boolean puedeTransicionarA(EstadoDonacion nuevoEstado) {
      return false;
    }
  },
  VENCIDA {
    @Override
    public boolean puedeTransicionarA(EstadoDonacion nuevoEstado) {
      return false;
    }
  },
  ENTREGA_FALLIDA {
    @Override
    public boolean puedeTransicionarA(EstadoDonacion nuevoEstado) {
      return nuevoEstado == EN_DEPOSITO;
    }
  };

  public abstract boolean puedeTransicionarA(EstadoDonacion nuevoEstado);
}