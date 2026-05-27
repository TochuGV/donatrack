package ar.edu.utn.frba.ddsi.incentivos.models.entities.donante;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;

import java.util.ArrayList;
import java.util.List;

public class Donante {
  private Long id;
  private Categoria categoriaActual;
  private Progreso progresoActual;
  private final List<Insignia> insignias = new ArrayList<>();

  public Donante(Categoria categoriaInicial) {
    this.categoriaActual = categoriaInicial;
    this.progresoActual = new Progreso(categoriaInicial.obtenerPrimeraMision());
  }

  public void registrarDonacion(Donacion donacion) {
    if (progresoActual != null && progresoActual.getMisionAsociada() != null) {
      Integer nuevoProgreso = progresoActual.getMisionAsociada().getRegla().procesar(donacion, progresoActual.getCantidadActual());
      progresoActual.setCantidadActual(nuevoProgreso);
      if(progresoActual.completado()) this.avanzar();
    }
  }

  public void avanzar() {
    Insignia insigniaGanada = progresoActual.getMisionAsociada().getInsignia();
    if (insigniaGanada != null) this.insignias.add(insigniaGanada);
    Mision siguienteMision = categoriaActual.obtenerSiguienteMision(progresoActual.getMisionAsociada());
    if (siguienteMision != null) {
      this.progresoActual = new Progreso(siguienteMision);
    } else {
      this.ascenderDeCategoria();
    }
  }

  public void ascenderDeCategoria() {
    if (categoriaActual.tieneSiguiente()) {
      this.categoriaActual = categoriaActual.getSiguienteCategoria();
      this.progresoActual = new Progreso(categoriaActual.obtenerPrimeraMision());
    } else {
      this.progresoActual = null;
    }
  }
}
