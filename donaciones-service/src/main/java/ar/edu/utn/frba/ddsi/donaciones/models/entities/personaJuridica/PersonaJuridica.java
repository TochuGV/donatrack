package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
public class PersonaJuridica {
  private String razonSocial;
  private Documento documento;
  private TipoPersonaJuridica tipo;
  private Rubro rubro;
  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  private final List<MedioContacto> mediosContacto = new ArrayList<>();
  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  private final List<Representante> representantes = new ArrayList<>();

  public PersonaJuridica(String razonSocial, Documento documento, TipoPersonaJuridica tipo, Rubro rubro, MedioContacto ... mediosContacto) {
    if (razonSocial == null || razonSocial.isBlank()) throw new IllegalArgumentException("La razón social es obligatoria.");
    if (documento == null) throw new IllegalArgumentException("El documento es obligatorio.");
    if (tipo == null) throw new IllegalArgumentException("El tipo de persona juridica es obligatorio.");
    if (rubro == null) throw new IllegalArgumentException("El rubro es obligatorio.");
    if (mediosContacto == null || mediosContacto.length == 0) throw new IllegalArgumentException("Es obligatorio proveer al menos un medio de contacto.");

    this.razonSocial = razonSocial;
    this.documento = documento;
    this.tipo = tipo;
    this.rubro = rubro;
    Arrays.stream(mediosContacto).forEach(this::agregarMedioContacto);
  }

  public PersonaJuridica(String razonSocial, Documento documento, MedioContacto ... mediosContacto) {
    if (razonSocial == null || razonSocial.isBlank()) throw new IllegalArgumentException("La razón social es obligatoria.");
    if (documento == null) throw new IllegalArgumentException("El documento es obligatorio.");
    if (mediosContacto == null || mediosContacto.length == 0) throw new IllegalArgumentException("Es obligatorio proveer al menos un medio de contacto.");

    this.razonSocial = razonSocial;
    this.documento = documento;
    Arrays.stream(mediosContacto).forEach(this::agregarMedioContacto);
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

  public List<Representante> obtenerRepresentantes() {
    return Collections.unmodifiableList(this.representantes);
  }

  public void agregarRepresentantes(Representante ... representantes) {
    Collections.addAll(this.representantes, representantes);
  }

  public void eliminarRepresentante(Representante representante) {
    if (!this.representantes.contains(representante)) {
      throw new IllegalArgumentException("El representante no pertenece a esta organización.");
    }

    this.representantes.remove(representante);
  }
}
