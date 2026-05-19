package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.utils.ClaveAgrupacion;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

@Getter
@Setter
public class LoteDeDonacion {
  private String descripcion;
  private List<ItemBien> bienesAsociados;
  private PersonaHumana donanteHumano;
  private PersonaJuridica donanteJuridico;
  private List<DonacionSegmentada> donacionesSegmentadas;
  private Date fechaRegistro;
  private Long idLote;

  public LoteDeDonacion(PersonaHumana donanteHumano, String descripcion, List<ItemBien> itemBienes) {
    this.descripcion = descripcion;
    this.bienesAsociados = itemBienes;
    this.donanteHumano = donanteHumano;
  }

  public LoteDeDonacion(PersonaJuridica donanteJuridico, String descripcion, List<ItemBien> itemBienes) {
    this.descripcion = descripcion;
    this.bienesAsociados = itemBienes;
    this.donanteJuridico = donanteJuridico;
  }

  public Long obtenerIdDonante() {
    if (donanteHumano != null) return donanteHumano.getId();
    return donanteJuridico.getId();
  }
}



