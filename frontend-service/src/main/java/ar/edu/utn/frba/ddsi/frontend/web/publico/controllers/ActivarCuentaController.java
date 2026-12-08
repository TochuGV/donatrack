package ar.edu.utn.frba.ddsi.frontend.web.publico.controllers;

import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioCreateResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante.DonanteActivacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.ContactoItemForm;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.DonanteRegistroForm;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.RepresentanteItemForm;
import ar.edu.utn.frba.ddsi.frontend.web.publico.services.ActivarCuentaService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Objects;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/activar-cuenta")
public class ActivarCuentaController {

  private final ActivarCuentaService activacionService;
  private final AuthenticationManager authenticationManager;

  @GetMapping
  public String mostrarPasoUno(
      @RequestParam(name = "tipo", required = false, defaultValue = "HUMANA") String tipo,
      @RequestParam(name = "contacto", required = false) String contacto,
      Model model
  ) {
    model.addAttribute("paso", 1);
    model.addAttribute("tipo", tipo);
    model.addAttribute("contacto", contacto != null ? contacto : "");
    return "activar-cuenta";
  }

  @GetMapping("/completar")
  public String redirigirAInicio() {
    return "redirect:/activar-cuenta";
  }

  @PostMapping("/buscar")
  public String procesarBusqueda(
      @RequestParam(name = "tipo", defaultValue = "HUMANA") String tipo,
      @RequestParam(name = "contacto", required = false) String contacto,
      Model model
  ) {
    model.addAttribute("paso", 1);
    model.addAttribute("tipo", tipo);
    model.addAttribute("contacto", contacto != null ? contacto : "");

    String tipoNormalizado = tipo != null ? tipo.trim().toUpperCase() : "HUMANA";
    String contactoLimpio = contacto != null ? contacto.trim() : "";

    if (contactoLimpio.isBlank()) {
      model.addAttribute("mensajeError", "Debe ingresar su correo electrónico o número de teléfono registrado.");
      return "activar-cuenta";
    }

    log.info("Buscando donante para activación de cuenta | tipo={}", tipoNormalizado);
    DonanteActivacionResponse response = "JURIDICA".equalsIgnoreCase(tipoNormalizado)
        ? this.activacionService.buscarJuridicoParaActivacion(contactoLimpio)
        : this.activacionService.buscarHumanoParaActivacion(contactoLimpio);

    // Caso 1: No encontrado
    if (!response.encontrado()) {
      model.addAttribute("mensajeError", "No te encuentras registrado en el sistema. Por favor acércate con un administrador del sistema para registrarte.");
      return "activar-cuenta";
    }

    // Caso 2: Encontrado pero ya posee usuario
    if (response.tieneUsuario()) {
      model.addAttribute("mensajeAviso", "Ya posees un usuario en el sistema. Por favor revisa tu casilla de correo electrónico para encontrar las credenciales de cuando fuiste registrado o contáctate con alguien de la organización.");
      return "activar-cuenta";
    }

    // Caso 3: Encontrado sin usuario -> Pasar al paso 2
    DonanteRegistroForm form = new DonanteRegistroForm();
    form.setDonanteId(response.donanteId());
    String tipoDonante = response.tipo() != null ? response.tipo().trim().toUpperCase() : tipoNormalizado;
    form.setTipoDonante(tipoDonante);

    log.info("Donante encontrado para activación de cuenta | donanteId={} tipo={}", response.donanteId(), tipoDonante);

    if ("HUMANA".equalsIgnoreCase(tipoDonante)) {
      form.setNombre(response.nombre());
      form.setApellido(response.apellido());
      form.setTipoDocumento(response.tipoDocumento() != null ? response.tipoDocumento() : "DNI");
      form.setNumeroDocumento(response.numeroDocumento());
    } else {
      form.setRazonSocial(response.razonSocial());
      form.setTipoDocumentoJuridica(response.tipoDocumento() != null ? response.tipoDocumento() : "CUIT");
      form.setNumeroDocumentoJuridica(response.numeroDocumento());
      if (form.getRepresentantes().isEmpty()) {
        form.getRepresentantes().add(new RepresentanteItemForm("", "", "CORREO", ""));
      }
    }

    form.getContactos().clear();
    boolean esHumano = "HUMANA".equalsIgnoreCase(tipoDonante);
    if (response.mediosContacto() != null && !response.mediosContacto().isEmpty()) {
      boolean hasPreferido = false;
      for (MedioContactoHumanoDTO m : response.mediosContacto()) {
        boolean pref = esHumano && m.esPreferido();
        if (pref) hasPreferido = true;
        form.getContactos().add(new ContactoItemForm(m.tipo(), m.valor(), pref));
      }
      if (esHumano && !hasPreferido && !form.getContactos().isEmpty()) {
        form.getContactos().get(0).setEsPreferido(true);
      }
    } else {
      String tipoC = contactoLimpio.contains("@") ? "CORREO" : "SMS";
      form.getContactos().add(new ContactoItemForm(tipoC, contactoLimpio, esHumano));
    }

    model.addAttribute("paso", 2);
    model.addAttribute("donanteForm", form);
    return "activar-cuenta";
  }

