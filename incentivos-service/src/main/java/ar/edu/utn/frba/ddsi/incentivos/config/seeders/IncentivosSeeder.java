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
import java.time.LocalDate;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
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
  public void run(@NonNull ApplicationArguments args) {
    if (this.donanteRepository.count() > 0 || this.categoriaRepository.count() > 0) {
      log.info("Carga inicial de incentivos omitida | motivo=ya_existen");
      return;
    }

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
        new DonanteSeed(1L, TipoDonante.HUMANA, "Juan Perez", "juan.perez@gmail.com", 25, 18),
        new DonanteSeed(1L, TipoDonante.JURIDICA, "Distribuidora Solidaria S.A.", "contacto@distribuidorasolidaria.com", 21, 22),
        new DonanteSeed(2L, TipoDonante.HUMANA, "Lucía Fernández", "lucia.fernandez@gmail.com", 18, 14),
        new DonanteSeed(2L, TipoDonante.JURIDICA, "Textiles del Sur S.R.L.", "contacto@textilesdelsur.com", 15, 10),
        new DonanteSeed(3L, TipoDonante.HUMANA, "Martín Gómez", "martin.gomez@gmail.com", 12, 11),
        new DonanteSeed(3L, TipoDonante.JURIDICA, "Supermercados Norte S.A.", "contacto@superconorte.com", 10, 8),
        new DonanteSeed(4L, TipoDonante.HUMANA, "Sofía Díaz", "sofia.diaz@gmail.com", 9, 12),
        new DonanteSeed(4L, TipoDonante.JURIDICA, "Muebles La Económica S.R.L.", "contacto@lamueblera.com", 8, 9),
        new DonanteSeed(5L, TipoDonante.HUMANA, "Nicolás Romero", "nicolas.romero@gmail.com", 6, 7),
        new DonanteSeed(5L, TipoDonante.JURIDICA, "Panificadora Central S.A.", "contacto@panificadoracentral.com", 4, 3)
    );

    List<Donante> donantesPersistidos = new ArrayList<>();
    for (DonanteSeed seed : seeds) {
      MedioContacto contacto = new MedioContacto(seed.email(), TipoMedioContacto.CORREO);
      Donante donante = new Donante(seed.id(), seed.tipo(), seed.alias(), contacto, this.sistemaIncentivos.getCategoriaInicial());
      this.donanteRepository.save(donante);
      donantesPersistidos.add(donante);
    }
    log.info("Donantes iniciales cargados en incentivos | cantidad={}", donantesPersistidos.size());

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
    log.info("Rankings mensuales iniciales cargados | rankings=2 posicionesPorMes={}", seeds.size());
  }
}
