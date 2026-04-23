package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public abstract class PersonaDonante {
  protected List<MedioContacto> listaMediosContacto = new ArrayList<>();
  protected List<Donacion> donaciones = new ArrayList<>();
  @Setter
  protected Documento documento;

  public void agregarMediosContacto(MedioContacto ... mediosContacto) {
    Collections.addAll(this.listaMediosContacto, mediosContacto);
  }

  public void agregarDonaciones(Donacion ... donaciones) {
    Collections.addAll(this.donaciones, donaciones);
  }

}

/*
// En entities
public void agregarMedioContacto(MedioContacto nuevoMedio) {
    if (nuevoMedio == null) {
        throw new IllegalArgumentException("El medio de contacto no puede ser nulo");
    }
    // Acá podés validar que no te agreguen un correo duplicado, por ejemplo
    this.listaMediosContacto.add(nuevoMedio);
}
 */

/*
// En services
public void registrarNuevoMedioParaDonante(String identificador, MedioContacto nuevoMedio) {
    // 1. Buscar a la persona (por ahora en una lista en memoria, a futuro en BD)
    PersonaDonante persona = buscarPersonaPorIdentificador(identificador);

    // 2. Delegar la acción y la lógica de negocio a la ENTIDAD
    persona.agregarMedioContacto(nuevoMedio);
}
 */