package ar.edu.utn.frba.ddsi.donaciones.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@AllArgsConstructor
@NoArgsConstructor
@Component
@Data //Solo para casos de debug para ver las variables sirve, sino @Setter y @Getter
public class ConfiguracionAlgoritmoSemantico {
  private Double pesoTextual;
  private Double pesoVolumen;
  private Double pesoTipo;
}
