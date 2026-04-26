package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CargaUnica {
  private String descripcion;
  private List<Donacion> donaciones;
  private Long idDonante;

  public CargaUnica(Long idDonante, String descripcion, List<Donacion> donaciones) {
    this.descripcion = descripcion;
    this.donaciones = donaciones;
    this.idDonante = idDonante;
  }
}


