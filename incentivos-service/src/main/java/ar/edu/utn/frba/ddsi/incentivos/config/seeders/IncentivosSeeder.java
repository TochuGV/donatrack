package ar.edu.utn.frba.ddsi.incentivos.config.seeders;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.DonanteRepository;

import ar.edu.utn.frba.ddsi.incentivos.presets.SistemaIncentivos;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1)
public class IncentivosSeeder implements ApplicationRunner {

  private final DonanteRepository repository;
  private final SistemaIncentivos sistemaIncentivos;

  public IncentivosSeeder(DonanteRepository repository, SistemaIncentivos sistemaIncentivos) {
    this.repository = repository;
    this.sistemaIncentivos = sistemaIncentivos;
  }

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    Categoria colaborador = this.sistemaIncentivos.getCategoriaInicial();
    MedioContacto contactoDonante = new MedioContacto("juan.perez@gmail.com", TipoMedioContacto.CORREO);
    String alias = "JuanPerez";
    Donante donanteNuevo = new Donante(1L, TipoDonante.HUMANA, alias, contactoDonante, colaborador);
    this.repository.save(donanteNuevo);

    System.out.println(" Seeder Incentivos: Donante inicializado y sincronizado con ID 1 (JuanPerez).");
  }
}