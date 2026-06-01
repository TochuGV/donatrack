package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.UnidadDeMedida;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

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
  private Necesidad necesidadAsignada;

  private List<RegistroEstadoDonacion> historialEstadosDonacion;
  private LoteDeDonacion loteDonacion;

  //bienes ya filtrados por subcategoria
  public DonacionSegmentada(List<ItemBien> bienes, Subcategoria subCategoria, LoteDeDonacion loteDeDonacion) {
    this.bienesAsociados = bienes;
    this.subCategoria = subCategoria;
    this.loteDonacion = loteDeDonacion;
    this.historialEstadosDonacion = new ArrayList<>();
    this.historialEstadosDonacion.add(new RegistroEstadoDonacion(
        EstadoDonacion.EN_DEPOSITO,
        LocalDateTime.now(),
        null,
        "Donación registrada"
    ));
  }

  public EntidadBeneficiaria obtenerEntidadAsignada() {
    if (this.necesidadAsignada != null)
      return necesidadAsignada.getEntidadBeneficiaria();
    else
      return null;
  }

  public Integer obtenerCantidadTotal() {
    return this.bienesAsociados.stream()
        .mapToInt(ItemBien::getCantidad)
        .sum();
  }

  public LocalDateTime fechaRegistro() {
    return this.loteDonacion.getFechaRegistro();
  }

  public RegistroEstadoDonacion estadoActual() {
    return this.getHistorialEstadosDonacion().getLast();
  }

  public void cambiarEstado(EstadoDonacion nuevoEstado, String motivo) {
    if(!this.estadoActual().getEstadoDonacion().puedeTransicionarA(nuevoEstado))
      throw new BusinessException("Transición inválida: No es posible pasar desde " + estadoActual().getEstadoDonacion().name() + " a " + nuevoEstado.name());
    this.estadoActual().setFechaDeFinalizacion(LocalDateTime.now());
    historialEstadosDonacion.add(new RegistroEstadoDonacion(nuevoEstado, LocalDateTime.now(), null, motivo));
  }

  public UnidadDeMedida obtenerUnidadDeMedida() {
    return bienesAsociados.getFirst().getUnidadDeMedida();
  }

  public Long obtenerIdDonante() {
    return loteDonacion.obtenerIdDonante();
  }

  public void asignarA(Necesidad necesidad) {
    if (necesidad == null) {
      throw new IllegalArgumentException("La necesidad para la asignación no puede ser nula");
    }// esta validacion se podria obviar por las que hacemos en el service
    this.necesidadAsignada = necesidad;
    this.cambiarEstado(
        EstadoDonacion.ASIGNACION_REALIZADA,
        "Asignación confirmada por el administrador para la necesidad ID: " + necesidad.getId());
  }
}