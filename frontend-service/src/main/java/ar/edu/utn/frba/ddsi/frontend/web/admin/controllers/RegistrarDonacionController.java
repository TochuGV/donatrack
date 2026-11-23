package ar.edu.utn.frba.ddsi.frontend.web.admin.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.DonacionRegistroForm;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.ItemBienForm;
import ar.edu.utn.frba.ddsi.frontend.web.admin.mappers.DonacionRegistroViewMapper;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.LoteDeDonacionRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.LoteService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaJuridicaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.SubcategoriaService;
import ar.edu.utn.frba.ddsi.frontend.storage.AlmacenamientoService;
import ar.edu.utn.frba.ddsi.frontend.storage.CategoriaArchivo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.context.support.DefaultMessageSourceResolvable;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class RegistrarDonacionController {
  private final AlmacenamientoService almacenamientoService;
  private final CategoriaService categoriaService;
  private final SubcategoriaService subcategoriaService;
  private final LoteService loteService;
  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final DonacionRegistroViewMapper viewMapper;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @PreAuthorize("hasRole('ADMIN') and hasAnyAuthority('VER_DONACION')")
  @GetMapping({"/admin/registrar-donacion", "/views/admin/registrar-donacion.html"})
  public String mostrarFormulario(@RequestParam(required = false) Long donanteId,
                                  @RequestParam(required = false) String tipoDonante,
                                  Model model) {
    DonacionRegistroForm form;
    if (!model.containsAttribute("donacionForm")) {
      form = new DonacionRegistroForm();
      form.getBienes().add(new ItemBienForm());
      model.addAttribute("donacionForm", form);
    } else {
      form = (DonacionRegistroForm) model.getAttribute("donacionForm");
    }

    if (donanteId != null && form != null) {
      String tipo = (tipoDonante != null && !tipoDonante.isBlank()) ? tipoDonante.trim().toUpperCase() : "HUMANA";
      form.setIdDonante(donanteId);
      form.setTipoDonante(tipo);
      try {
        if ("JURIDICA".equalsIgnoreCase(tipo)) {
          var juridica = personaJuridicaService.findById(donanteId);
          model.addAttribute("donantePreseleccionado", viewMapper.toDonanteBusqueda(juridica));
        } else {
          var humana = personaHumanaService.findById(donanteId);
          model.addAttribute("donantePreseleccionado", viewMapper.toDonanteBusqueda(humana));
        }
      } catch (Exception e) {
        log.warn("No se pudo precargar información del donante | donanteId={} mensaje={}", donanteId, e.getMessage());
      }
    }

    cargarDatosFormulario(model);
    return "admin/registrar-donacion";
  }

  @PreAuthorize("hasRole('ADMIN') and hasAnyAuthority('CREAR_DONACION')")
  @PostMapping({"/admin/registrar-donacion", "/views/admin/registrar-donacion.html"})
  public String registrarDonacion(@Valid @ModelAttribute("donacionForm") DonacionRegistroForm form,
                                  BindingResult bindingResult,
                                  @RequestParam(value = "imagenDonacion", required = false) MultipartFile imagenDonacion,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
      List<String> errores = bindingResult.getAllErrors().stream()
          .map(DefaultMessageSourceResolvable::getDefaultMessage)
          .filter(Objects::nonNull)
          .filter(s -> !s.isBlank())
          .distinct()
          .toList();
      model.addAttribute("erroresValidacion", errores);
      cargarDatosFormulario(model);
      return "admin/registrar-donacion";
    }

    List<String> keysSubidasEnRequest = new ArrayList<>();
    List<ItemBienForm> itemsConFotoNueva = new ArrayList<>();
    try {
      for (ItemBienForm item : form.getBienes()) {
        if (item.getArchivoFoto() != null && !item.getArchivoFoto().isEmpty()) {
          String keyImagen = almacenamientoService.guardarImagen(item.getArchivoFoto(), CategoriaArchivo.BIENES);
          keysSubidasEnRequest.add(keyImagen);
          itemsConFotoNueva.add(item);
          item.setUrlFoto(keyImagen);
        }
      }
      LoteDeDonacionRequest request = viewMapper.toRequest(form);
      loteService.create(request);
      redirectAttributes.addFlashAttribute("mensajeExito", "¡Donación registrada con éxito en el depósito!");
      return "redirect:/admin/historial-donaciones";
    } catch (Exception e) {
      for (String key : keysSubidasEnRequest) {
        almacenamientoService.eliminarImagen(key);
      }
      for (ItemBienForm item : itemsConFotoNueva) {
        item.setUrlFoto(null);
      }
      log.error("Error registrando donación (rollback de {} imágenes ejecutado) | mensaje={}",
          keysSubidasEnRequest.size(), e.getMessage(), e);
      String mensaje = extraerMensajeError(e);
      model.addAttribute("mensajeError", "Error al registrar la donación: " + mensaje);
      cargarDatosFormulario(model);
      return "admin/registrar-donacion";
    }
  }

  private void cargarDatosFormulario(Model model) {
    try {
      List<CategoriaResponse> categorias = categoriaService.findAll();
      List<SubcategoriaResponse> subcategorias = subcategoriaService.findAll();

      model.addAttribute("categorias", categorias);
      model.addAttribute("subcategorias", subcategorias);
      model.addAttribute("subcategoriasJson", objectMapper.writeValueAsString(subcategorias));
    } catch (Exception e) {
      log.error("Error cargando datos de formulario de donación | mensaje={}", e.getMessage(), e);
      model.addAttribute("categorias", List.of());
      model.addAttribute("subcategorias", List.of());
      model.addAttribute("subcategoriasJson", "[]");
      model.addAttribute("mensajeError", "503 - No se pudo sincronizar la información con el servicio de donaciones: ");
    }
  }

  private String extraerMensajeError(Exception e) {
    if (e instanceof WebClientResponseException wcre) {
      try {
        ErrorResponse err = wcre.getResponseBodyAs(ErrorResponse.class);
        if (err != null && err.message() != null && !err.message().isBlank()) {
          return err.message();
        }
      } catch (Exception ex) {
        log.trace("No se pudo deserializar ErrorResponse | mensaje={}", ex.getMessage());
      }
      return "Error de comunicación con el servicio de donaciones (" + wcre.getStatusCode().value() + ").";
    }
    return e.getMessage() != null ? e.getMessage() : "Ocurrió un error inesperado al registrar la donación.";
  }
}
