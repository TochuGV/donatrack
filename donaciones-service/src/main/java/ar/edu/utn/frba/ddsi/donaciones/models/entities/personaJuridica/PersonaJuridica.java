package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
public class PersonaJuridica extends PersonaDonante {
  private String razonSocial;
  private TipoPersonaJuridica tipo;
  private String rubro;
  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE) // Omite el setter para la lista, ya que para eso esta el metodo correspondiente
  private List<Representante> representantes = new ArrayList<>();

  public PersonaJuridica(String razonSocial, TipoPersonaJuridica tipo, String rubro, Documento documento, MedioContacto ... mediosContacto) {
    super(documento, mediosContacto);

    if (razonSocial == null || razonSocial.isBlank()) {
      throw new IllegalArgumentException("La razón social es obligatoria.");
    }

    if (tipo == null) {
      throw new IllegalArgumentException("El tipo de persona juridica es obligatorio.");
    }

    if (rubro == null || rubro.isBlank()) {
      throw new IllegalArgumentException("El rubro es obligatorio.");
    }

    this.razonSocial = razonSocial;
    this.tipo = tipo;
    this.rubro = rubro;
  }

  public PersonaJuridica(String razonSocial, Documento documento, MedioContacto ... mediosContacto) {
    super(documento, mediosContacto);

    if (razonSocial == null || razonSocial.isBlank()) {
      throw new IllegalArgumentException("La razón social es obligatoria.");
    }

    this.razonSocial = razonSocial;
    this.tipo = null;
    this.rubro = null;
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

  public List<Representante> getRepresentantes() {
    return Collections.unmodifiableList(this.representantes);
  }
}
