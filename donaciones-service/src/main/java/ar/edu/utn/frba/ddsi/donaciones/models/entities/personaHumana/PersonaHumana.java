package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.*;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "PersonaHumana", indexes = {
    @Index(name = "idx_persona_humana_doc", columnList = "tipoDocumento, valorDocumento"),
    @Index(name = "idx_persona_humana_nom_ape", columnList = "apellido, nombre")
})
public class PersonaHumana {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombre", columnDefinition = "VARCHAR(50)", nullable = false)
  private String nombre;

  @Column(name = "apellido", columnDefinition = "VARCHAR(50)", nullable = false)
  private String apellido;

  @Column(name = "fechaNacimiento", columnDefinition = "DATE")
  private LocalDate fechaNacimiento;

  @Embedded
  private Documento documento;

  @Enumerated(EnumType.STRING)
  @Column(name = "genero", columnDefinition = "VARCHAR(9)")
  private Genero genero;

  @Embedded
  private Direccion direccion;

  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "personaHumanaId")
  private List<MedioContacto> mediosContacto = new ArrayList<>();

  @Setter(AccessLevel.NONE)
  @Column(name = "usuarioId", unique = true)
  private Long usuarioId;

  @Column(name = "importacionId")
  private Long importacionId;

  public PersonaHumana(String nombre, String apellido, LocalDate fechaNacimiento, Documento documento, Genero genero, Direccion direccion, List<MedioContacto> mediosContacto) {
    if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
    if (apellido == null || apellido.isBlank()) throw new IllegalArgumentException("El apellido es obligatorio.");
    if (documento == null) throw new IllegalArgumentException("El documento es obligatorio.");
    if (genero == null) throw new IllegalArgumentException("El género es obligatorio.");
    if (direccion == null) throw new IllegalArgumentException("La dirección es obligatoria.");

    if (mediosContacto == null || mediosContacto.isEmpty()) {
      throw new IllegalArgumentException("Es obligatorio proveer al menos un medio de contacto.");
    }

    if (mediosContacto.stream().noneMatch(this::esCorreoElectronico)) {
      throw new IllegalArgumentException("Debe proveer al menos un correo electrónico como medio de contacto");
    }

    this.nombre = nombre;
    this.apellido = apellido;
    this.setFechaNacimiento(fechaNacimiento);
    this.documento = documento;
    this.genero = genero;
    this.direccion = direccion;
    this.inicializarMediosContacto(mediosContacto);
  }

  public void setFechaNacimiento(LocalDate fechaNacimiento) {
    if (fechaNacimiento != null) {
      if (fechaNacimiento.isAfter(LocalDate.now())) {
        throw new IllegalArgumentException("La fecha de nacimiento no puede ser posterior a la fecha actual.");
      }
      if (fechaNacimiento.isBefore(LocalDate.of(1900, 1, 1))) {
        throw new IllegalArgumentException("La fecha de nacimiento no puede ser anterior al año 1900.");
      }
    }
    this.fechaNacimiento = fechaNacimiento;
  }

  public PersonaHumana(String nombre, String apellido, Documento documento, List<MedioContacto> mediosContacto) {
    if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
    if (apellido == null || apellido.isBlank()) throw new IllegalArgumentException("El apellido es obligatorio.");
    if (documento == null) throw new IllegalArgumentException("El documento es obligatorio.");
    if (mediosContacto == null || mediosContacto.isEmpty()) {
      throw new IllegalArgumentException("Es obligatorio proveer al menos un medio de contacto.");
    }

    if (mediosContacto.stream().noneMatch(this::esCorreoElectronico)) {
      throw new IllegalArgumentException("Debe proveer al menos un correo electrónico como medio de contacto");
    }

    this.nombre = nombre;
    this.apellido = apellido;
    this.documento = documento;
    this.inicializarMediosContacto(mediosContacto);
  }

  public Integer obtenerEdad() {
    if (this.fechaNacimiento == null) return 0;
    return Period.between(this.fechaNacimiento, LocalDate.now()).getYears();
  }

  public void inicializarMediosContacto(List<MedioContacto> medios) {
    medios.stream()
            .filter(this::esCorreoElectronico)
            .forEach(this::agregarMedioContacto);

    medios.stream()
            .filter(contacto -> !esCorreoElectronico(contacto))
            .forEach(this::agregarMedioContacto);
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

  public void reemplazarMediosContacto(List<MedioContacto> medios) {
    if (medios == null || medios.isEmpty()) {
      throw new IllegalArgumentException("Es obligatorio proveer al menos un medio de contacto.");
    }

    if (medios.stream().noneMatch(this::esCorreoElectronico)) {
      throw new IllegalArgumentException("Debe proveer al menos un correo electrónico como medio de contacto");
    }

    this.mediosContacto.clear();
    this.inicializarMediosContacto(medios);
  }

  public void actualizarMediosContactoDesdeImportacion(List<MedioContacto> mediosImportados) {
    if (mediosImportados == null || mediosImportados.isEmpty()) {
      throw new IllegalArgumentException("Es obligatorio proveer al menos un medio de contacto.");
    }

    List<MedioContacto> ordenados = new ArrayList<>();
    mediosImportados.stream().filter(this::esCorreoElectronico).forEach(ordenados::add);
    mediosImportados.stream().filter(m -> !this.esCorreoElectronico(m)).forEach(ordenados::add);

    for (MedioContacto nuevo : ordenados) {
      if (nuevo == null) {
        continue;
      }

      boolean yaExisteExacto = this.mediosContacto.stream()
          .anyMatch(actual -> actual.getTipo() == nuevo.getTipo()
              && actual.getValor() != null
              && actual.getValor().equalsIgnoreCase(nuevo.getValor()));
      if (yaExisteExacto) {
        continue;
      }

      MedioContacto existenteMismoTipo = this.mediosContacto.stream()
          .filter(actual -> actual.getTipo() == nuevo.getTipo())
          .sorted((a, b) -> Boolean.compare(b.isEsPreferido(), a.isEsPreferido()))
          .findFirst()
          .orElse(null);

      if (existenteMismoTipo != null) {
        existenteMismoTipo.actualizarValor(nuevo.getValor());
      } else {
        if (this.obtenerMedioContactoPreferido() != null) {
          nuevo.setEsPreferido(false);
        }
        this.agregarMedioContacto(nuevo);
      }
    }
  }

  private boolean esCorreoElectronico(MedioContacto medio) {
    return medio.getTipo() == TipoMedioContacto.CORREO;
  }

  // FIXME: Puede ser que este método no sea necesario.
  private boolean contieneAlMenosUnCorreoElectronico() {
    return this.mediosContacto.stream().anyMatch(this::esCorreoElectronico);
  }

  // FIXME: Puede ser que este método no sea necesario.
  // Esto está hecho por si se llega a modificar el archivo de importación masiva.
  // Recibe todos los medios de contacto y filtra los que son correos electrónicos.
  // Luego, obtiene el primero de ese listado y lo marca como predeterminado.
  private MedioContacto obtenerMedioObligatorio() {
    return this.mediosContacto.stream()
            .filter(this::esCorreoElectronico)
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Es obligatorio proveer un correo electrónico en la importación."));
  }

  public MedioContacto obtenerMedioContactoPreferido() {
    return this.mediosContacto.stream()
        .filter(MedioContacto::isEsPreferido)
        .findFirst()
        .orElse(null);
  }

  public void vincularUsuario(Long usuarioId) {
    if (usuarioId == null) {
      throw new IllegalArgumentException("El usuario es obligatorio.");
    }
    if (this.usuarioId != null && !this.usuarioId.equals(usuarioId)) {
      throw new IllegalStateException("Ya está vinculado a otro usuario.");
    }
    this.usuarioId = usuarioId;
  }
}