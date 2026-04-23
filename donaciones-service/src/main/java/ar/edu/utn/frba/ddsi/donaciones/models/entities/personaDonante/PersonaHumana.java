package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;

public class PersonaHumana extends PersonaDonante {
  private String nombre;
  private String apellido;
  private Integer edad;
  private Integer dni;
  private Genero genero;
  private String direccion;
  private MedioContacto medioContactoPreferido;
}
