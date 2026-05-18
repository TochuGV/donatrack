package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
public class PersonaHumana {

  private String nombre;
  private String apellido;
  private LocalDate fechaNacimiento;
  private Documento documento;
  private Genero genero;
  private Direccion direccion;
  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  private final List<MedioContacto> mediosContacto = new ArrayList<>();

  // TODO: Debería revisar en los constructores si recibir un vector de medios de contacto. Debería realizar toda la validación dentro del propio constructor también.

  public PersonaHumana(String nombre, String apellido, LocalDate fechaNacimiento, Documento documento, Genero genero, Direccion direccion, MedioContacto medioInicial) {
    if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
    if (apellido == null || apellido.isBlank()) throw new IllegalArgumentException("El apellido es obligatorio.");
    if (documento == null) throw new IllegalArgumentException("El documento es obligatorio.");
    if (genero == null) throw new IllegalArgumentException("El género es obligatorio.");
    if (direccion == null) throw new IllegalArgumentException("La dirección es obligatoria.");

    if (medioInicial == null || !esCorreoElectronico(medioInicial)) {
      throw new IllegalArgumentException("El medio de contacto inicial debe ser un correo electrónico.");
    }

    this.nombre = nombre;
    this.apellido = apellido;
    this.fechaNacimiento = fechaNacimiento;
    this.documento = documento;
    this.genero = genero;
    this.direccion = direccion;

    medioInicial.setEsPreferido(true);
    this.mediosContacto.add(medioInicial);
  }

  public PersonaHumana(String nombre, String apellido, Documento documento, MedioContacto medioInicial) {
    if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
    if (apellido == null || apellido.isBlank()) throw new IllegalArgumentException("El apellido es obligatorio.");
    if (documento == null) throw new IllegalArgumentException("El documento es obligatorio.");

    this.nombre = nombre;
    this.apellido = apellido;
    this.documento = documento;

    if (medioInicial == null || !esCorreoElectronico(medioInicial)) {
      throw new IllegalArgumentException("El medio de contacto inicial debe ser un correo electrónico.");
    }

    medioInicial.setEsPreferido(true);
    this.mediosContacto.add(medioInicial);
  }

  public Integer obtenerEdad() {
    if (this.fechaNacimiento == null) return 0;
    return Period.between(this.fechaNacimiento, LocalDate.now()).getYears();
  }

  private boolean esCorreoElectronico(MedioContacto medio) {
    return medio.getTipo() == TipoMedioContacto.CORREO;
  }

  private boolean contieneAlMenosUnCorreoElectronico() {
    return this.mediosContacto.stream().anyMatch(this::esCorreoElectronico);
  }

  // Esto está hecho por si se llega a modificar el archivo de importación masiva.
  // Recibe todos los medios de contacto y filtra los que son correos electrónicos.
  // Luego, obtiene el primero de ese listado y lo marca como predeterminado.
  private MedioContacto obtenerMedioObligatorio() {
    return this.mediosContacto.stream()
            .filter(this::esCorreoElectronico)
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Es obligatorio proveer un correo electrónico en la importación."));
  }

  public List<MedioContacto> obtenerMediosContacto() {
    return Collections.unmodifiableList(this.mediosContacto);
  }

  public void agregarMedioContacto(MedioContacto medio) {
    if (medio == null) throw new IllegalArgumentException("El medio de contacto no puede ser nulo.");

    if (this.mediosContacto.isEmpty() && medio.getTipo() != TipoMedioContacto.CORREO) {
      throw new IllegalArgumentException("El primer medio de contacto debe ser un correo electrónico.");
    }

    if (medio.isEsPreferido()) {
      this.mediosContacto.forEach(m -> m.setEsPreferido(false));
    } else if (this.mediosContacto.isEmpty()) {
      medio.setEsPreferido(true);
    }

    this.mediosContacto.add(medio);
  }

  public void eliminarMedioContacto(MedioContacto medio) {
    if (!this.mediosContacto.contains(medio)) {
      throw new IllegalArgumentException("El medio de contacto '" + medio.getValor() + "' no pertence a esta persona.");
    }

    if (this.mediosContacto.size() == 1) {
      throw new IllegalStateException("La persona no puede quedarse sin medios de contacto.");
    }

    boolean eraElPreferido = medio.isEsPreferido();
    this.mediosContacto.remove(medio);

    if (eraElPreferido) this.mediosContacto.getFirst().setEsPreferido(true);
  }
}