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
@Table(name = "DonacionSegmentada", indexes = {
    @Index(name = "idx_donacion_lote", columnList = "loteDeDonacionId")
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
    if (this.bienesAsociados == null || this.bienesAsociados.isEmpty() || this.bienesAsociados.getFirst().getBien() == null) {
      return null;
    }
    return this.bienesAsociados.getFirst().getBien().getFechaDeVencimiento();
  }

  public EstadoDeUso obtenerEstadoDeUso() {
    if (this.bienesAsociados == null || this.bienesAsociados.isEmpty() || this.bienesAsociados.getFirst().getBien() == null) {
      return null;
    }
    return this.bienesAsociados.getFirst().getBien().getEstadoDeUso();
  }

  public Integer obtenerCantidadTotal() {
    if (this.bienesAsociados == null || this.bienesAsociados.isEmpty()) {
      return 0;
    }
    return this.bienesAsociados.stream()
        .filter(Objects::nonNull)
        .mapToInt(ItemBien::getCantidad)
        .sum();
  }

  public Medida obtenerVolumen() {
    if (this.bienesAsociados == null || this.bienesAsociados.isEmpty()) {
      return new Medida(0.0, Unidad.CENTIMETRO_CUB);
    }
    Double volumenTotal = this.bienesAsociados.stream()
        .filter(Objects::nonNull)
        .map(ItemBien::obtenerVolumenTotal)
        .filter(Objects::nonNull)
        .mapToDouble(Medida::getValor)
        .sum();

    return new Medida(volumenTotal, Unidad.CENTIMETRO_CUB);
  }

  public Medida obtenerPeso() {
    if (this.bienesAsociados == null || this.bienesAsociados.isEmpty()) {
      return new Medida(0.0, this.obtenerUnidadDePeso());
    }
    Double pesoTotal = this.bienesAsociados.stream()
        .filter(Objects::nonNull)
        .map(ItemBien::obtenerPesoTotal)
        .filter(Objects::nonNull)
        .mapToDouble(Medida::getValor)
        .sum();

    return new Medida(pesoTotal, this.obtenerUnidadDePeso());
  }

  public LocalDateTime fechaRegistro() {
    return this.loteDonacion != null ? this.loteDonacion.getFechaRegistro() : null;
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
    return subCategoria != null ? subCategoria.getUnidadDePeso() : Unidad.KILOGRAMOS;
  }

  public Long obtenerIdDonante() {
    return loteDonacion != null ? loteDonacion.obtenerIdDonante() : null;
  }

  public ReferenciaDonante obtenerReferenciaDonante() {
    return this.loteDonacion != null ? this.loteDonacion.obtenerReferenciaDonante() : null;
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
    int cant = this.obtenerCantidadTotal() != null ? this.obtenerCantidadTotal() : 0;
    String textoCant = cant == 1 ? "1 unidad" : cant + " unidades";
    Medida peso = this.obtenerPeso();
    String textoPeso = (peso != null && peso.getValor() != null && peso.getValor() > 0)
        ? " (" + peso.getValor() + " " + this.obtenerUnidadDePeso() + ")"
        : "";
    String subcat = this.getSubCategoria() != null ? this.getSubCategoria().getNombre() : "Bienes";
    return textoCant + textoPeso + " de " + subcat;
  }
}
