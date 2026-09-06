package ar.edu.utn.frba.ddsi.logistica.models.entities.dashboard;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity("viaje")
public class Viaje {
  @Id
  private ObjectId id;
  private Ruta ruta;
  private Ubicacion ubicacionActual;
  private LocalDateTime fechaUltimaActualizacion;
  private boolean activo;

  public Viaje(Ruta ruta, Ubicacion ubicacionInicial) {
    this.ruta = ruta;
    this.ubicacionActual = ubicacionInicial;
    this.fechaUltimaActualizacion = LocalDateTime.now();
    this.activo = true;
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
}
