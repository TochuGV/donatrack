package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.EstadoDeUso;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.ReferenciaDonante;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "DonacionSegmentada")
public class DonacionSegmentada {
  @Setter
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToMany(cascade = CascadeType.PERSIST)
  @JoinColumn(name = "donacionSegmentadaId", referencedColumnName = "id")
  private List<ItemBien> bienesAsociados;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "subcategoriaId", nullable = false)
  private Subcategoria subCategoria;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "necesidadId")
  private Necesidad necesidadAsignada;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name="donacionSegmentadaId", referencedColumnName = "id")
  private List<RegistroEstadoDonacion> historialEstadosDonacion;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name="loteDeDonacionId", referencedColumnName = "id")
  private LoteDeDonacion loteDonacion;

  @Embedded
  @Setter
  private Foto foto;

  //bienes ya filtrados por subcategoria
  public DonacionSegmentada(List<ItemBien> bienes, Subcategoria subCategoria, LoteDeDonacion loteDeDonacion) {
    this.bienesAsociados = bienes;
    this.subCategoria = subCategoria;
    this.loteDonacion = loteDeDonacion;
    this.historialEstadosDonacion = new ArrayList<>();
    this.historialEstadosDonacion.add(new RegistroEstadoDonacion(
        EstadoDonacion.EN_DEPOSITO,
        "Donación registrada"
    ));
  }

  public Foto obtenerFoto() {
    if (foto != null && foto.tieneUrl()) { return foto; }
    if (bienesAsociados == null) { return null; }
    return bienesAsociados.stream()
            .filter(Objects::nonNull)
            .map(ItemBien::getBien)
            .filter(Objects::nonNull)
            .map(Bien::getFoto)
            .filter(f -> f != null && f.tieneUrl())
            .findFirst()
            .orElse(null);
  }

  public EntidadBeneficiaria obtenerEntidadAsignada() {
    if (this.necesidadAsignada != null)
      return necesidadAsignada.getEntidadBeneficiaria();
    else
      return null;
  }


  public LocalDate obtenerFechaVencimiento() {
    return this.bienesAsociados.getFirst().getBien().getFechaDeVencimiento();
  }

  public EstadoDeUso obtenerEstadoDeUso() {
    return this.bienesAsociados.getFirst().getBien().getEstadoDeUso();
  }

  public Integer obtenerCantidadTotal() {
    return this.bienesAsociados.stream()
        .mapToInt(ItemBien::getCantidad)
        .sum();
  }

  public Medida obtenerVolumen() {
    Double volumenTotal = this.bienesAsociados.stream()
        .map(ItemBien::obtenerVolumenTotal)
        .mapToDouble(Medida::getValor)
        .sum();

    return new Medida(volumenTotal, Unidad.CENTIMETRO_CUB);
  }

  public Medida obtenerPeso() {
    Double pesoTotal = this.bienesAsociados.stream()
        .map(ItemBien::obtenerPesoTotal)
        .mapToDouble(Medida::getValor)
        .sum();

    return new Medida(pesoTotal, this.obtenerUnidadDePeso());
  }

  public LocalDateTime fechaRegistro() {
    return this.loteDonacion.getFechaRegistro();
  }

  public RegistroEstadoDonacion estadoActual() {
    return this.getHistorialEstadosDonacion().getLast();
  }

  public void cambiarEstado(EstadoDonacion nuevoEstado, String motivo) {
    if (!this.estadoActual().getEstadoDonacion().puedeTransicionarA(nuevoEstado))
      throw new BusinessException("Transición inválida: No es posible pasar desde " + estadoActual().getEstadoDonacion().name() + " a " + nuevoEstado.name());
    this.estadoActual().setFechaDeFinalizacion(LocalDateTime.now());
    historialEstadosDonacion.add(new RegistroEstadoDonacion(nuevoEstado, motivo));
  }

  public Unidad obtenerUnidadDePeso() {
    return subCategoria.getUnidadDePeso();
  }

  public Long obtenerIdDonante() {
    return loteDonacion.obtenerIdDonante();
  }

  public ReferenciaDonante obtenerReferenciaDonante() {
    return this.loteDonacion.obtenerReferenciaDonante();
  }

  public void asignarA(Necesidad necesidad) {
    if (!this.getSubCategoria().getId().equals(necesidad.getSubcategoria().getId())) {
      throw new BusinessException("La subcategoría de la necesidad debe coincidir con la subcategoría de la donación");
    }
    this.necesidadAsignada = necesidad;
    this.cambiarEstado(
        EstadoDonacion.ASIGNACION_REALIZADA,
        "Asignación confirmada por el administrador para la necesidad ID: " + necesidad.getId());
  }

  //FIXME: Se muestra mal la medida
  public String generarDescripcion() {
    return this.obtenerCantidadTotal() + " unidades de " + this.obtenerPeso().getValor() + " " + this.obtenerUnidadDePeso() + " de " + this.getSubCategoria().getNombre();
  }
}