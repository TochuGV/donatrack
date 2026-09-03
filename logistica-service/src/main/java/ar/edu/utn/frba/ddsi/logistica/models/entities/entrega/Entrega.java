package ar.edu.utn.frba.ddsi.logistica.models.entities.entrega;

import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Direccion;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity("entrega")
public class Entrega {
  @Id
  private ObjectId id;
  private Direccion destino;
  @Getter(AccessLevel.NONE)
  private List<Donacion> donaciones = new ArrayList<>();
  private Medida peso;
  private Medida volumen;
  @Getter(AccessLevel.NONE)
  private List<RegistroEstadoEntrega> historialEstadosEntrega = new ArrayList<>();

  public Entrega(Direccion destino, Medida peso, Medida volumen) {
    this.destino = destino;
    this.peso = peso;
    this.volumen = volumen;
    this.historialEstadosEntrega.add(new RegistroEstadoEntrega(EstadoEntrega.PENDIENTE, "Estado inicial"));
  }

  public List<Donacion> obtenerDonaciones() {
    return Collections.unmodifiableList(this.donaciones);
  }

  public void agregarDonaciones(Donacion ... donaciones) {
    this.donaciones.addAll(Arrays.asList(donaciones));
  }

  public List<RegistroEstadoEntrega> obtenerHistorialEstadosEntrega() {
    return Collections.unmodifiableList(this.historialEstadosEntrega);
  }

  public RegistroEstadoEntrega estadoActual() {
    return this.historialEstadosEntrega.getLast();
  }

  public void cambiarEstado(EstadoEntrega nuevoEstado, String motivo) {
    if (!this.estadoActual().getEstadoEntrega().puedeTransicionarA(nuevoEstado)) {
      throw new BusinessException("Transición inválida: No es posible pasar desde " + estadoActual().getEstadoEntrega().name() + " a " + nuevoEstado.name());
    }
    this.estadoActual().setFechaFin(LocalDateTime.now());
    historialEstadosEntrega.add(new RegistroEstadoEntrega(nuevoEstado, motivo));
  }
}

