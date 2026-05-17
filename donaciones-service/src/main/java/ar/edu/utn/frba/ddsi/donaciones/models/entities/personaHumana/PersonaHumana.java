package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PersonaHumana extends PersonaDonante {
  private String nombre;
  private String apellido;
  private Edad edad;
  private Genero genero;
  private String direccion;
  private MedioContacto medioContactoPreferido;

  // Por ahora lo dejamos manual, se puede poner @NoArgsConstructor y @AllArgsConstructor
  public PersonaHumana(String nombre, String apellido, Documento documento, Edad edad, Genero genero, String direccion, MedioContacto medioContactoPreferido, MedioContacto ... mediosContacto) {
    super(documento, mediosContacto);

    if (nombre == null || nombre.isBlank()) {
      throw new IllegalArgumentException("El nombre es obligatorio.");
    }

    if (apellido == null || apellido.isBlank()) {
      throw new IllegalArgumentException("El apellido es obligatorio.");
    }

    if (edad == null) {
      throw new IllegalArgumentException("La edad es obligatoria.");
    }

    if (genero == null) {
      throw new IllegalArgumentException("El género es obligatorio.");
    }

    if (direccion == null || direccion.isBlank()) {
      throw new IllegalArgumentException("La dirección es obligatoria.");
    }

    if (!contieneAlMenosUnCorreoElectronico()) {
      throw new IllegalArgumentException("El medio de contacto inicial de una persona humana debe ser un correo electrónico.");
    }

    if (!this.mediosContacto.contains(medioContactoPreferido)) { // ??? tobi no esta de acurdo, fedeA esta de acuerdo
      this.agregarMediosContacto(medioContactoPreferido);
    }

    this.nombre = nombre;
    this.apellido = apellido;
    this.edad = edad;
    this.genero = genero;
    this.direccion = direccion;
    this.medioContactoPreferido = medioContactoPreferido;
  }

  public PersonaHumana(String nombre, String apellido, Documento documento, MedioContacto ... mediosContacto) {
    super(documento, mediosContacto);

    if (nombre == null || nombre.isBlank()) {
      throw new IllegalArgumentException("El nombre es obligatorio.");
    }

    if (apellido == null || apellido.isBlank()) {
      throw new IllegalArgumentException("El apellido es obligatorio.");
    }

    this.nombre = nombre;
    this.apellido = apellido;
    this.edad = null;
    this.genero = null;
    this.direccion = null;
    this.medioContactoPreferido = obtenerMedioObligatorio();
  }

  private boolean esCorreoElectronico(MedioContacto medio) {
    return medio.getTipo() == TipoMedioContacto.CORREO;
  }

  private boolean contieneAlMenosUnCorreoElectronico() {
    return this.getListaMediosContacto().stream().anyMatch(this::esCorreoElectronico);
  }

  // Esto está hecho por si se llega a modificar el archivo de importación masiva.
  // Recibe todos los medios de contacto y filtra los que son correos electrónicos.
  // Luego, obtiene el primero de ese listado y lo marca como predeterminado.
  private MedioContacto obtenerMedioObligatorio() {
    return this.getListaMediosContacto().stream()
            .filter(this::esCorreoElectronico)
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Es obligatorio proveer un correo electrónico en la importación."));
  }
}