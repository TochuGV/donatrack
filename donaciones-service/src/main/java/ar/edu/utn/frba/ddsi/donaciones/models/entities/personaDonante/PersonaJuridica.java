package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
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
  @Setter(AccessLevel.NONE) // Omite el setter para la lista, ya que para eso esta el metodo correspondiente
  private List<Representante> representantes = new ArrayList<>();

  public PersonaJuridica(String razonSocial, TipoPersonaJuridica tipoJuridica, String rubro, Documento documento) {
    this.razonSocial = razonSocial;
    this.documento = documento;
    this.tipo = tipoJuridica;
    this.rubro = rubro;
  }

  public void agregarRepresentantes(Representante... representantes) {
    Collections.addAll(this.representantes, representantes);
  }
}
