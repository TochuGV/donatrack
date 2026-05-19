package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Documento {
    private TipoDocumento tipo;
    private String valor; // TODO: Podría ser 'Integer'?
}
