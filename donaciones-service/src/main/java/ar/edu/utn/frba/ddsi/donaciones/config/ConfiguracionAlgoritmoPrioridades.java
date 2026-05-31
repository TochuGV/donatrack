package ar.edu.utn.frba.ddsi.donaciones.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@AllArgsConstructor
@NoArgsConstructor
@Component
@Data
public class ConfiguracionAlgoritmoPrioridades {
  private Double factorSuavizado;
}
