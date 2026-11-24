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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "DonacionSegmentada", indexes = {
    @Index(name = "idx_donacion_lote", columnList = "loteDeDonacionId"),
    @Index(name = "idx_donacion_necesidad", columnList = "necesidadId")
})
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
  @OrderBy("id ASC")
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
    return !this.bienesAsociados.isEmpty() && this.bienesAsociados.getFirst().getBien() != null
        ? this.bienesAsociados.getFirst().getBien().getFechaDeVencimiento()
        : null;
  }

  public EstadoDeUso obtenerEstadoDeUso() {
    return !this.bienesAsociados.isEmpty() && this.bienesAsociados.getFirst().getBien() != null
        ? this.bienesAsociados.getFirst().getBien().getEstadoDeUso()
        : null;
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
    BigDecimal pesoTotal = this.bienesAsociados.stream()
        .map(ItemBien::obtenerPesoTotal)
        .map(m -> BigDecimal.valueOf(m.getValor()))
        .reduce(BigDecimal.ZERO, BigDecimal::add)
        .setScale(2, RoundingMode.HALF_UP);

    return new Medida(pesoTotal.doubleValue(), this.obtenerUnidadDePeso());
  }

  public LocalDateTime fechaRegistro() {
    return this.loteDonacion.getFechaRegistro();
  }

  public RegistroEstadoDonacion estadoActual() {
    if (this.historialEstadosDonacion == null || this.historialEstadosDonacion.isEmpty()) {
      throw new IllegalStateException("La donación con ID " + this.id + " no posee historial de estados.");
    }
    return this.historialEstadosDonacion.getLast();
  }

  public void cambiarEstado(EstadoDonacion nuevoEstado, String motivo) {
    if (!this.estadoActual().getEstadoDonacion().puedeTransicionarA(nuevoEstado))
      throw new BusinessException("Transición inválida: No es posible pasar desde " + estadoActual().getEstadoDonacion().name() + " a " + nuevoEstado.name());
    if (nuevoEstado == EstadoDonacion.EN_DEPOSITO) {
      this.necesidadAsignada = null;
    }
    this.estadoActual().setFechaDeFinalizacion(LocalDateTime.now());
    historialEstadosDonacion.add(new RegistroEstadoDonacion(nuevoEstado, motivo));
  }

  public Unidad obtenerUnidadDePeso() {
    return this.subCategoria.getUnidadDePeso();
  }

  public Long obtenerIdDonante() {
    return this.loteDonacion.obtenerIdDonante();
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

  public String generarDescripcion() {
    int cant = this.obtenerCantidadTotal();
    String textoCant = cant == 1 ? "1 unidad" : cant + " unidades";
    Medida peso = this.obtenerPeso();
    String textoPeso = (peso != null && peso.getValor() != null && peso.getValor() > 0)
        ? " (" + BigDecimal.valueOf(peso.getValor()).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
            + " " + this.obtenerUnidadDePeso() + ")"
        : "";
    String subcat = this.getSubCategoria().getNombre();
    return textoCant + textoPeso + " de " + subcat;
  }
}
