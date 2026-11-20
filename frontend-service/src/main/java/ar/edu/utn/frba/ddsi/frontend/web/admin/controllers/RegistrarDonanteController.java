package ar.edu.utn.frba.ddsi.frontend.web.admin.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.ContactoItemForm;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.DonanteRegistroForm;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.RepresentanteItemForm;
import ar.edu.utn.frba.ddsi.frontend.web.admin.mappers.DonanteRegistroViewMapper;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.RolDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioCreateResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.services.UsuarioService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.common.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante.ImportacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.ImportacionService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaJuridicaService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class RegistrarDonanteController {

  private static final Pattern DNI_PATTERN = Pattern.compile("^\\d{1,9}$");
  private static final Pattern CUIT_PATTERN = Pattern.compile("^\\d{11}$");

  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final UsuarioService usuarioService;
  private final DonanteRegistroViewMapper viewMapper;
  private final ImportacionService importacionService;

  @InitBinder("donanteForm")
  public void initBinder(WebDataBinder binder, HttpServletRequest request) {
    String tipoDonante = request.getParameter("tipoDonante");
    if ("JURIDICA".equalsIgnoreCase(tipoDonante)) {
      binder.setDisallowedFields(
          "nombre", "apellido", "tipoDocumento", "numeroDocumento", "fechaNacimiento", "genero"
      );
    } else {
      binder.setDisallowedFields(
          "razonSocial", "tipoDocumentoJuridica", "numeroDocumentoJuridica",
          "tipoOrganizacion", "rubroNombre", "rubroDescripcion", "representantes*"
      );
    }
  }

  @GetMapping("/admin/registrar-donante")
  public String mostrarFormulario(@RequestParam(required = false) String returnUrl, Model model) {
    if (!model.containsAttribute("donanteForm")) {
      DonanteRegistroForm form = new DonanteRegistroForm();
      prepararListasFormulario(form);
      if (returnUrl != null && !returnUrl.isBlank() && returnUrl.startsWith("/") && !returnUrl.startsWith("//")) {
        form.setReturnUrl(returnUrl.trim());
      }
      model.addAttribute("donanteForm", form);
    }
    return "admin/registrar-donante";
  }

  @PreAuthorize("hasRole('ADMIN') and hasAnyAuthority('GESTIONAR_DONANTES')")
  @PostMapping("/admin/registrar-donante")
  public String registrarDonante(@ModelAttribute("donanteForm") DonanteRegistroForm form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {

    validarFormulario(form, bindingResult);

    if (bindingResult.hasErrors()) {
      List<String> errores = bindingResult.getAllErrors().stream()
          .map(this::obtenerMensajeError)
          .filter(Objects::nonNull)
          .filter(s -> !s.isBlank())
          .distinct()
          .toList();
      prepararListasFormulario(form);
      model.addAttribute("erroresValidacion", errores);
      return "admin/registrar-donante";
    }

    try {
      Long idGenerado;
      String tipo = form.getTipoDonante() != null ? form.getTipoDonante().toUpperCase() : "HUMANA";
      String nombreDonante;
      RolDTO rol = RolDTO.DONANTE;

      boolean isJuridica = "JURIDICA".equalsIgnoreCase(tipo);

      String email = null;
      if (form.getContactos() != null) {
        for (ContactoItemForm c : form.getContactos()) {
          if (c.getValor() == null || c.getValor().isBlank()) continue;
          String val = c.getValor().trim();
          String t = c.getTipo() != null ? c.getTipo().trim().toUpperCase() : "";
          if (val.contains("@")) {
            email = val;
            break;
          }
        }
      }

      UsuarioCreateRequest request;
      if (!isJuridica) {
        if (email == null || email.isBlank()) {
          throw new IllegalArgumentException("La persona humana debe tener al menos un correo para crear el usuario.");
        }
        String nombreUsuario = email.length() > 50 ? email.substring(0, 50) : email;
        request = new UsuarioCreateRequest(nombreUsuario, rol);
        usuarioService.checkIfExists(request);
      } else {
        if (email != null && !email.isBlank()) {
          String nombreUsuario = email.length() > 50 ? email.substring(0, 50) : email;
          request = new UsuarioCreateRequest(nombreUsuario, rol);
          usuarioService.checkIfExists(request);
        } else {
          request = null; // Se generará después como 'jur-<id>'.
        }
      }

      if (isJuridica) {
        PersonaJuridicaCreateRequest req = viewMapper.toPersonaJuridicaRequest(form);
        PersonaJuridicaResponse res = personaJuridicaService.create(req);
        idGenerado = res.id();
        nombreDonante = res.razonSocial();
        if (request == null) {
          String generated = "jur-" + idGenerado;
          if (generated.length() > 50) generated = generated.substring(0, 50);
          request = new UsuarioCreateRequest(generated, rol);
          usuarioService.checkIfExists(request);
        }
      } else {
        PersonaHumanaCreateRequest req = viewMapper.toPersonaHumanaRequest(form);
        PersonaHumanaResponse res = personaHumanaService.create(req);
        idGenerado = res.id();
        nombreDonante = res.nombre() + " " + res.apellido();
      }

      UsuarioCreateResponse usuarioCreado = usuarioService.create(request);

      VinculoUsuarioRequest vinculo = new VinculoUsuarioRequest(
        usuarioCreado.id(),
        usuarioCreado.nombre(),
        usuarioCreado.contrasenia()
      );

      if (isJuridica) {
        personaJuridicaService.updateUserId(idGenerado, vinculo);
      } else {
        personaHumanaService.updateUserId(idGenerado, vinculo);
      }

      log.info("Donante registrado desde frontend | donanteId={} tipo={}", idGenerado, tipo);
      redirectAttributes.addFlashAttribute("mensajeExito", "¡Donante " + nombreDonante + " registrado con éxito!");

      if (form.getReturnUrl() != null && !form.getReturnUrl().isBlank()
          && form.getReturnUrl().startsWith("/") && !form.getReturnUrl().startsWith("//")) {
        String url = form.getReturnUrl().trim();
        String separator = url.contains("?") ? "&" : "?";
        return "redirect:" + url + separator + "donanteId=" + idGenerado + "&tipoDonante=" + tipo;
      }

      return "redirect:/admin/registrar-donante";

    } catch (Exception e) {
      log.error("Error registrando donante | mensaje={}", e.getMessage(), e);
      String mensaje = extraerMensajeError(e);
      prepararListasFormulario(form);
      model.addAttribute("mensajeError", "Error al registrar el donante: " + mensaje);
      return "admin/registrar-donante";
    }
  }

  private void prepararListasFormulario(DonanteRegistroForm form) {
    if (form.getContactos().isEmpty()) {
      form.getContactos().add(new ContactoItemForm("CORREO", "", true));
    }
    if (form.getRepresentantes().isEmpty()) {
      form.getRepresentantes().add(new RepresentanteItemForm("", "", "CORREO", ""));
    }
  }

  private void validarFormulario(DonanteRegistroForm form, BindingResult bindingResult) {
    if (form.getCalle() == null || form.getCalle().isBlank()) {
      bindingResult.rejectValue("calle", "error.calle", "La calle de la dirección es obligatoria.");
    }
    if (!bindingResult.hasFieldErrors("altura") && (form.getAltura() == null || form.getAltura() <= 0)) {
      bindingResult.rejectValue("altura", "error.altura", "La altura debe ser un número positivo.");
    }
    if (form.getCiudad() == null || form.getCiudad().isBlank()) {
      bindingResult.rejectValue("ciudad", "error.ciudad", "La ciudad o localidad es obligatoria.");
    }
    if (form.getProvincia() == null || form.getProvincia().isBlank()) {
      bindingResult.rejectValue("provincia", "error.provincia", "La provincia es obligatoria.");
    }

    if (!Boolean.TRUE.equals(form.getAceptoTerminos())) {
      bindingResult.rejectValue("aceptoTerminos", "error.terminos", "Debe confirmar que el donante aceptó los términos y condiciones.");
    }

    boolean hasContactoValido = form.getContactos() != null && form.getContactos().stream()
        .anyMatch(c -> c.getValor() != null && !c.getValor().isBlank());

    if ("JURIDICA".equalsIgnoreCase(form.getTipoDonante())) {
      if (form.getRazonSocial() == null || form.getRazonSocial().isBlank()) {
        bindingResult.rejectValue("razonSocial", "error.razonSocial", "La razón social de la organización es obligatoria.");
      }
      validarDocumento("numeroDocumentoJuridica", form.getTipoDocumentoJuridica(), form.getNumeroDocumentoJuridica(),
          "El CUIT de la organización es obligatorio.", bindingResult);
      if (form.getRubroNombre() == null || form.getRubroNombre().isBlank()) {
        bindingResult.rejectValue("rubroNombre", "error.rubroNombre", "El rubro de la organización es obligatorio.");
      }
      if (!hasContactoValido) {
        bindingResult.rejectValue("contactos", "error.contactos", "Debe registrar al menos un medio de contacto para la organización.");
      }
      boolean hasRepValido = form.getRepresentantes() != null && form.getRepresentantes().stream()
          .anyMatch(r -> r.getNombre() != null && !r.getNombre().isBlank()
                      && r.getApellido() != null && !r.getApellido().isBlank()
                      && r.getValorContacto() != null && !r.getValorContacto().isBlank());
      if (!hasRepValido) {
        bindingResult.rejectValue("representantes", "error.representantes", "Debe registrar al menos un representante con nombre, apellido y medio de contacto.");
      } else {
        boolean repIncompleto = form.getRepresentantes().stream()
            .anyMatch(r -> (r.getNombre() != null && !r.getNombre().isBlank()) &&
                           (r.getApellido() == null || r.getApellido().isBlank() ||
                            r.getValorContacto() == null || r.getValorContacto().isBlank()));
        if (repIncompleto) {
          bindingResult.rejectValue("representantes", "error.representantes.incompleto", "Todos los representantes registrados deben incluir nombre, apellido y medio de contacto.");
        }
      }
    } else {
      if (form.getNombre() == null || form.getNombre().isBlank()) {
        bindingResult.rejectValue("nombre", "error.nombre", "El nombre es obligatorio.");
      }
      if (form.getApellido() == null || form.getApellido().isBlank()) {
        bindingResult.rejectValue("apellido", "error.apellido", "El apellido es obligatorio.");
      }
      validarDocumento("numeroDocumento", form.getTipoDocumento(), form.getNumeroDocumento(),
          "El número de documento es obligatorio.", bindingResult);
      if (!bindingResult.hasFieldErrors("fechaNacimiento") && form.getFechaNacimiento() != null) {
        if (form.getFechaNacimiento().isAfter(LocalDate.now())) {
          bindingResult.rejectValue("fechaNacimiento", "error.fechaNacimiento.futura", "La fecha de nacimiento no puede ser posterior a la fecha actual.");
        } else if (form.getFechaNacimiento().isBefore(LocalDate.of(1900, 1, 1))) {
          bindingResult.rejectValue("fechaNacimiento", "error.fechaNacimiento.minima", "La fecha de nacimiento no puede ser anterior al año 1900.");
        }
      }
      if (!hasContactoValido) {
        bindingResult.rejectValue("contactos", "error.contactos", "Debe registrar al menos un medio de contacto.");
      }
    }
  }

  private void validarDocumento(String campo, String tipo, String numero, String mensajeObligatorio, BindingResult bindingResult) {
    if (numero == null || numero.isBlank()) {
      bindingResult.rejectValue(campo, "error." + campo, mensajeObligatorio);
      return;
    }
    String documentoNormalizado = numero.trim().replaceAll("[.\\-\\s]", "");
    String tipoNorm = tipo != null ? tipo.trim().toUpperCase() : "DNI";
    if ("DNI".equals(tipoNorm) && !DNI_PATTERN.matcher(documentoNormalizado).matches()) {
      bindingResult.rejectValue(campo, "error." + campo + ".formato",
          "El DNI debe contener solo números y tener entre 1 y 9 dígitos.");
    } else if (("CUIT".equals(tipoNorm) || "CUIL".equals(tipoNorm)) && !CUIT_PATTERN.matcher(documentoNormalizado).matches()) {
      bindingResult.rejectValue(campo, "error." + campo + ".formato",
          "El CUIT/CUIL debe contener solo números y tener exactamente 11 dígitos.");
    }
  }

  private String obtenerMensajeError(ObjectError error) {
    if (error instanceof FieldError fe && fe.isBindingFailure()) {
      return switch (fe.getField()) {
        case "fechaNacimiento" -> "La fecha de nacimiento ingresada no tiene un formato válido.";
        case "altura" -> "La altura debe ser un número positivo.";
        default -> "El valor ingresado en el campo '" + fe.getField() + "' no es válido.";
      };
    }
    return error.getDefaultMessage();
  }

  @PreAuthorize("hasRole('ADMIN') and hasAnyAuthority('GESTIONAR_DONANTES', 'IMPORTAR_DONANTES')")
  @GetMapping("/admin/donantes/importaciones")
  @ResponseBody
  public ResponseEntity<List<ImportacionResponse>> listarImportaciones() {
    try {
      List<ImportacionResponse> importaciones = importacionService.obtenerTodas();
      return ResponseEntity.ok(importaciones != null ? importaciones : List.of());
    } catch (Exception e) {
      log.error("Error obteniendo lista de importaciones | mensaje={}", e.getMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
  }

  @PreAuthorize("hasRole('ADMIN') and hasAnyAuthority('GESTIONAR_DONANTES', 'IMPORTAR_DONANTES')")
  @PostMapping("/admin/donantes/importar")
  public String importarDonantes(@RequestParam("csv") MultipartFile archivo,
                                 RedirectAttributes redirectAttributes) {
    if (archivo == null || archivo.isEmpty()) {
      redirectAttributes.addFlashAttribute("mensajeError", "Tenés que seleccionar un archivo CSV para importar.");
      return "redirect:/admin/registrar-donante#importar-csv";
    }

    String filename = archivo.getOriginalFilename();
    if (filename == null || !filename.toLowerCase().endsWith(".csv")) {
      redirectAttributes.addFlashAttribute("mensajeError", "El archivo seleccionado debe tener extensión .csv.");
      return "redirect:/admin/registrar-donante#importar-csv";
    }

    try {
      ImportacionResponse response = importacionService.importar(archivo);
      Long importacionId = response != null ? response.id() : null;
      redirectAttributes.addFlashAttribute("mensajeExito",
          "El archivo CSV fue recibido con éxito y se está procesando en segundo plano" +
          (importacionId != null ? " (Lote de importación #" + importacionId + ")." : "."));
      return "redirect:/admin/registrar-donante";

    } catch (Exception e) {
      log.error("Error importando donantes vía CSV | mensaje={}", e.getMessage(), e);
      String mensaje = extraerMensajeError(e);
      redirectAttributes.addFlashAttribute("mensajeError", "Error al procesar la importación: " + mensaje);
      return "redirect:/admin/registrar-donante#importar-csv";
    }
  }

  private String extraerMensajeError(Exception e) {
    if (e instanceof WebClientResponseException wcre) {
      if (wcre.getStatusCode().value() == 409) {
        return "El medio de contacto o documento ya se encuentra registrado a nombre de otro donante.";
      }
      try {
        ErrorResponse err = wcre.getResponseBodyAs(ErrorResponse.class);
        if (err != null && err.message() != null && !err.message().isBlank()) {
          return err.message();
        }
      } catch (Exception ex) {
        log.trace("No se pudo deserializar ErrorResponse | mensaje={}", ex.getMessage());
      }
      if (wcre.getStatusCode().value() == 400) {
        return "Los datos ingresados no son válidos para registrar al donante. Verifique la dirección y formato de datos.";
      }
      return "Error de comunicación con el servicio de donaciones (" + wcre.getStatusCode().value() + ").";
    }
    return e.getMessage() != null ? e.getMessage() : "Ocurrió un error inesperado al registrar el donante.";
  }
}
