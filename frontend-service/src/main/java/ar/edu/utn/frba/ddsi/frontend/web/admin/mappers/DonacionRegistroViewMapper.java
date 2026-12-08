package ar.edu.utn.frba.ddsi.frontend.web.admin.mappers;

import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.DonacionRegistroForm;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.DonanteBusquedaDTO;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.ItemBienForm;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.ItemBienDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.LoteDeDonacionRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class DonacionRegistroViewMapper {

  public DonanteBusquedaDTO toDonanteBusqueda(PersonaHumanaResponse h) {
    if (h == null) return null;
    String nombre = (h.nombre() != null ? h.nombre() : "") + " " + (h.apellido() != null ? h.apellido() : "");
    String doc = "";
    if (h.documento() != null) {
      doc = (h.documento().tipo() != null ? h.documento().tipo() + " " : "") +
            (h.documento().numero() != null ? h.documento().numero() : "");
    }
    String contacto = (h.contactos() != null && !h.contactos().isEmpty() && h.contactos().getFirst().valor() != null)
        ? h.contactos().getFirst().valor()
        : "";
    return new DonanteBusquedaDTO(h.id(), "HUMANA", nombre.trim(), doc.trim(), contacto.trim());
  }

  public DonanteBusquedaDTO toDonanteBusqueda(PersonaJuridicaResponse j) {
    if (j == null) return null;
    String nombre = j.razonSocial() != null ? j.razonSocial() : "Entidad Jurídica";
    String doc = "";
    if (j.documento() != null) {
      doc = (j.documento().tipo() != null ? j.documento().tipo() + " " : "") +
            (j.documento().numero() != null ? j.documento().numero() : "");
    }
    String contacto = (j.contactos() != null && !j.contactos().isEmpty() && j.contactos().getFirst().valor() != null)
        ? j.contactos().getFirst().valor()
        : "";
    return new DonanteBusquedaDTO(j.id(), "JURIDICA", nombre.trim(), doc.trim(), contacto.trim());
  }

  public List<DonanteBusquedaDTO> toDonanteBusquedaList(
      List<PersonaHumanaResponse> humanas,
      List<PersonaJuridicaResponse> juridicas
  ) {
    List<DonanteBusquedaDTO> resultado = new ArrayList<>();

    if (humanas != null) {
      for (PersonaHumanaResponse h : humanas) {
        DonanteBusquedaDTO dto = toDonanteBusqueda(h);
        if (dto != null) resultado.add(dto);
      }
    }

    if (juridicas != null) {
      for (PersonaJuridicaResponse j : juridicas) {
        DonanteBusquedaDTO dto = toDonanteBusqueda(j);
        if (dto != null) resultado.add(dto);
      }
    }

    return resultado;
  }

  public LoteDeDonacionRequest toRequest(DonacionRegistroForm form) {
    Long idHumano = "HUMANA".equalsIgnoreCase(form.getTipoDonante()) ? form.getIdDonante() : null;
    Long idJuridico = "JURIDICA".equalsIgnoreCase(form.getTipoDonante()) ? form.getIdDonante() : null;

    String descripcion = (form.getDescripcionLote() != null && !form.getDescripcionLote().isBlank())
        ? form.getDescripcionLote().trim()
        : "Carga de donación física recibida en depósito";

    List<ItemBienDTO> bienesDTO = new ArrayList<>();
    if (form.getBienes() != null) {
      for (ItemBienForm item : form.getBienes()) {
        Double largo = (item.getLargo() != null && item.getLargo() > 0) ? item.getLargo() : 10.0;
        Double ancho = (item.getAncho() != null && item.getAncho() > 0) ? item.getAncho() : 10.0;
        Double altura = (item.getAltura() != null && item.getAltura() > 0) ? item.getAltura() : 10.0;
        Double peso = (item.getPeso() != null && item.getPeso() > 0) ? item.getPeso() : 1.0;

        LocalDate fechaVto = Boolean.TRUE.equals(item.getEsPerecedero()) ? item.getFechaVencimiento() : null;
        String estadoFisico = null;
        if (!Boolean.TRUE.equals(item.getEsPerecedero())
            && item.getCondicion() != null
            && !item.getCondicion().isBlank()
            && !"NO_CALIFICA".equalsIgnoreCase(item.getCondicion().trim())) {
          estadoFisico = item.getCondicion().trim().toUpperCase(Locale.ROOT);
        }

        String urlFotoLimpia = sanitizarUrlFoto(item.getUrlFoto());
        bienesDTO.add(new ItemBienDTO(
            item.getDescripcion() != null ? item.getDescripcion().trim() : "Bien sin descripción",
            item.getCantidad() != null ? item.getCantidad() : 1,
            item.getIdSubcategoria(),
            largo,
            ancho,
            altura,
            peso,
            fechaVto,
            estadoFisico,
            urlFotoLimpia,
            item.getDescripcionFoto()
        ));
      }
    }

    return new LoteDeDonacionRequest(
        descripcion,
        idHumano,
        idJuridico,
        bienesDTO
    );
  }

  private String sanitizarUrlFoto(String urlFoto) {
    if (urlFoto == null) {
      return null;
    }
    String limpia = urlFoto.trim();
    if (limpia.isEmpty() || limpia.regionMatches(true, 0, "data:", 0, 5)) {
      return null;
    }
    return limpia;
  }
}
