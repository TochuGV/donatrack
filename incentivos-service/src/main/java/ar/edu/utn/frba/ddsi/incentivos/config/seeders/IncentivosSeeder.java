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

    record DonanteSeed(Long id, TipoDonante tipo, String alias, String email, int misionesMes, int misionesMesAnterior) {}
    List<DonanteSeed> seeds = List.of(
        new DonanteSeed(1L, TipoDonante.HUMANA, "Juan Pérez", "juan.perez@gmail.com", 25, 18),
        new DonanteSeed(2L, TipoDonante.JURIDICA, "Supermercado Don José S.A.", "contacto@donjose.com.ar", 21, 22),
        new DonanteSeed(3L, TipoDonante.HUMANA, "María González", "maria.gonzalez@gmail.com", 18, 14),
        new DonanteSeed(4L, TipoDonante.JURIDICA, "Distribuidora Central S.R.L.", "info@distcentral.com", 15, 10),
        new DonanteSeed(5L, TipoDonante.HUMANA, "Carlos Rodríguez", "carlos.rodriguez@outlook.com", 12, 11),
        new DonanteSeed(6L, TipoDonante.HUMANA, "Lucía Fernández", "lucia.f@gmail.com", 10, 8),
        new DonanteSeed(7L, TipoDonante.JURIDICA, "Banco de Alimentos Norte", "donaciones@banconorte.org", 9, 12),
        new DonanteSeed(8L, TipoDonante.HUMANA, "Martín Pérez", "martin.perez@gmail.com", 8, 9),
        new DonanteSeed(9L, TipoDonante.HUMANA, "Sofía Martínez", "sofia.m@gmail.com", 7, 5),
        new DonanteSeed(10L, TipoDonante.JURIDICA, "Logística Integral S.A.", "contacto@logintegral.com", 6, 7),
        new DonanteSeed(11L, TipoDonante.HUMANA, "Diego López", "diego.lopez@gmail.com", 5, 4),
        new DonanteSeed(12L, TipoDonante.HUMANA, "Valentina Rossi", "v.rossi@gmail.com", 4, 3),
        new DonanteSeed(13L, TipoDonante.JURIDICA, "Fundación Solidaria", "info@fundacionsolidaria.org", 3, 2),
        new DonanteSeed(14L, TipoDonante.HUMANA, "Joaquín Gómez", "joaquin.gomez@gmail.com", 2, 1),
        new DonanteSeed(15L, TipoDonante.HUMANA, "Mateo Díaz", "mateo.diaz@gmail.com", 1, 1)
    );

    List<Donante> donantesPersistidos = new ArrayList<>();
    for (DonanteSeed seed : seeds) {
      MedioContacto contacto = new MedioContacto(seed.email(), TipoMedioContacto.CORREO);
      Donante donante = new Donante(seed.id(), seed.tipo(), seed.alias(), contacto, this.sistemaIncentivos.getCategoriaInicial());
      this.donanteRepository.save(donante);
      donantesPersistidos.add(donante);
    }
    log.info("Seeder Incentivos: 15 donantes inicializados con éxito.");

    int totalMisionesMes = seeds.stream().mapToInt(DonanteSeed::misionesMes).sum();
    int totalMisionesMesAnt = seeds.stream().mapToInt(DonanteSeed::misionesMesAnterior).sum();

    LocalDate fechaRanking = LocalDate.now().minusMonths(1).withDayOfMonth(5);
    RankingMensual rankingMensual = new RankingMensual(fechaRanking, seeds.size(), totalMisionesMes);
    LocalDate fechaRankingAnterior = LocalDate.now().minusMonths(2).withDayOfMonth(5);
    RankingMensual rankingAnterior = new RankingMensual(fechaRankingAnterior, seeds.size(), totalMisionesMesAnt);

    for (int i = 0; i < seeds.size(); i++) {
      Donante donante = donantesPersistidos.get(i);
      DonanteSeed seed = seeds.get(i);

      PosicionRanking posActual = new PosicionRanking(donante, seed.misionesMes(), i + 1, rankingMensual);
      rankingMensual.agregarPosicion(posActual);

      PosicionRanking posAnterior = new PosicionRanking(donante, seed.misionesMesAnterior(), i + 1, rankingAnterior);
      rankingAnterior.agregarPosicion(posAnterior);
    }

    this.rankingRepository.save(rankingMensual);
    this.rankingRepository.save(rankingAnterior);
    log.info("Seeder Incentivos: Rankings mensuales (15 posiciones por mes, habilitando paginación) creados con éxito.");
  }
  
}