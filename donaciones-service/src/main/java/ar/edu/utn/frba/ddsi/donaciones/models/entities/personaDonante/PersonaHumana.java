package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PersonaHumana extends PersonaDonante {
  private String nombre;
  private String apellido;
  private Integer edad;
  private Genero genero;
  private String direccion;
  private MedioContacto medioContactoPreferido;

  // Por ahora lo dejamos manual, se puede poner @NoArgsConstructor y @AllArgsConstructor
  public PersonaHumana(String nombre, String apellido, Integer edad, Genero genero, String direccion, MedioContacto medioContactoPreferido, Documento documento) {
    this.nombre = nombre;
    this.apellido = apellido;
    this.documento = documento;
    this.edad = edad;
    this.genero = genero;
    this.direccion = direccion;
    this.medioContactoPreferido = medioContactoPreferido;
  }
}
