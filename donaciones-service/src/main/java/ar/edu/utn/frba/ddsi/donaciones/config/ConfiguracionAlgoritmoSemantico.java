package ar.edu.utn.frba.ddsi.donaciones.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data //Solo para casos de debug para ver las variables sirve, sino @Setter y @Getter
public class ConfiguracionAlgoritmoSemantico {
  private Double pesoTextual;
  private Double pesoVolumen;
  private Double pesoTipo;
}
