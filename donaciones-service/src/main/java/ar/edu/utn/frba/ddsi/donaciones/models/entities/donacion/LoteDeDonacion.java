package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
public class LoteDeDonacion {
  private String descripcion;
  private List<ItemBien> bienesAsociados;
  private PersonaHumana donanteHumano;
  private ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica donanteJuridico;
  private List<DonacionSegmentada> donacionesSegmentadas;
  private Date fechaRegistro;
  private Long idLote;

  public LoteDeDonacion(PersonaHumana donanteHumano, String descripcion, List<ItemBien> itemBienes) {
    this.descripcion = descripcion;
    this.bienesAsociados = itemBienes;
    this.donanteHumano = donanteHumano;
  }

  public LoteDeDonacion(ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica donanteJuridico, String descripcion, List<ItemBien> itemBienes) {
    this.descripcion = descripcion;
    this.bienesAsociados = itemBienes;
    this.donanteJuridico = donanteJuridico;
  }

  public Long obtenerIdDonante() {
    if (donanteHumano != null) return donanteHumano.getId();
    return donanteJuridico.getId();
  }
}



