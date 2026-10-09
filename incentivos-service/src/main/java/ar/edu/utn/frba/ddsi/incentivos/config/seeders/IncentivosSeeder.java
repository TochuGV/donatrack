package ar.edu.utn.frba.ddsi.incentivos.config.seeders;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.RankingMensual;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.*;

import ar.edu.utn.frba.ddsi.incentivos.presets.SistemaIncentivos;
import ar.edu.utn.frba.ddsi.incentivos.services.impl.DonacionServiceImpl;
import ch.qos.logback.classic.Logger;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(1)
public class IncentivosSeeder implements ApplicationRunner {

  private final DonanteRepository donanteRepository;
  private final CategoriaRepository categoriaRepository;
  private final MisionRepository misionRepository;
  private final ReglaRepository reglaRepository;
  private final InsigniaRepository insigniaRepository;
  private final SistemaIncentivos sistemaIncentivos;
  private final RankingRepository rankingRepository;
  private static final Logger log = (Logger) LoggerFactory.getLogger(IncentivosSeeder.class);

  public IncentivosSeeder(DonanteRepository donanteRepository, CategoriaRepository categoriaRepository, MisionRepository misionRepository, ReglaRepository reglaRepository, InsigniaRepository insigniaRepository, SistemaIncentivos sistemaIncentivos, RankingRepository rankingRepository) {
    this.donanteRepository = donanteRepository;
    this.categoriaRepository = categoriaRepository;
    this.misionRepository = misionRepository;
    this.reglaRepository = reglaRepository;
    this.insigniaRepository = insigniaRepository;
    this.sistemaIncentivos = sistemaIncentivos;
    this.rankingRepository = rankingRepository;
  }

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    Categoria actual = this.sistemaIncentivos.getCategoriaInicial();

    List<Categoria> categoriasEnReversa = new ArrayList<>();
    while (actual != null) {
      categoriasEnReversa.addFirst(actual); // Invierte el orden
      actual = actual.getSiguienteCategoria();
    }

    for (Categoria categoria : categoriasEnReversa) {
      if (categoria.obtenerMisiones() != null) {
        for (Mision mision : categoria.obtenerMisiones()) {
          if (mision.getRegla() != null) {
            this.reglaRepository.save(mision.getRegla());
          }
          if (mision.getInsignia() != null) {
            this.insigniaRepository.save(mision.getInsignia());
          }
          this.misionRepository.save(mision);
        }
      }
      this.categoriaRepository.save(categoria);
    }

    MedioContacto contactoDonante = new MedioContacto("juan.perez@gmail.com", TipoMedioContacto.CORREO);
    String alias = "JuanPerez";
    Donante donanteNuevo = new Donante(1L, TipoDonante.HUMANA, alias, contactoDonante, this.sistemaIncentivos.getCategoriaInicial());
    MedioContacto contactoDonante2 = new MedioContacto("martin.perez@gmail.com", TipoMedioContacto.CORREO);
    String alias2 = "MartinPerez";
    Donante donanteNuevo2 = new Donante(2L, TipoDonante.HUMANA, alias2, contactoDonante2, this.sistemaIncentivos.getCategoriaInicial());
    this.donanteRepository.save(donanteNuevo);
    this.donanteRepository.save(donanteNuevo2);
    log.info("Seeder Incentivos: Donante inicializado y sincronizado con ID 1 (JuanPerez).");

    LocalDate fechaRanking = LocalDate.now().minusMonths(1).withDayOfMonth(5);
    RankingMensual rankingMensual = new RankingMensual(fechaRanking);
    LocalDate fechaRankingAnterior = LocalDate.now().minusMonths(2).withDayOfMonth(5);
    RankingMensual rankingAnterior  = new RankingMensual(fechaRankingAnterior);

    PosicionRanking posicionJuan = new PosicionRanking(donanteNuevo, 5, 1, rankingMensual);
    PosicionRanking posicionJuanAnterior =  new PosicionRanking(donanteNuevo, 2, 2, rankingAnterior);
    PosicionRanking posicionMartin = new PosicionRanking(donanteNuevo2, 3, 2, rankingMensual);
    PosicionRanking posicionMartinAnterior =  new PosicionRanking(donanteNuevo2, 4, 1, rankingAnterior);

    rankingMensual.agregarPosicion(posicionJuan);
    rankingAnterior.agregarPosicion(posicionJuanAnterior);

    rankingMensual.agregarPosicion(posicionJuan);
    rankingMensual.agregarPosicion(posicionMartin);
    rankingAnterior.agregarPosicion(posicionMartinAnterior);
    rankingAnterior.agregarPosicion(posicionJuanAnterior);

    this.rankingRepository.save(rankingMensual);
    this.rankingRepository.save(rankingAnterior);
    log.info("Seeder Incentivos: Rankings de mock creados con éxito.");
  }
  
}