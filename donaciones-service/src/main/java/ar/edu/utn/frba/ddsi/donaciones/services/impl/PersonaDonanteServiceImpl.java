package ar.edu.utn.frba.ddsi.donaciones.services.impl;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DonanteImportDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.CorreoEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TelefonoEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.*;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaDonanteService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PersonaDonanteServiceImpl implements PersonaDonanteService {

  private List<PersonaDonante> donantesGuardados = new ArrayList<>(); // Simulacion de almacenamiento, para simular validaciones
  /*
  public void procesarDonanteImportado(DonanteImportDTO donanteDTO) {

    PersonaDonante donanteExistente = this.buscarPorEmail(donanteDTO.email());
    PersonaDonante donanteImportado = this.parsearDonanteDTO(donanteDTO);

    if (donanteExistente != null) {
      //actualizar(donanteExistente, donanteImportado); TODO: habria que procesar el dto antes
    } else {
      //crearDonante(donanteImportado); TODO: habria que procesar el dto antes
    }
  }

  private PersonaDonante parsearDonanteDTO(DonanteImportDTO dto){
    Documento documento = this.parsearDocumento(dto.tipoDoc(), dto.documento());
    MedioContacto telefono = new MedioContacto(dto.telefono(), new TelefonoEstrategia());
    MedioContacto email = new MedioContacto(dto.email(), new CorreoEstrategia());

    if (dto.tipoPersona().equals("HUMANA")) {
      String[] nombreCompleto = this.separarNombreYApellido(dto.nombre());
      String nombre = nombreCompleto[0];
      String apellido = nombreCompleto[1];

      return new PersonaHumana(nombre, apellido, documento, email, telefono);
    } else if(dto.tipoPersona().equals("JURIDICA")) {
      String razonSocial = dto.nombre();

      return new PersonaJuridica(razonSocial, documento, email, telefono);
    } else throw new IllegalArgumentException("Es obligatorio proveer al menos un medio de contacto.");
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
      return new String[]{partes[0], ""}; // Solo puso un nombre
    }

    if (cantidad == 2) {
      return new String[]{partes[0], partes[1]}; // Nombre y apellido
    }

    StringBuilder nombre = new StringBuilder();
    StringBuilder apellido = new StringBuilder();

    if (cantidad == 3) {
      nombre.append(partes[0]).append(" ").append(partes[1]); // Primer y segundo nombre
      apellido.append(partes[2]); // Apellido
    } else {
      for (int i = 0; i < cantidad - 2; i++) {
        nombre.append(partes[i]).append(" "); // Todos los nombres que haya
      }
      apellido.append(partes[cantidad - 2]).append(" ").append(partes[cantidad - 1]); // Los dos apellido, asumiendo que no hay mas (no hay mas)
    }

    return new String[]{nombre.toString().trim(), apellido.toString().trim()};
  } // TODO: hasta deberia ser abstraido a otro servicio
  */


    private PersonaDonante buscarPorEmail(String email) {
        return null;
    }

    public void createDonante() {

    }

    public void getDonante() {

    }

    public void updateDonante() {

    }

    public void deleteDonante() {

    }
}
