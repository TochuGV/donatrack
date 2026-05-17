package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.SubCategoria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
public class DonacionSegmentada {
  @Setter
  private Long idDonacion;
  private List<ItemBien> bienesAsociados;
  //private String descripcion;
  private SubCategoria subCategoria;
  //@Setter
  //private EstadoDonacion estadoDonacion;
  private Necesidad necesidadAsignada;
  //private PersonaDonante donante;

  private List<RegistroEstadoDonacion> historialEstadosDonacion;
  private LoteDeDonacion loteDonacion;

  //bienes ya filtrados por subcategoria
  public DonacionSegmentada(List<ItemBien> bienes, SubCategoria subCategoria) {
    this.bienesAsociados = bienes;
    this.subCategoria = subCategoria;
    //this.donante = donante;
    this.historialEstadosDonacion = new ArrayList<>();
    this.historialEstadosDonacion.add(new RegistroEstadoDonacion(
            EstadoDonacion.EN_DEPOSITO,
            LocalDateTime.now(),
            null,
            "Donacion registrada"
    ));
  }
}