package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.UnidadDeMedida;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import java.util.Date;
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
  private Subcategoria subCategoria;
  //@Setter
  //private EstadoDonacion estadoDonacion;
  private Necesidad necesidadAsignada;
  //private PersonaDonante donante;

  private List<RegistroEstadoDonacion> historialEstadosDonacion;
  private LoteDeDonacion loteDonacion;

  //bienes ya filtrados por subcategoria
  public DonacionSegmentada(List<ItemBien> bienes, Subcategoria subCategoria) {
    this.bienesAsociados = bienes;
    this.subCategoria = subCategoria;
    //this.donante = donante;
    this.historialEstadosDonacion = new ArrayList<>();
    this.historialEstadosDonacion.add(new RegistroEstadoDonacion(
            EstadoDonacion.EN_DEPOSITO,
            LocalDateTime.now(),
            null,
            "Donación registrada"
    ));
  }

  public EntidadBeneficiaria obtenerEntidadAsignada(){
    if(this.necesidadAsignada != null)
      return necesidadAsignada.getEntidadBeneficiaria();
    else
      return null;
  }

  public Integer obtenerCantidadTotal() {
    return this.bienesAsociados.stream()
        .mapToInt(ItemBien::getCantidad)
        .sum();
  }

  public Date fechaRegistro(){
    return this.loteDonacion.getFechaRegistro();
  }

  public RegistroEstadoDonacion estadoActual(){
    return this.getHistorialEstadosDonacion().getLast();
  }

  public void cambiarEstado(EstadoDonacion nuevoEstado, String motivo) {
    RegistroEstadoDonacion estadoActual = historialEstadosDonacion.getLast();
    estadoActual.setFechaDeFinalizacion(LocalDateTime.now());

    historialEstadosDonacion.add(new RegistroEstadoDonacion(nuevoEstado, LocalDateTime.now(), null, motivo));
  }

  public UnidadDeMedida obtenerUnidadDeMedida(){
    return bienesAsociados.getFirst().getUnidadDeMedida();
  }

  public Long obtenerIdDonante() {
    return loteDonacion.obtenerIdDonante();
  }
}