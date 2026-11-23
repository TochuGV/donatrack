package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "PersonaJuridica", indexes = {
    @Index(name = "idx_persona_juridica_doc", columnList = "tipoDocumento, valorDocumento"),
    @Index(name = "idx_persona_juridica_razon_social", columnList = "razonSocial")
})
public class PersonaJuridica {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "razonSocial", columnDefinition = "VARCHAR(50)", nullable = false)
  private String razonSocial;

  @Embedded
  private Documento documento;

  @Enumerated(EnumType.STRING)
  @Column(name = "tipoPersonaJuridica", columnDefinition = "VARCHAR(14)")
  private TipoPersonaJuridica tipo;

  @Embedded
  private Rubro rubro;

  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name="personaJuridicaId")
  private List<MedioContacto> mediosContacto = new ArrayList<>();

  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name="personaJuridicaId")
  private List<Representante> representantes = new ArrayList<>();

  @Embedded
  private Direccion direccion;

  @Setter(AccessLevel.NONE)
  @Column(name = "usuarioId", unique = true)
  private Long usuarioId;

  @Column(name = "importacionId")
  private Long importacionId;

  public PersonaJuridica(String razonSocial, Documento documento, TipoPersonaJuridica tipo, Rubro rubro, List<MedioContacto> mediosContacto, List<Representante> representantes, Direccion direccion) {
    if (razonSocial == null || razonSocial.isBlank()) throw new IllegalArgumentException("La razón social es obligatoria.");
    if (documento == null) throw new IllegalArgumentException("El documento es obligatorio.");
    if (tipo == null) throw new IllegalArgumentException("El tipo de persona juridica es obligatorio.");
    if (rubro == null) throw new IllegalArgumentException("El rubro es obligatorio.");
    if (mediosContacto == null || mediosContacto.isEmpty()) throw new IllegalArgumentException("Es obligatorio proveer al menos un medio de contacto.");
    if (representantes == null || representantes.isEmpty()) throw new IllegalArgumentException("Debe designar al menos un representante");

    this.razonSocial = razonSocial;
    this.documento = documento;
    this.tipo = tipo;
    this.rubro = rubro;
    this.direccion = direccion;
    mediosContacto.forEach(this::agregarMedioContacto);
    representantes.forEach(this::agregarRepresentante);

    // En este constructor, se valida que al menos se ingrese un representante en el momento de la creación de una persona jurídica.
    // No tiene porque ser así necesariamente.
  }

  public PersonaJuridica(String razonSocial, Documento documento, List<MedioContacto> mediosContacto) {
    if (razonSocial == null || razonSocial.isBlank()) throw new IllegalArgumentException("La razón social es obligatoria.");
    if (documento == null) throw new IllegalArgumentException("El documento es obligatorio.");
    if (mediosContacto == null || mediosContacto.isEmpty()) throw new IllegalArgumentException("Es obligatorio proveer al menos un medio de contacto.");

    this.razonSocial = razonSocial;
    this.documento = documento;
    mediosContacto.forEach(this::agregarMedioContacto);
  }

  public List<MedioContacto> obtenerMediosContacto() {
    return Collections.unmodifiableList(this.mediosContacto);
  }

  public void agregarMedioContacto(MedioContacto medio) {
    if (medio == null) throw new IllegalArgumentException("El medio de contacto no puede ser nulo.");
    this.mediosContacto.add(medio);
  }

  public void eliminarMedioContacto(MedioContacto medio) {
    if (!this.mediosContacto.contains(medio)) {
      throw new IllegalArgumentException("El medio de contacto '" + medio.getValor() + "' no pertence a esta persona.");
    }

    if (this.mediosContacto.size() == 1) {
      throw new IllegalStateException("La persona no puede quedarse sin medios de contacto.");
    }

    this.mediosContacto.remove(medio);
  }

  public void reemplazarMediosContacto(List<MedioContacto> medios) {
    if (medios == null || medios.isEmpty()) {
      throw new IllegalArgumentException("Es obligatorio proveer al menos un medio de contacto.");
    }

    this.mediosContacto.clear();
    this.mediosContacto.addAll(medios);
  }

  public void actualizarMediosContactoDesdeImportacion(List<MedioContacto> mediosImportados) {
    if (mediosImportados == null || mediosImportados.isEmpty()) {
      throw new IllegalArgumentException("Es obligatorio proveer al menos un medio de contacto.");
    }

    for (MedioContacto nuevo : mediosImportados) {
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
          .findFirst()
          .orElse(null);

      if (existenteMismoTipo != null) {
        existenteMismoTipo.actualizarValor(nuevo.getValor());
      } else {
        this.agregarMedioContacto(nuevo);
      }
    }
  }

  public List<Representante> obtenerRepresentantes() {
    return Collections.unmodifiableList(this.representantes);
  }

  public void agregarRepresentante(Representante representante) {
    if (representante == null) throw new IllegalArgumentException("El representante no puede ser nulo.");
    this.representantes.add(representante);
  }

  public void eliminarRepresentante(Representante representante) {
    if (!this.representantes.contains(representante)) {
      throw new IllegalArgumentException("El representante no pertenece a esta organización.");
    }

    this.representantes.remove(representante);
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
