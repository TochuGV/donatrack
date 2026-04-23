package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import java.util.ArrayList;
import java.util.List;

public abstract class PersonaDonante {
  protected List<MedioContacto> listaMediosContacto = new ArrayList<>();
  protected List<Donacion> donaciones = new ArrayList<>();
}
