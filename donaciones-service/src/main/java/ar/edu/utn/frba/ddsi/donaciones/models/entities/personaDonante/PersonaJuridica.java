package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import java.util.ArrayList;
import java.util.List;

public class PersonaJuridica extends PersonaDonante{
  private String razonSocial;
  private String cuit;
  private TipoPersonaJuridica tipo;
  private String rubro;
  private List<Representante> representantes = new ArrayList<>();
}
