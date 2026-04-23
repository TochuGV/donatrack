package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import java.util.List;

public abstract class PersonaDonante {
  protected List<MedioContacto> listaMediosContacto;
  protected List<Donacion> donaciones;
}
