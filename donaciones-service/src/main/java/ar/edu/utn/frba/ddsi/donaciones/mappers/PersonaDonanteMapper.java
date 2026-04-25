package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DonanteImportDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.CorreoEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TelefonoEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.*;
import org.springframework.stereotype.Component;

@Component
public class PersonaDonanteMapper { // Basicamente se encarga UNICAMENTE de parsear un dto a una personaDonante

  public PersonaDonante parsearDonanteDTO(DonanteImportDTO dto){
    Documento documento = this.parsearDocumento(dto.tipoDoc(), dto.documento());
    MedioContacto telefono = null; // = new MedioContacto(dto.telefono(), new TelefonoEstrategia()); // TODO: POSIBLEMENTE CAMBIE, DEBIDO AL ENUM DE MEDIOCONTACTO
    MedioContacto email = null; // = new MedioContacto(dto.email(), new CorreoEstrategia());         // TODO: POSIBLEMENTE CAMBIE, DEBIDO AL ENUM DE MEDIOCONTACTO

    if (dto.tipoPersona().equals("HUMANA")) {
      String[] nombreCompleto = this.separarNombreYApellido(dto.nombre());
      String nombre = nombreCompleto[0];
      String apellido = nombreCompleto[1];

      return new PersonaHumana(nombre, apellido, documento, email, telefono); //TODO: MODIFICAR CON METODOS CRUD DEL SERVICIO DE PERSONA DONATE (CUANDO ESTEN)
    } else if(dto.tipoPersona().equals("JURIDICA")) {
      String razonSocial = dto.nombre();

      return new PersonaJuridica(razonSocial, documento, email, telefono);    //TODO: MODIFICAR CON METODOS CRUD DEL SERVICIO DE PERSONA DONATE (CUANDO ESTEN)
    } else throw new IllegalArgumentException("Tipo de persona no reconocido: " + dto.tipoPersona());
  }

  private Documento parsearDocumento(String tipoDoc, String documento) {
    TipoDocumento tipo = TipoDocumento.valueOf(tipoDoc);

    return new Documento(tipo, documento);
  }

  private String[] separarNombreYApellido(String nombreCompleto) {
    if (nombreCompleto == null || nombreCompleto.isEmpty()) {
      return new String[]{"", ""};
    }

    String[] partes = nombreCompleto.split("\\s+");
    int cantidad = partes.length;

    if (cantidad == 1) {
      return new String[]{partes[0], ""};                                             // Solo puso un nombre
    }

    if (cantidad == 2) {
      return new String[]{partes[0], partes[1]};                                      // Nombre y apellido
    }

    StringBuilder nombre = new StringBuilder();
    StringBuilder apellido = new StringBuilder();

    if (cantidad == 3) {
      nombre.append(partes[0]).append(" ").append(partes[1]);                         // Primer y segundo nombre
      apellido.append(partes[2]);                                                     // Apellido
    } else {
      for (int i = 0; i < cantidad - 2; i++) {
        nombre.append(partes[i]).append(" ");                                         // Todos los nombres que haya
      }
      apellido.append(partes[cantidad - 2]).append(" ").append(partes[cantidad - 1]); // Los dos apellidos, asumiendo que no hay más (no hay más)
    }

    return new String[]{nombre.toString().trim(), apellido.toString().trim()};
  }
}
