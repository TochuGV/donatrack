package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public class Documento {
    private TipoDocumento tipo;
    private String valor;
}
