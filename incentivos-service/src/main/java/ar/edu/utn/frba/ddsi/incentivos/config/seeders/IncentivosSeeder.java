package ar.edu.utn.frba.ddsi.incentivos.config.seeders;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.MisionCompletada;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.RankingMensual;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.InsigniaRepository;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.MisionRepository;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.RankingRepository;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.ReglaRepository;
import ar.edu.utn.frba.ddsi.incentivos.presets.SistemaIncentivos;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

  public IncentivosSeeder(
      DonanteRepository donanteRepository,
      CategoriaRepository categoriaRepository,
      MisionRepository misionRepository,
      ReglaRepository reglaRepository,
      InsigniaRepository insigniaRepository,
      SistemaIncentivos sistemaIncentivos,
      RankingRepository rankingRepository
  ) {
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
      categoriasEnReversa.addFirst(actual);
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

    // Progresión coherente con DonacionEntidadSeeder y preparada para Flujo 8:
    // - pj1 (4 completadas -> Transformador), ph1/pj2/pj3/ph4 (3 -> Sostenedor)
    // - ph2 Lucía Fernández (2 completadas -> Colaborador, parada en DONACIONES_EXITOSAS 0/1:
    //   al confirmar la entrega de Donación #1 en Flujo 6 gana "Impacto Real" y asciende a Sostenedor en vivo).
    // - ph5 Nicolás Romero (0 completadas -> estado inicial limpio).
    record DonanteSeed(
        Long id, TipoDonante tipo, String alias, String email,
        int misionesCompletadas, int misionesMes, int misionesMesAnterior
    ) {}

    List<DonanteSeed> seeds = List.of(
        new DonanteSeed(1L, TipoDonante.JURIDICA, "Distribuidora Solidaria S.A.", "contacto@distribuidorasolidaria.com", 4, 4, 3),
        new DonanteSeed(1L, TipoDonante.HUMANA, "Juan Pérez", "juan.perez@gmail.com", 3, 3, 2),
        new DonanteSeed(2L, TipoDonante.JURIDICA, "Textiles del Sur S.R.L.", "contacto@textilesdelsur.com", 3, 3, 3),
        new DonanteSeed(3L, TipoDonante.JURIDICA, "Supermercados Norte S.A.", "contacto@superconorte.com", 3, 3, 2),
        new DonanteSeed(4L, TipoDonante.HUMANA, "Sofía Díaz", "sofia.diaz@gmail.com", 3, 3, 2),
        new DonanteSeed(2L, TipoDonante.HUMANA, "Lucía Fernández", "lucia.fernandez@gmail.com", 2, 2, 1),
        new DonanteSeed(4L, TipoDonante.JURIDICA, "Muebles La Económica S.R.L.", "contacto@lamueblera.com", 2, 2, 2),
        new DonanteSeed(3L, TipoDonante.HUMANA, "Martín Gómez", "martin.gomez@gmail.com", 1, 1, 1),
        new DonanteSeed(5L, TipoDonante.JURIDICA, "Panificadora Central S.A.", "contacto@panificadoracentral.com", 1, 1, 1),
        new DonanteSeed(5L, TipoDonante.HUMANA, "Nicolás Romero", "nicolas.romero@gmail.com", 0, 0, 0)
    );

    Map<DonanteSeed, Donante> mapaDonantes = new HashMap<>();
    for (DonanteSeed seed : seeds) {
      MedioContacto contacto = new MedioContacto(seed.email(), TipoMedioContacto.CORREO);
      Donante donante = new Donante(
          seed.id(), seed.tipo(), seed.alias(), contacto, this.sistemaIncentivos.getCategoriaInicial()
      );

      for (int step = 0; step < seed.misionesCompletadas(); step++) {
        MisionCompletada completada = donante.avanzar();
        int diasAtras = Math.max(4, (seed.misionesCompletadas() - step) * 14);
        completada.setFechaCompletada(LocalDate.now().minusDays(diasAtras));
      }

      this.donanteRepository.save(donante);
      mapaDonantes.put(seed, donante);
    }
    log.info("Donantes iniciales cargados en incentivos con progresión real | cantidad={}", mapaDonantes.size());

    // Rankings mensuales coherentes (últimos 2 meses cerrados, ordenados estrictamente por misiones DESC)
    List<DonanteSeed> ordenMesPasado = seeds.stream()
        .sorted(Comparator.comparingInt(DonanteSeed::misionesMes).reversed())
        .toList();
    List<DonanteSeed> ordenHaceDosMeses = seeds.stream()
        .sorted(Comparator.comparingInt(DonanteSeed::misionesMesAnterior).reversed())
        .toList();

    int totalMisionesMes = ordenMesPasado.stream().mapToInt(DonanteSeed::misionesMes).sum();
    int totalMisionesMesAnt = ordenHaceDosMeses.stream().mapToInt(DonanteSeed::misionesMesAnterior).sum();

    LocalDate fechaRanking = LocalDate.now().minusMonths(1).withDayOfMonth(5);
    RankingMensual rankingMensual = new RankingMensual(fechaRanking, ordenMesPasado.size(), totalMisionesMes);

    LocalDate fechaRankingAnterior = LocalDate.now().minusMonths(2).withDayOfMonth(5);
    RankingMensual rankingAnterior = new RankingMensual(fechaRankingAnterior, ordenHaceDosMeses.size(), totalMisionesMesAnt);

    for (int i = 0; i < ordenMesPasado.size(); i++) {
      DonanteSeed seed = ordenMesPasado.get(i);
      rankingMensual.agregarPosicion(new PosicionRanking(mapaDonantes.get(seed), seed.misionesMes(), i + 1, rankingMensual));
    }

    for (int i = 0; i < ordenHaceDosMeses.size(); i++) {
      DonanteSeed seed = ordenHaceDosMeses.get(i);
      rankingAnterior.agregarPosicion(new PosicionRanking(mapaDonantes.get(seed), seed.misionesMesAnterior(), i + 1, rankingAnterior));
    }

    this.rankingRepository.save(rankingMensual);
    this.rankingRepository.save(rankingAnterior);
    log.info("Rankings mensuales iniciales cargados | rankings=2 posicionesPorMes={}", seeds.size());
  }
}
