package ar.edu.utn.frba.ddsi.donaciones.config;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.Algoritmo;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.AlgoritmoDeCompatibilidadSemantica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.AlgoritmoDePrioridades;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class AlgoritmoConfig {

  @Bean
  @ConfigurationProperties(prefix = "algoritmos.semantico")
  public ConfiguracionAlgoritmoSemantico configuracionSemantica() {
    return new ConfiguracionAlgoritmoSemantico();
  }

  @Bean
  @ConfigurationProperties(prefix = "algoritmos.prioridades")
  public ConfiguracionAlgoritmoPrioridades configuracionSubAtendidos() {
    return new ConfiguracionAlgoritmoPrioridades();
  }

  @Bean
  public Algoritmo algoritmoDeCompatibilidadSemantica(ConfiguracionAlgoritmoSemantico config) {
    return new AlgoritmoDeCompatibilidadSemantica(config);
  }

  @Bean
  public Algoritmo algoritmoDePrioridades(ConfiguracionAlgoritmoPrioridades config) {
    return new AlgoritmoDePrioridades(config);
  }
}
