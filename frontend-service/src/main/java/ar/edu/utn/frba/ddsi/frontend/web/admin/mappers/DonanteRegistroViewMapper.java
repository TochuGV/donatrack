package ar.edu.utn.frba.ddsi.frontend.web.admin.mappers;

import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.ContactoItemForm;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.DonanteRegistroForm;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.RepresentanteItemForm;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.RubroDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequest;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DonanteRegistroViewMapper {

  public PersonaHumanaCreateRequest toPersonaHumanaRequest(DonanteRegistroForm form) {
    DocumentoDTO doc = new DocumentoDTO(
        normalizarTipoDoc(form.getTipoDocumento()),
        limpiarNumeroDoc(form.getNumeroDocumento())
    );

    DireccionDTO dir = new DireccionDTO(
        trimSafe(form.getCalle()),
        form.getAltura() != null ? form.getAltura() : 1,
        trimSafe(form.getCiudad()),
        trimSafe(form.getProvincia()),
        trimSafe(form.getPais())
    );

    List<MedioContactoHumanoDTO> contactos = new ArrayList<>();
    if (form.getContactos() != null) {
      boolean hasPreferido = false;
      for (ContactoItemForm c : form.getContactos()) {
        if (c.getValor() != null && !c.getValor().isBlank()) {
          boolean pref = Boolean.TRUE.equals(c.getEsPreferido());
          if (pref) hasPreferido = true;
          contactos.add(new MedioContactoHumanoDTO(
              normalizarTipoContacto(c.getTipo()),
              c.getValor().trim(),
              pref
          ));
        }
      }
      if (!hasPreferido && !contactos.isEmpty()) {
        MedioContactoHumanoDTO first = contactos.getFirst();
        contactos.set(0, new MedioContactoHumanoDTO(first.tipo(), first.valor(), true));
      }
    }

    String genero = form.getGenero() != null ? form.getGenero().trim().toUpperCase() : "OTRO";
    if (!genero.equals("MASCULINO") && !genero.equals("FEMENINO") && !genero.equals("OTRO")) {
      genero = "OTRO";
    }

    return new PersonaHumanaCreateRequest(
        trimSafe(form.getNombre()),
        trimSafe(form.getApellido()),
        doc,
        contactos,
        dir,
        genero,
        form.getFechaNacimiento()
    );
  }

  public PersonaJuridicaCreateRequest toPersonaJuridicaRequest(DonanteRegistroForm form) {
    DocumentoDTO doc = new DocumentoDTO(
        normalizarTipoDoc(form.getTipoDocumentoJuridica()),
        limpiarNumeroDoc(form.getNumeroDocumentoJuridica())
    );

    DireccionDTO dir = new DireccionDTO(
        trimSafe(form.getCalle()),
        form.getAltura() != null ? form.getAltura() : 1,
        trimSafe(form.getCiudad()),
        trimSafe(form.getProvincia()),
        trimSafe(form.getPais())
    );

    List<MedioContactoDTO> contactos = new ArrayList<>();
    if (form.getContactos() != null) {
      for (ContactoItemForm c : form.getContactos()) {
        if (c.getValor() != null && !c.getValor().isBlank()) {
          contactos.add(new MedioContactoDTO(
              normalizarTipoContacto(c.getTipo()),
              c.getValor().trim()
          ));
        }
      }
    }

    List<RepresentanteDTO> reps = new ArrayList<>();
    if (form.getRepresentantes() != null) {
      for (RepresentanteItemForm r : form.getRepresentantes()) {
        if (r.getNombre() != null && !r.getNombre().isBlank()) {
          MedioContactoDTO medioRep = new MedioContactoDTO(
              normalizarTipoContacto(r.getTipoContacto()),
              r.getValorContacto() != null ? r.getValorContacto().trim() : ""
          );
          reps.add(new RepresentanteDTO(
              r.getNombre().trim(),
              r.getApellido() != null ? r.getApellido().trim() : "",
              medioRep,
              null
          ));
        }
      }
    }

    String tipoOrg = form.getTipoOrganizacion() != null ? form.getTipoOrganizacion().trim().toUpperCase() : "EMPRESA";

    String rubroNombre = trimSafe(form.getRubroNombre());
    String rubroDesc = trimSafe(form.getRubroDescripcion());
    if (rubroDesc.isBlank()) {
      rubroDesc = rubroNombre;
    }
    RubroDTO rubro = new RubroDTO(rubroNombre, rubroDesc);

    return new PersonaJuridicaCreateRequest(
        trimSafe(form.getRazonSocial()),
        doc,
        tipoOrg,
        rubro,
        contactos,
        reps,
        dir
    );
  }

  private String normalizarTipoDoc(String tipo) {
    if (tipo == null || tipo.isBlank()) return "DNI";
    String t = tipo.trim().toUpperCase();
    if (t.equals("DNI") || t.equals("CUIT") || t.equals("OTRO")) return t;
    if (t.equals("CUIL")) return "CUIT";
    return "OTRO";
  }

  private String normalizarTipoContacto(String tipo) {
    if (tipo == null || tipo.isBlank()) return "CORREO";
    String t = tipo.trim().toUpperCase();
    if (t.contains("MAIL") || t.equals("EMAIL") || t.equals("CORREO")) return "CORREO";
    if (t.contains("WHATSAPP") || t.contains("WSP")) return "WHATSAPP";
    if (t.contains("SMS") || t.contains("TEL")) return "SMS";
    return "CORREO";
  }

  private String limpiarNumeroDoc(String doc) {
    if (doc == null) return "";
    return doc.trim().replace(".", "").replace("-", "");
  }

  private String trimSafe(String val) {
    return val != null ? val.trim() : "";
  }

  public PersonaHumanaUpdateRequest toPersonaHumanaUpdateRequest(DonanteRegistroForm form) {
    DireccionDTO dir = new DireccionDTO(
        trimSafe(form.getCalle()),
        form.getAltura() != null ? form.getAltura() : 1,
        trimSafe(form.getCiudad()),
        trimSafe(form.getProvincia()),
        trimSafe(form.getPais())
    );

    List<MedioContactoHumanoDTO> contactos = new ArrayList<>();
    if (form.getContactos() != null) {
      boolean hasPreferido = false;
      for (ContactoItemForm c : form.getContactos()) {
        if (c.getValor() != null && !c.getValor().isBlank()) {
          boolean pref = Boolean.TRUE.equals(c.getEsPreferido());
          if (pref) hasPreferido = true;
          contactos.add(new MedioContactoHumanoDTO(
              normalizarTipoContacto(c.getTipo()),
              c.getValor().trim(),
              pref
          ));
        }
      }
      if (!hasPreferido && !contactos.isEmpty()) {
        MedioContactoHumanoDTO first = contactos.getFirst();
        contactos.set(0, new MedioContactoHumanoDTO(first.tipo(), first.valor(), true));
      }
    }

    String genero = form.getGenero() != null ? form.getGenero().trim().toUpperCase() : "OTRO";
    if (!genero.equals("MASCULINO") && !genero.equals("FEMENINO") && !genero.equals("OTRO")) {
      genero = "OTRO";
    }

    return new PersonaHumanaUpdateRequest(
        dir,
        contactos,
        genero,
        form.getFechaNacimiento()
    );
  }

  public PersonaJuridicaUpdateRequest toPersonaJuridicaUpdateRequest(DonanteRegistroForm form) {
    DireccionDTO dir = new DireccionDTO(
        trimSafe(form.getCalle()),
        form.getAltura() != null ? form.getAltura() : 1,
        trimSafe(form.getCiudad()),
        trimSafe(form.getProvincia()),
        trimSafe(form.getPais())
    );

    List<MedioContactoDTO> contactos = new ArrayList<>();
    if (form.getContactos() != null) {
      for (ContactoItemForm c : form.getContactos()) {
        if (c.getValor() != null && !c.getValor().isBlank()) {
          contactos.add(new MedioContactoDTO(
              normalizarTipoContacto(c.getTipo()),
              c.getValor().trim()
          ));
        }
      }
    }

    List<RepresentanteDTO> reps = new ArrayList<>();
    if (form.getRepresentantes() != null) {
      for (RepresentanteItemForm r : form.getRepresentantes()) {
        if (r.getNombre() != null && !r.getNombre().isBlank()) {
          MedioContactoDTO medioRep = new MedioContactoDTO(
              normalizarTipoContacto(r.getTipoContacto()),
              r.getValorContacto() != null ? r.getValorContacto().trim() : ""
          );
          reps.add(new RepresentanteDTO(
              r.getNombre().trim(),
              r.getApellido() != null ? r.getApellido().trim() : "",
              medioRep,
              null
          ));
        }
      }
    }

    String tipoOrg = form.getTipoOrganizacion() != null ? form.getTipoOrganizacion().trim().toUpperCase() : "EMPRESA";

    String rubroNombre = trimSafe(form.getRubroNombre());
    String rubroDesc = trimSafe(form.getRubroDescripcion());
    if (rubroDesc.isBlank()) {
      rubroDesc = rubroNombre;
    }
    RubroDTO rubro = new RubroDTO(rubroNombre, rubroDesc);

    return new PersonaJuridicaUpdateRequest(
        dir,
        rubro,
        contactos,
        reps,
        tipoOrg
    );
  }

}
