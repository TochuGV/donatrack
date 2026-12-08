package ar.edu.utn.frba.ddsi.logistica.models.entities.camion;

import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.IndexOptions;
import dev.morphia.annotations.Indexed;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity("camion")
public class Camion {
  @Id
  private ObjectId id;
  @Indexed(options = @IndexOptions(unique = true))
  private String patente;
  private Medida capacidadEnVolumen;
  private Medida altura;
  private Medida capacidadDeCarga;
  private boolean disponible;
  @Setter
  private Chofer chofer;

  public Camion(String patente, Medida capacidadEnVolumen, Medida altura, Medida capacidadDeCarga, Chofer chofer){
    this.patente = patente;
    this.capacidadEnVolumen = capacidadEnVolumen;
    this.altura = altura;
    this.capacidadDeCarga = capacidadDeCarga;
    this.disponible = true;
    this.chofer = chofer;
  }

  public void asignarRuta() {
    this.disponible = false;
  }

  public void liberar() {
    this.disponible = true;
  }
}
