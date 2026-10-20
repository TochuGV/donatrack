package ar.edu.utn.frba.ddsi.donaciones.config.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.TipoDeProducto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.SubcategoriaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(1)
@Slf4j
public class CategoriaSeeder implements ApplicationRunner {
  private final CategoriaRepository categoriaRepository;
  private final SubcategoriaRepository subcategoriaRepository;

  public CategoriaSeeder(CategoriaRepository categoriaRepository,
                         SubcategoriaRepository subcategoriaRepository) {
    this.categoriaRepository = categoriaRepository;
    this.subcategoriaRepository = subcategoriaRepository;
  }

  @Override
  public void run(ApplicationArguments args) {
    long cantCategorias = categoriaRepository.count();
    long cantSubcategorias = subcategoriaRepository.count();

    log.info("Estado inicial BD -> Categorías: {}, Subcategorías: {}", cantCategorias, cantSubcategorias);

    if (cantCategorias == 0) {
      // Si no hay categorías, pero quedaron subcategorías "fantasmas" de una corrida anterior, las limpiamos primero
      log.info("HAY 0 CATEGORIAS : " + cantCategorias);
      if (cantSubcategorias > 0) {
        log.warn("Se detectaron {} subcategorías huérfanas. Limpiando la tabla...", cantSubcategorias);
        subcategoriaRepository.deleteAll();
      }
      // Ahora sí, con ambas tablas limpias, insertamos
      log.info("CARGANDO CATEGORIAS");
      cargarCategorias();
      log.info("Seeder: Categorías y Subcategorías cargadas con éxito.");

    } else {
      log.info("Seeder: Las categorías ya existen. Se omite la carga.");
    }
  }