  @PostMapping("/completar")
  public String completarActivacion(
      @ModelAttribute("donanteForm") DonanteRegistroForm form,
      BindingResult bindingResult,
      HttpServletRequest request,
      Model model
  ) {
    validarFormularioActivacion(form, bindingResult);

    if (bindingResult.hasErrors()) {
      List<String> errores = bindingResult.getAllErrors().stream()
          .map(DefaultMessageSourceResolvable::getDefaultMessage)
          .filter(Objects::nonNull)
          .filter(s -> !s.isBlank())
          .distinct()
          .toList();
      model.addAttribute("paso", 2);
      model.addAttribute("donanteForm", form);
      model.addAttribute("erroresValidacion", errores);
      return "activar-cuenta";
    }

    try {
      if (form.getDonanteId() == null) {
        throw new IllegalStateException("El identificador del donante no fue proporcionado. Por favor inicie nuevamente la activación.");
      }

      UsuarioCreateResponse usuario;
      boolean isJuridica = "JURIDICA".equalsIgnoreCase(form.getTipoDonante());

      if (isJuridica) {
        usuario = this.activacionService.activarDonanteJuridico(form.getDonanteId(), form);
      } else {
        usuario = this.activacionService.activarDonanteHumano(form.getDonanteId(), form);
      }

      log.info("Activación de cuenta completada (autenticando usuario) | donanteId={} username={}",
          form.getDonanteId(), usuario.nombre());

      // Autenticar al usuario automáticamente
      UsernamePasswordAuthenticationToken authToken =
          new UsernamePasswordAuthenticationToken(usuario.nombre(), usuario.contrasenia());
      Authentication authentication = this.authenticationManager.authenticate(authToken);
      SecurityContextHolder.getContext().setAuthentication(authentication);

      request.getSession().setAttribute(
          HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
          SecurityContextHolder.getContext()
      );

      return "redirect:/donantes/dashboard";

    } catch (IllegalStateException | IllegalArgumentException e) {
      log.error("Error procesando activación de cuenta | donanteId={} mensaje={}",
          form.getDonanteId(), e.getMessage(), e);
      model.addAttribute("paso", 2);
      model.addAttribute("donanteForm", form);
      model.addAttribute("mensajeError", e.getMessage());
      return "activar-cuenta";
    } catch (Exception e) {
      log.error("Error inesperado procesando activación de cuenta | donanteId={} mensaje={}",
          form.getDonanteId(), e.getMessage(), e);
      model.addAttribute("paso", 2);
      model.addAttribute("donanteForm", form);
      model.addAttribute("mensajeError", "Ocurrió un error inesperado al activar tu cuenta. Por favor, intentá nuevamente en unos minutos.");
      return "activar-cuenta";
    }
  }

  private void validarFormularioActivacion(DonanteRegistroForm form, BindingResult bindingResult) {
    if (form.getCalle() == null || form.getCalle().isBlank()) {
      bindingResult.rejectValue("calle", "error.calle", "La calle de la dirección es obligatoria.");
    }
    if (form.getAltura() == null || form.getAltura() <= 0) {
      bindingResult.rejectValue("altura", "error.altura", "La altura de la dirección debe ser un número positivo.");
    }
    if (form.getCiudad() == null || form.getCiudad().isBlank()) {
      bindingResult.rejectValue("ciudad", "error.ciudad", "La ciudad o localidad es obligatoria.");
    }
    if (form.getProvincia() == null || form.getProvincia().isBlank()) {
      bindingResult.rejectValue("provincia", "error.provincia", "La provincia es obligatoria.");
    }

    if (!Boolean.TRUE.equals(form.getAceptoTerminos())) {
      bindingResult.rejectValue("aceptoTerminos", "error.terminos", "Debes aceptar los términos y condiciones de participación.");
    }

    boolean hasContactoValido = form.getContactos() != null && form.getContactos().stream()
        .anyMatch(c -> c.getValor() != null && !c.getValor().isBlank());

    if ("JURIDICA".equalsIgnoreCase(form.getTipoDonante())) {
      if (form.getRubroNombre() == null || form.getRubroNombre().isBlank()) {
        bindingResult.rejectValue("rubroNombre", "error.rubroNombre", "El rubro principal de la organización es obligatorio.");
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
      }
    } else {
      if (form.getGenero() == null || form.getGenero().isBlank()) {
        bindingResult.rejectValue("genero", "error.genero", "El género es obligatorio.");
      }
      if (!hasContactoValido) {
        bindingResult.rejectValue("contactos", "error.contactos", "Debe registrar al menos un medio de contacto.");
      }
    }
  }
}
