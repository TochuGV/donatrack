package ar.edu.utn.frba.ddsi.logistica.models.entities.entrega;

import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Direccion;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Entrega {
  private Long id;
  private String codigo;
  private Direccion destino;
  private List<Donacion> donaciones;
  private Medida peso;
  private Medida volumen;
  private List<RegistroEstadoEntrega> historialEstadosEntrega = new ArrayList<>();



  public List<RegistroEstadoEntrega> obtenerHistorialEstadosEntrega() {
    return Collections.unmodifiableList(this.historialEstadosEntrega);
  }

  public RegistroEstadoEntrega estadoActual() {
    return this.historialEstadosEntrega.getLast();
  }

  public void cambiarEstado(EstadoEntrega nuevoEstado, String motivo) {
    // TODO: Implementar logica de maquina de estado para validar transicion
    this.estadoActual().setFechaFin(LocalDateTime.now());
    historialEstadosEntrega.add(new RegistroEstadoEntrega(nuevoEstado, motivo));
  }
}
