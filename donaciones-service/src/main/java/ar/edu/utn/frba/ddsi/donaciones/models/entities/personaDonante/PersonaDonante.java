package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class PersonaDonante {
  @Getter
  protected Documento documento;
  protected List<MedioContacto> listaMediosContacto = new ArrayList<>();
  protected List<Donacion> donaciones = new ArrayList<>();

  // Es obligatorio instanciar a una persona con un medio de contacto.
  // Por este motivo, lo puse en el constructor.
  // La idea es que se vincule uno y se agregue a la lista.

  protected PersonaDonante(MedioContacto medioContactoInicial) {
    if (medioContactoInicial == null) {
      throw new IllegalArgumentException("Es obligatorio proveer al menos un medio de contacto.");
    }
    this.listaMediosContacto.add(medioContactoInicial);
  }

  public void agregarMediosContacto(MedioContacto ... mediosContacto) {
    Collections.addAll(this.listaMediosContacto, mediosContacto);
  }

  public void eliminarMedioContacto(MedioContacto medio) {
    if (this.listaMediosContacto.size() == 1 && this.listaMediosContacto.contains(medio)) {
      throw new IllegalStateException("La persona no puede quedarse sin medios de contacto.");
    }
    this.listaMediosContacto.remove(medio);
  }

  public void agregarDonaciones(Donacion ... donaciones) {
    Collections.addAll(this.donaciones, donaciones);
  }

  // Estos dos últimos métodos no están definidos con un '@Getter' genérico.
  // Se tratan como una lista no modificable.
  // La idea es que si por algún motivo, alguien realiza alguna acción fuera de esta clase, no se pueda modificar.
  // Por ejemplo, 'persona.getListaMediosContacto().clear()'.
  // Esto haría que se borrara toda la lista y tiraría una excepción.
  // La única forma de que se puedan modificar estas listas es mediante los métodos definidos en esta clase.

  public List<MedioContacto> getListaMediosContacto() {
    return Collections.unmodifiableList(this.listaMediosContacto);
  }

  public List<Donacion> getDonaciones() {
    return Collections.unmodifiableList(this.donaciones);
  }
}

/*
// En services
public void registrarNuevoMedioParaDonante(String identificador, MedioContacto nuevoMedio) {
    // 1. Buscar a la persona (por ahora en una lista en memoria, a futuro en BD)
    PersonaDonante persona = buscarPersonaPorIdentificador(identificador);

    // 2. Delegar la acción y la lógica de negocio a la ENTIDAD
    persona.agregarMedioContacto(nuevoMedio);
}
 */