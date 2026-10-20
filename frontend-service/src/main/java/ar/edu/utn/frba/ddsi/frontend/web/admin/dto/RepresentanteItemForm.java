package ar.edu.utn.frba.ddsi.frontend.web.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RepresentanteItemForm {
  private String nombre = "";
  private String apellido = "";
  private String tipoContacto = "CORREO"; // "CORREO", "WHATSAPP", "SMS"
  private String valorContacto = "";
}
