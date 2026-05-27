package ar.edu.utn.frba.ddsi.incentivos.models.entities.donante;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;

import java.util.ArrayList;
import java.util.List;

public class Donante {
  private Categoria categoriaActual;
  private Progreso misionActual;
  private final List<Insignia> insignias = new ArrayList<>();

  public Donante(Categoria categoriaInicial) {
    this.categoriaActual = categoriaInicial;
    this.misionActual = new Progreso(categoriaInicial.obtenerPrimeraMision());
  }

  public void registrarDonacion(Donacion donacion) {
    if (misionActual != null && misionActual.getMisionAsociada() != null) {
      Integer nuevoProgreso = misionActual.getMisionAsociada().getRegla().procesar(donacion, misionActual.getCantidadActual());
      misionActual.setCantidadActual(nuevoProgreso);
      if(misionActual.completado()) this.avanzar();
    }
  }

  public void avanzar() {
    Insignia insigniaGanada = misionActual.getMisionAsociada().getInsignia();
    if (insigniaGanada != null) this.insignias.add(insigniaGanada);
    Mision siguienteMision = categoriaActual.obtenerSiguienteMision(misionActual.getMisionAsociada()); // TODO: Acá queda medio raro el parámetro.
    if (siguienteMision != null) {
      this.misionActual = new Progreso(siguienteMision);
    } else {
      this.ascenderDeCategoria();
    }
  }

  public void ascenderDeCategoria() {
    if (categoriaActual.tieneSiguiente()) {
      this.categoriaActual = categoriaActual.getSiguienteCategoria();
      this.misionActual = new Progreso(categoriaActual.obtenerPrimeraMision());
    } else {
      this.misionActual = null;
    }
  }
}
