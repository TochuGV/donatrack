package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PersonaDonanteMapper { // Su funcion es parsear DTOs a instancias de objetos

  public PersonaDonante toEntity(DonanteImportDTO request){
    Documento documento = this.parsearDocumento(request.documento());
    MedioContacto[] contactos = this.parsearMediosContacto(request.contactos());

    if (request.tipoPersona().equals("HUMANA")) {
      String[] nombreCompleto = this.separarNombreYApellido(request.nombre());
      String nombre = nombreCompleto[0];
      String apellido = nombreCompleto[1];

      return new PersonaHumana(nombre, apellido, documento, contactos);
    } else if(request.tipoPersona().equals("JURIDICA")) {
      String razonSocial = request.nombre();

      return new PersonaJuridica(razonSocial, documento, contactos);
    } else throw new IllegalArgumentException("Tipo de persona no reconocido: " + request.tipoPersona());
  }

  public PersonaHumana toEntity(PersonaHumanaCreateRequestDTO request) {
    Documento documento = this.parsearDocumento(request.documento());
    MedioContacto[] contactos = this.parsearMediosContacto(request.contactos());

    return new PersonaHumana(request.nombre(), request.apellido(), documento, contactos);
  }

  public PersonaJuridica toEntity(PersonaJuridicaCreateRequestDTO request) {
    Documento documento = this.parsearDocumento(request.documento());
    MedioContacto[] contactos = this.parsearMediosContacto(request.contactos());

    return new PersonaJuridica(request.razonSocial(), documento, contactos);
  }

  public DonanteResponseDTO toResponse(PersonaDonante donante) {
    String nombreAMostrar;
    String contactoPrincipal;

    if (donante instanceof PersonaHumana h) {
      nombreAMostrar = h.getNombre() + " " + h.getApellido();
      contactoPrincipal = h.getMedioContactoPreferido().getValor();
    } else if (donante instanceof PersonaJuridica j){
      nombreAMostrar = j.getRazonSocial();
      contactoPrincipal = j.getListaMediosContacto().getFirst().getValor();
      // Se toma el primer medio de contacto, se podría tomar uno al azar, pero el enunciado no menciona nada.
    } else {
      throw new IllegalStateException("Tipo de donante desconocido");
    }

    return new DonanteResponseDTO(
            donante.getId(),
            nombreAMostrar,
            donante.getDocumento().getValor(),
            contactoPrincipal,
            (donante instanceof PersonaHumana) ? "HUMANA" : "JURÍDICA"
    );
  }

  public PersonaHumanaUpdateRequestDTO toHumanaUpdateDTO(DonanteImportDTO dto) {
    String[] nombreCompleto = this.separarNombreYApellido(dto.nombre());

    return new PersonaHumanaUpdateRequestDTO(nombreCompleto[0], nombreCompleto[1], dto.contactos());
  }

  public PersonaJuridicaUpdateRequestDTO toJuridicaUpdateDTO(DonanteImportDTO dto) {
    return new PersonaJuridicaUpdateRequestDTO(dto.nombre(), dto.contactos());
  }

  public MedioContacto[] parsearMediosContacto(List<MedioContactoDTO> contactos) {
    return contactos.stream()
            .map(c -> new MedioContacto(c.valor(), TipoMedioContacto.valueOf(c.tipo())))
            .toArray(MedioContacto[]::new);
  }

  private Documento parsearDocumento(DocumentoDTO documento) {
    TipoDocumento tipo = TipoDocumento.valueOf(documento.tipo());
    String valor = documento.numero();

    return new Documento(tipo, valor);
  }

  private String[] separarNombreYApellido(String nombreCompleto) { // TODO: SOLO ANDA CON 1 NOMBRE Y 1 APELLIDO
    String[] partes = nombreCompleto.split("\\s+");
    return new String[]{partes[0], partes[1]};
  }
/*
  private String[] separarNombreYApellido(String nombreCompleto) { // TODO: METODO QUE CONSIDERA MAS POSIBILIDADES, ES HORRIBLE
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
  }*/
}
