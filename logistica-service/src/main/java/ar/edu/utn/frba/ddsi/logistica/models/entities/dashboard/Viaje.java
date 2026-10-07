package ar.edu.utn.frba.ddsi.logistica.models.entities.dashboard;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Parada;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Direccion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity("viaje")
public class Viaje {
  @Id
  private ObjectId id;
  private Ruta ruta;
  private Ubicacion ubicacionActual;
  private LocalDateTime fechaUltimaActualizacion;
  private List<Ubicacion> ubicacionesParadas;
  private boolean activo;

  public Viaje(Ruta ruta, Ubicacion ubicacionInicial) {
    this.ruta = ruta;
    this.ubicacionActual = ubicacionInicial;
    this.fechaUltimaActualizacion = LocalDateTime.now();
    this.activo = true;
    this.setUbicacionesParadas(ruta);
  }

  public void actualizarUbicacion(Ubicacion ubicacion) {
    this.ubicacionActual = ubicacion;
  }

  public Double calcularPorcentajeAvance() {
    return null;
  }

  public Camion obtenerCamion() {
    return this.ruta.getCamionAsociado();
  }

  public void finalizarViaje() {
    this.activo = false;
  }

  private void setUbicacionesParadas(Ruta ruta) {
    this.ubicacionesParadas = ruta.getParadas().stream().map(p -> p.getEntregaAsociada().getDestino().getUbicacion()).toList();
  }
}
