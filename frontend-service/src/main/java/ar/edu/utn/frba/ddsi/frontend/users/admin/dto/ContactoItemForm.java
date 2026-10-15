package ar.edu.utn.frba.ddsi.frontend.users.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContactoItemForm {
  private String tipo = "CORREO"; // "CORREO", "WHATSAPP", "SMS"
  private String valor = "";
  private Boolean esPreferido = false;
}
