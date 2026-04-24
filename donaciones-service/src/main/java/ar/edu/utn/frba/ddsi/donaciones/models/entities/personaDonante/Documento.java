package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter // quiza?
@Setter // quiza?
@NoArgsConstructor
@AllArgsConstructor
public class Documento {
    private TipoDocumento tipoDocumento;
    private String valor;
}
