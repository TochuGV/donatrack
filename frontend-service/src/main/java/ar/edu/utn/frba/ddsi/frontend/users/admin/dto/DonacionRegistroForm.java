package ar.edu.utn.frba.ddsi.frontend.users.admin.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DonacionRegistroForm {

  private String descripcionLote;

  private String tipoDonante; // "HUMANA" o "JURIDICA"

  @NotNull(message = "Debe seleccionar un donante")
  private Long idDonante;

  @NotEmpty(message = "Debe cargar al menos un bien en la donación")
  @Valid
  private List<ItemBienForm> bienes = new ArrayList<>();
}
