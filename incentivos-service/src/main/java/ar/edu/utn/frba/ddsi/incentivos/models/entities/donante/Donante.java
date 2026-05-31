package ar.edu.utn.frba.ddsi.incentivos.models.entities.donante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import lombok.AccessLevel;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class Donante {
  private Long id;
  private final PersonaHumana personaHumana;
  private final PersonaJuridica personaJuridica;
  private Categoria categoriaActual;
  private Progreso progresoActual;
  @Getter(AccessLevel.NONE)
  private final List<Mision> misionesCompletadas = new ArrayList<>();

  public Donante(PersonaHumana personaHumana, Categoria categoriaInicial) {
    this.categoriaActual = categoriaInicial;
    this.progresoActual = new Progreso(categoriaInicial.obtenerPrimeraMision());
    this.personaHumana = personaHumana;
    this.personaJuridica = null;
  }

  public Donante(PersonaJuridica personaJuridica, Categoria categoriaInicial) {
    this.categoriaActual = categoriaInicial;
    this.progresoActual = new Progreso(categoriaInicial.obtenerPrimeraMision());
    this.personaHumana = null;
    this.personaJuridica = personaJuridica;
  }

  public void registrarDonacion(Donacion donacion) {
    if (progresoActual != null && progresoActual.getMisionAsociada() != null) {
      Integer nuevoProgreso = progresoActual.getMisionAsociada().getRegla().procesar(donacion, progresoActual.getCantidadActual());
      progresoActual.setCantidadActual(nuevoProgreso);
      if (progresoActual.completado()) this.avanzar();
    }
  }

  public void avanzar() {
    Mision misionCompletada = progresoActual.getMisionAsociada();
    if (misionCompletada != null) this.misionesCompletadas.add(misionCompletada);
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

  public List<Mision> obtenerMisionesCompletadas() {
    return Collections.unmodifiableList(this.misionesCompletadas);
  }

  public List<Insignia> obtenerInsignias() {
    return this.misionesCompletadas.stream().map(Mision::getInsignia).toList();
  }

  public String obtenerNombreCompleto() {
    if (this.personaHumana != null) {
      return this.personaHumana.getNombre() + " " + this.personaHumana.getApellido();
    } else if (this.personaJuridica != null) {
      return this.personaJuridica.getRazonSocial();
    }
    return "Donante Anónimo";
  }

  public String obtenerValorContacto() {
    if (this.personaHumana != null) {
      return this.personaHumana.obtenerMedioFavorito().getValor();
    } else if (this.personaJuridica != null) {
      return this.personaJuridica.obtenerMedioFavorito().getValor();
    }
    throw new IllegalStateException("El donante no posee una identidad asociada");
  }

  public String obtenerTipoContacto() {
    if (this.personaHumana != null) {
      return this.personaHumana.obtenerMedioFavorito().getTipo().name();
    } else if (this.personaJuridica != null) {
      return this.personaJuridica.obtenerMedioFavorito().getTipo().name();
    }
    throw new IllegalStateException("El donante no posee un tipo de contacto asociado");
  }
}
