package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.ReferenciaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;
import java.util.List;

@NoArgsConstructor(access  = AccessLevel.PROTECTED)
@Getter
@Setter
@Entity
@Table(name = "LoteDeDonacion", indexes = {
    @Index(name = "idx_lote_fecha", columnList = "fechaRegistro"),
    @Index(name = "idx_lote_donante_humano", columnList = "personaHumanaId"),
    @Index(name = "idx_lote_donante_juridico", columnList = "personaJuridicaId")
})
public class LoteDeDonacion {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "descripcion", columnDefinition = "TEXT", nullable = false)
  private String descripcion;

  @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  @JoinColumn(name="loteDeDonacionId", referencedColumnName = "id")
  private List<ItemBien> bienesAsociados;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "personaHumanaId")
  @OnDelete(action = OnDeleteAction.SET_NULL)
  private PersonaHumana donanteHumano;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "personaJuridicaId")
  @OnDelete(action = OnDeleteAction.SET_NULL)
  private PersonaJuridica donanteJuridico;

  @OneToMany(mappedBy = "loteDonacion", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
  private List<DonacionSegmentada> donacionesSegmentadas;

  @Column(name = "fechaRegistro", columnDefinition = "DATE", nullable = false)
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