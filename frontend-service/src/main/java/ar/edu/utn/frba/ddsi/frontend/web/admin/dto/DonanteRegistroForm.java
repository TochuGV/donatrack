package ar.edu.utn.frba.ddsi.frontend.web.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DonanteRegistroForm {

  private Long donanteId;
  private String tipoDonante = "HUMANA"; // "HUMANA" o "JURIDICA"

  // Persona Humana
  private String nombre;
  private String apellido;
  private String tipoDocumento = "DNI";
  private String numeroDocumento;
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate fechaNacimiento;
  private String genero = "FEMENINO"; // "FEMENINO", "MASCULINO", "OTRO"

  // Persona Jurídica
  private String razonSocial;
  private String tipoDocumentoJuridica = "CUIT";
  private String numeroDocumentoJuridica;
  private String tipoOrganizacion = "EMPRESA"; // "EMPRESA", "ONG", "GUBERNAMENTAL", "INSTITUCION", "OTRO"
  private String rubroNombre;
  private String rubroDescripcion;
  private List<RepresentanteItemForm> representantes = new ArrayList<>();

  // Dirección común (Requerido por backend DireccionDTO)
  private String calle;
  private Integer altura;
  private String ciudad;
  private String provincia = "Buenos Aires";
  private String pais = "Argentina";

  // Medios de contacto
  private List<ContactoItemForm> contactos = new ArrayList<>();

  // Términos y condiciones
  private Boolean aceptoTerminos = false;

  // Parámetro opcional para redirección de retorno al flujo llamador (ej: /admin/registrar-donacion)
  private String returnUrl;
}
