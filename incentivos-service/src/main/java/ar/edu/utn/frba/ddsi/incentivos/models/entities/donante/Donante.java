package ar.edu.utn.frba.ddsi.incentivos.models.entities.donante;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.CategoriaCompletada;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.InsigniaObtenida;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.MisionCompletada;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "Donante")
@IdClass(DonanteId.class)
public class Donante {
  @Id
  private Long id;

  @Id
  @Setter
  @Enumerated(EnumType.STRING)
  @Column(name = "tipoDonante", columnDefinition = "VARCHAR(8)", nullable = false)
  private TipoDonante tipoDonante;

  @Column(name = "nombre", columnDefinition = "VARCHAR(50)", nullable = false)
  private String nombre;

  @Embedded
  private MedioContacto medioContacto;

  @ManyToOne
  @JoinColumn(name = "categoriaActualId")
  private Categoria categoriaActual;

  @Embedded
  private Progreso progresoActual;

  @Getter(AccessLevel.NONE)
  @OneToMany(mappedBy = "donante", cascade = CascadeType.ALL)
  private final List<MisionCompletada> misionesCompletadas = new ArrayList<>();

  @Getter(AccessLevel.NONE)
  @OneToMany(mappedBy = "donante", cascade = CascadeType.ALL)
  private final List<CategoriaCompletada> categoriasCompletadas = new ArrayList<>();

  public Donante(Long id, TipoDonante tipoDonante, String nombre, MedioContacto medioContacto, Categoria categoriaInicial) {
    this.id = id;
    this.tipoDonante = tipoDonante;
    this.nombre = nombre;
    this.medioContacto = medioContacto;
    this.categoriaActual = categoriaInicial;
    this.progresoActual = new Progreso(categoriaInicial.obtenerPrimeraMision());
  }

  public void actualizarDatosContacto(String nombre, MedioContacto medioContacto) {
    if (nombre != null && !nombre.isBlank()) {
      this.nombre = nombre;
    }
    if (medioContacto != null) {
      this.medioContacto = medioContacto;
    }
  }

  public void registrarDonacion(Donacion donacion) {
    if (progresoActual != null && progresoActual.getMisionAsociada() != null) {
      Integer nuevoProgreso = progresoActual.getMisionAsociada().getRegla().procesar(donacion, progresoActual.getCantidadActual());
      progresoActual.setCantidadActual(nuevoProgreso);
    }
  }

  public MisionCompletada avanzar() {
    Mision mision = progresoActual.getMisionAsociada();

    MisionCompletada misionCompletada = new MisionCompletada(mision,
        LocalDate.now(),
        new InsigniaObtenida(mision.getInsignia()),
        this.misionesCompletadas.toArray().length + 1,
            this);

    this.misionesCompletadas.add(misionCompletada);

    Mision siguienteMision = categoriaActual.obtenerSiguienteMision(progresoActual.getMisionAsociada());
    if (siguienteMision != null) {
      this.progresoActual = new Progreso(siguienteMision);
    } else {
      this.ascenderDeCategoria();
    }
    return misionCompletada;
  }

  public void ascenderDeCategoria() {
    if (categoriaActual.tieneSiguiente()) {
      this.categoriasCompletadas.add(new CategoriaCompletada(this.categoriaActual, LocalDate.now(), this));
      this.categoriaActual = categoriaActual.getSiguienteCategoria();
      this.progresoActual = new Progreso(categoriaActual.obtenerPrimeraMision());
    } else {
      this.progresoActual = new Progreso(null);
    }
  }

  public List<MisionCompletada> obtenerMisionesCompletadas() {
    return Collections.unmodifiableList(this.misionesCompletadas);
  }

  public List<CategoriaCompletada> obtenerCategoriasCompletadas() {
    return Collections.unmodifiableList(this.categoriasCompletadas);
  }

  public List<InsigniaObtenida> obtenerInsignias() {
    return this.misionesCompletadas.stream().map(MisionCompletada::getInsigniaObtenida).toList();
  }
}
