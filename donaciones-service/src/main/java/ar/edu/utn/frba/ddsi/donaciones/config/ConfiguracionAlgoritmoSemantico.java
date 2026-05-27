package ar.edu.utn.frba.ddsi.donaciones.config;

import lombok.Data;

@Data //Solo para casos de debug para ver las variables sirve, sino @Setter y @Getter
public class ConfiguracionAlgoritmoSemantico {
  private Double pesoTextual;
  private Double pesoVolumen;
  private Double pesoTipo;
}
