package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.ReferenciaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class LoteDeDonacion {
  private Long idLote;
  private String descripcion;
  private List<ItemBien> bienesAsociados;
  private PersonaHumana donanteHumano;
  private PersonaJuridica donanteJuridico;
  private List<DonacionSegmentada> donacionesSegmentadas;
  private LocalDateTime fechaRegistro;

  public LoteDeDonacion(PersonaHumana donanteHumano, String descripcion, List<ItemBien> itemBienes) {
    this.descripcion = descripcion;
    this.bienesAsociados = itemBienes;
    this.donanteHumano = donanteHumano;
    this.fechaRegistro = LocalDateTime.now();
  }

  public LoteDeDonacion(PersonaJuridica donanteJuridico, String descripcion, List<ItemBien> itemBienes) {
    this.descripcion = descripcion;
    this.bienesAsociados = itemBienes;
    this.donanteJuridico = donanteJuridico;
    this.fechaRegistro = LocalDateTime.now();
  }

  public Long obtenerIdDonante() {
    if (donanteHumano != null) return donanteHumano.getId();
    return donanteJuridico.getId();
  }

  public ReferenciaDonante obtenerReferenciaDonante() {
    if (donanteHumano != null) return new ReferenciaDonante(TipoDonante.HUMANA, donanteHumano.getId());
    return new ReferenciaDonante(TipoDonante.JURIDICA, donanteJuridico.getId());
  }
}



