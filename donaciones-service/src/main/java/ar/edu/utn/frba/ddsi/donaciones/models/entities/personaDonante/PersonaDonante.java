package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.Documento;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class PersonaDonante {
  @Getter
  private Long id;
  @Getter
  protected Documento documento;
  protected List<MedioContacto> mediosContacto = new ArrayList<>();
  protected List<DonacionSegmentada> donaciones = new ArrayList<>();

  protected PersonaDonante(Documento documento, MedioContacto ... mediosContacto) {
    if (documento == null) {
      throw new IllegalArgumentException("El documento es obligatorio.");
    }

    if (mediosContacto == null || mediosContacto.length == 0) {
      throw new IllegalArgumentException("Es obligatorio proveer al menos un medio de contacto.");
    }

    this.documento = documento;
    this.agregarMediosContacto(mediosContacto);
  }

  public void asignarId(Long nuevoId) {
    if (this.id != null) {
      throw new IllegalStateException("Esta entidad ya tiene un ID asignado.");
    }
    this.id = nuevoId;
  }

  public void agregarMediosContacto(MedioContacto ... mediosContacto) {
    if (mediosContacto != null) {
      Collections.addAll(this.mediosContacto, mediosContacto);
    }
  }

  public void eliminarMedioContacto(MedioContacto medio) {
    if (!this.mediosContacto.contains(medio)) {
      throw new IllegalArgumentException("El medio de contacto '" + medio.getValor() + "' no pertence a esta persona.");
    }

    if (this.mediosContacto.size() == 1) {
      throw new IllegalStateException("La persona no puede quedarse sin medios de contacto.");
    }

    this.mediosContacto.remove(medio);
  }

  public void eliminarDonacion(DonacionSegmentada donacionSegmentada) {
    if (!this.donaciones.contains(donacionSegmentada)) {
      throw new IllegalArgumentException("Error al eliminar una donacion, la donacion no pertence a esta persona.");
    }

    this.donaciones.remove(donacionSegmentada);
  }

  public void agregarDonaciones(DonacionSegmentada... donaciones) {
    Collections.addAll(this.donaciones, donaciones);
  }

  public void reemplazarMediosContacto(MedioContacto ... contactos) {
    if (contactos == null || contactos.length == 0) {
      throw new IllegalArgumentException("El donante debe tener al menos un medio de contacto");
    }
    this.mediosContacto.clear();
    Collections.addAll(this.mediosContacto, contactos);
  }

  // Estos dos últimos métodos no están definidos con un '@Getter' genérico.
  // Se tratan como una lista no modificable.
  // La idea es que si por algún motivo, alguien realiza alguna acción fuera de esta clase, no se pueda modificar.
  // Por ejemplo, 'persona.getListaMediosContacto().clear()'.
  // Esto haría que se borrara toda la lista y tiraría una excepción.
  // La única forma de que se puedan modificar estas listas es mediante los métodos definidos en esta clase.

  public List<MedioContacto> getListaMediosContacto() {
    return Collections.unmodifiableList(this.mediosContacto);
  }

  public List<DonacionSegmentada> getDonaciones() {
    return Collections.unmodifiableList(this.donaciones);
  }
}