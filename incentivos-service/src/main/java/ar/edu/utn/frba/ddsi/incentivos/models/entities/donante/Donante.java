package ar.edu.utn.frba.ddsi.incentivos.models.entities.donante;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.CategoriaCompletada;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Imagen;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.InsigniaObtenida;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.MisionCompletada;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class Donante {
  @Setter
  private Long id;                        // ID DENTRO DEL REPO DE DONANTES EN INCENTIVOS
  @Setter
  private ReferenciaExterna referencia;   // ID DENTRO DEL REPO DE DONANTES EN DONACIONES, JUNTO CON EL TIPO DE PERSONA
  private String nombre;
  private MedioContacto medioContacto;
  private Categoria categoriaActual;
  private Progreso progresoActual;
  @Getter(AccessLevel.NONE)
  private final List<MisionCompletada> misionesCompletadas = new ArrayList<>();
  @Getter(AccessLevel.NONE)
  private final List<CategoriaCompletada> categoriasCompletadas = new ArrayList<>();

  public Donante(ReferenciaExterna referenciaExterna, String nombre, MedioContacto medioContacto, Categoria categoriaInicial) {
    this.referencia = referenciaExterna;
    this.nombre = nombre;
    this.medioContacto = medioContacto;
    this.categoriaActual = categoriaInicial;
    this.progresoActual = new Progreso(categoriaInicial.obtenerPrimeraMision());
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
        new InsigniaObtenida(mision.getInsignia(), new Imagen("", "")), // Se instancia la insignia obtenia con la imagen en "" por si falla n8n que no quede null
        this.misionesCompletadas.toArray().length + 1);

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
      this.categoriasCompletadas.add(new CategoriaCompletada(this.categoriaActual, LocalDate.now()));
      this.categoriaActual = categoriaActual.getSiguienteCategoria();
      this.progresoActual = new Progreso(categoriaActual.obtenerPrimeraMision());
    } else {
      this.progresoActual = null;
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