  private void cargarCategorias() {
    crearCategoria("Lacteos", TipoDeProducto.PERECIBLE, List.of(
        new SubcategoriaData("Leche en polvo", Unidad.LITROS),
        new SubcategoriaData("Leche larga vida", Unidad.LITROS),
        new SubcategoriaData("Queso crema", Unidad.KILOGRAMOS),
        new SubcategoriaData("Queso fresco", Unidad.KILOGRAMOS),
        new SubcategoriaData("Dulce de leche", Unidad.LITROS),
        new SubcategoriaData("Manteca", Unidad.KILOGRAMOS),
        new SubcategoriaData("Yogurt", Unidad.LITROS)
    ));

    crearCategoria("Harinas", TipoDeProducto.PERECIBLE, List.of(
        new SubcategoriaData("Fideos secos", Unidad.KILOGRAMOS),
        new SubcategoriaData("Harina de trigo", Unidad.KILOGRAMOS),
        new SubcategoriaData("Harina leudante", Unidad.KILOGRAMOS),
        new SubcategoriaData("Harina de almendras", Unidad.KILOGRAMOS)
    ));

    crearCategoria("Panificados", TipoDeProducto.PERECIBLE, List.of(
        new SubcategoriaData("Pan Lactal", Unidad.KILOGRAMOS),
        new SubcategoriaData("Pan Negro", Unidad.KILOGRAMOS),
        new SubcategoriaData("Pan Integral", Unidad.KILOGRAMOS),
        new SubcategoriaData("Galletitas de Agua", Unidad.KILOGRAMOS)
    ));

    crearCategoria("Enlatados", TipoDeProducto.PERECIBLE, List.of(
        new SubcategoriaData("Tomate en lata", Unidad.KILOGRAMOS),
        new SubcategoriaData("Atun en Lata", Unidad.KILOGRAMOS)
    ));

    crearCategoria("Granos", TipoDeProducto.PERECIBLE, List.of(
        new SubcategoriaData("Arroz", Unidad.KILOGRAMOS),
        new SubcategoriaData("Avena", Unidad.KILOGRAMOS),
        new SubcategoriaData("Maíz", Unidad.KILOGRAMOS),
        new SubcategoriaData("Cebada", Unidad.KILOGRAMOS),
        new SubcategoriaData("Quinoa", Unidad.KILOGRAMOS)
    ));

    crearCategoria("Vestimenta", TipoDeProducto.UTILIZABLE, List.of(
        new SubcategoriaData("Remeras", Unidad.KILOGRAMOS),
        new SubcategoriaData("Pantalones", Unidad.KILOGRAMOS),
        new SubcategoriaData("Ropa infantil", Unidad.KILOGRAMOS)
    ));

    crearCategoria("Infusion", TipoDeProducto.PERECIBLE, List.of(
        new SubcategoriaData("Yerba mate", Unidad.KILOGRAMOS),
        new SubcategoriaData("Te Negro", Unidad.KILOGRAMOS),
        new SubcategoriaData("Té Verde", Unidad.KILOGRAMOS),
        new SubcategoriaData("Cafe Instantaneo", Unidad.KILOGRAMOS)
    ));

    crearCategoria("Calzado", TipoDeProducto.UTILIZABLE, List.of(
        new SubcategoriaData("Zapatillas Adulto", Unidad.KILOGRAMOS),
        new SubcategoriaData("Zapatillas Infantiles", Unidad.KILOGRAMOS),
        new SubcategoriaData("Botas", Unidad.KILOGRAMOS),
        new SubcategoriaData("Botines", Unidad.KILOGRAMOS),
        new SubcategoriaData("Zapatos de Vestir", Unidad.KILOGRAMOS)
    ));

    crearCategoria("Abrigo", TipoDeProducto.UTILIZABLE, List.of(
        new SubcategoriaData("Camperas", Unidad.KILOGRAMOS),
        new SubcategoriaData("Sacos", Unidad.KILOGRAMOS),
        new SubcategoriaData("Guantes", Unidad.KILOGRAMOS),
        new SubcategoriaData("Gorros", Unidad.KILOGRAMOS),
        new SubcategoriaData("Buzos", Unidad.KILOGRAMOS),
        new SubcategoriaData("Medias", Unidad.KILOGRAMOS),
        new SubcategoriaData("Bufandas", Unidad.KILOGRAMOS)
    ));
    crearCategoria("Ropa Interior", TipoDeProducto.UTILIZABLE, List.of(
        new SubcategoriaData("Ropa Interior Femenina", Unidad.KILOGRAMOS),
        new SubcategoriaData("Ropa Interior Masculina", Unidad.KILOGRAMOS),
        new SubcategoriaData("Ropa Interior Infantil", Unidad.KILOGRAMOS)
    ));

    crearCategoria("Mobiliario", TipoDeProducto.UTILIZABLE, List.of(
        new SubcategoriaData("Sillas", Unidad.KILOGRAMOS),
        new SubcategoriaData("Mesas", Unidad.KILOGRAMOS),
        new SubcategoriaData("Bancos", Unidad.KILOGRAMOS),
        new SubcategoriaData("Escritorios", Unidad.KILOGRAMOS),
        new SubcategoriaData("Colchones", Unidad.KILOGRAMOS),
        new SubcategoriaData("Frazadas", Unidad.KILOGRAMOS)
    ));

    crearCategoria("Higiene", TipoDeProducto.GENERICO, List.of(
        new SubcategoriaData("Jabon", Unidad.KILOGRAMOS),
        new SubcategoriaData("Shampoo", Unidad.KILOGRAMOS),
        new SubcategoriaData("Acondicionador", Unidad.KILOGRAMOS),
        new SubcategoriaData("Desodorante", Unidad.KILOGRAMOS),
        new SubcategoriaData("Papel higienico", Unidad.KILOGRAMOS),
        new SubcategoriaData("Pasta dental", Unidad.KILOGRAMOS),
        new SubcategoriaData("Pañales", Unidad.KILOGRAMOS),
        new SubcategoriaData("Toallas femeninas", Unidad.KILOGRAMOS),
        new SubcategoriaData("Toallitas húmedas", Unidad.KILOGRAMOS)
    ));

    crearCategoria("Limpieza", TipoDeProducto.GENERICO, List.of(
        new SubcategoriaData("Lavandina", Unidad.KILOGRAMOS),
        new SubcategoriaData("Bolsas de consorcio", Unidad.KILOGRAMOS),
        new SubcategoriaData("Detergente", Unidad.KILOGRAMOS),
        new SubcategoriaData("Esponja", Unidad.KILOGRAMOS),
        new SubcategoriaData("Desinfectante", Unidad.KILOGRAMOS)
    ));

    crearCategoria("Utiles escolares", TipoDeProducto.GENERICO, List.of(
        new SubcategoriaData("Cuadernos", Unidad.KILOGRAMOS),
        new SubcategoriaData("Lapices", Unidad.KILOGRAMOS),
        new SubcategoriaData("Mochilas", Unidad.KILOGRAMOS),
        new SubcategoriaData("Libros", Unidad.KILOGRAMOS)
    ));
  }

  private record SubcategoriaData(String nombre, Unidad unidadDeMedida) {
  }

  private void crearCategoria(String nombre, TipoDeProducto tipo,
                              List<SubcategoriaData> nombreSubcategorias) {

    // 1. Instanciamos la categoría

    Categoria categoria = new Categoria(nombre, tipo);
    log.info("CREANDO CATEGORIA!!!!!!!: " + categoria);
    // 2. La guardamos (Hibernate le asignará el ID autoincremental automáticamente en MySQL)
    categoriaRepository.save(categoria);
    log.info("SE GUARDO " + categoria);
    // 3. Iteramos y guardamos las subcategorías vinculadas a esa categoría ya persistida
    nombreSubcategorias.forEach(subcategoriaData -> {
      Subcategoria sub = new Subcategoria(subcategoriaData.nombre(), categoria, subcategoriaData.unidadDeMedida());
      subcategoriaRepository.save(sub);
    });
  }
}