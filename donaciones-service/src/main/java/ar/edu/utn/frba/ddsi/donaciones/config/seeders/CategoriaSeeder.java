package ar.edu.utn.frba.ddsi.donaciones.config.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.TipoDeProducto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.UnidadDeMedida;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CategoriaSeeder implements ApplicationRunner {
  private final CategoriaRepository categoriaRepository;
  private final SubcategoriaRepository subcategoriaRepository;
  private final GeneradorIdSecuencial generadorCategorias = new GeneradorIdSecuencial();
  private final GeneradorIdSecuencial generadorSubcategorias = new GeneradorIdSecuencial();

  public CategoriaSeeder(CategoriaRepository categoriaRepository,
                         SubcategoriaRepository subcategoriaRepository) {
    this.categoriaRepository = categoriaRepository;
    this.subcategoriaRepository = subcategoriaRepository;
  }

  @Override
  public void run(ApplicationArguments args) {
    if (categoriaRepository.contarCategorias() > 0) return;
    cargarCategorias();
  }

  private void cargarCategorias() {
    crearCategoria("Lacteos", TipoDeProducto.PERECIBLE, List.of(
        new SubcategoriaData("Leche en polvo", UnidadDeMedida.KILOS),
        new SubcategoriaData("Leche larga vida", UnidadDeMedida.LITROS),
        new SubcategoriaData("Queso crema", UnidadDeMedida.KILOS),
        new SubcategoriaData("Queso fresco", UnidadDeMedida.KILOS),
        new SubcategoriaData("Dulce de leche", UnidadDeMedida.LITROS),
        new SubcategoriaData("Manteca", UnidadDeMedida.KILOS),
        new SubcategoriaData("Yogurt", UnidadDeMedida.LITROS)
    ));

    crearCategoria("Harinas", TipoDeProducto.PERECIBLE, List.of(
        new SubcategoriaData("Fideos secos", UnidadDeMedida.KILOS),
        new SubcategoriaData("Harina de trigo", UnidadDeMedida.KILOS),
        new SubcategoriaData("Harina leudante", UnidadDeMedida.KILOS),
        new SubcategoriaData("Harina de almendras", UnidadDeMedida.KILOS)
    ));

    crearCategoria("Panificados", TipoDeProducto.PERECIBLE, List.of(
        new SubcategoriaData("Pan Lactal", UnidadDeMedida.KILOS),
        new SubcategoriaData("Pan Negro", UnidadDeMedida.KILOS),
        new SubcategoriaData("Pan Integral", UnidadDeMedida.KILOS),
        new SubcategoriaData("Galletitas de Agua", UnidadDeMedida.UNIDADES)
    ));

    crearCategoria("Enlatados", TipoDeProducto.PERECIBLE, List.of(
        new SubcategoriaData("Tomate en lata", UnidadDeMedida.KILOS),
        new SubcategoriaData("Atun en Lata", UnidadDeMedida.KILOS)
    ));

    crearCategoria("Granos", TipoDeProducto.PERECIBLE, List.of(
        new SubcategoriaData("Arroz", UnidadDeMedida.KILOS),
        new SubcategoriaData("Avena", UnidadDeMedida.KILOS),
        new SubcategoriaData("Maíz", UnidadDeMedida.KILOS),
        new SubcategoriaData("Cebada", UnidadDeMedida.KILOS),
        new SubcategoriaData("Quinoa", UnidadDeMedida.KILOS)
    ));

    crearCategoria("Vestimenta", TipoDeProducto.UTILIZABLE, List.of(
        new SubcategoriaData("Remeras", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Pantalones", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Ropa infantil", UnidadDeMedida.UNIDADES)
    ));

    crearCategoria("Infusion", TipoDeProducto.PERECIBLE, List.of(
        new SubcategoriaData("Yerba mate", UnidadDeMedida.KILOS),
        new SubcategoriaData("Te Negro", UnidadDeMedida.KILOS),
        new SubcategoriaData("Té Verde", UnidadDeMedida.KILOS),
        new SubcategoriaData("Cafe Instantaneo", UnidadDeMedida.KILOS)
    ));

    crearCategoria("Calzado", TipoDeProducto.UTILIZABLE, List.of(
        new SubcategoriaData("Zapatillas Adulto", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Zapatillas Infantiles", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Botas", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Botines", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Zapatos de Vestir", UnidadDeMedida.UNIDADES)
    ));

    crearCategoria("Abrigo", TipoDeProducto.UTILIZABLE, List.of(
        new SubcategoriaData("Camperas", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Sacos", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Guantes", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Gorros", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Buzos", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Medias", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Bufandas", UnidadDeMedida.UNIDADES)
    ));
    crearCategoria("Ropa Interior", TipoDeProducto.UTILIZABLE, List.of(
        new SubcategoriaData("Ropa Interior Femenina", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Ropa Interior Masculina", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Ropa Interior Infantil", UnidadDeMedida.UNIDADES)
    ));

    crearCategoria("Mobiliario", TipoDeProducto.UTILIZABLE, List.of(
        new SubcategoriaData("Sillas", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Mesas", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Bancos", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Escritorios", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Colchones", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Frazadas", UnidadDeMedida.UNIDADES)
    ));

    crearCategoria("Higiene", TipoDeProducto.GENERICO, List.of(
        new SubcategoriaData("Jabon", UnidadDeMedida.KILOS),
        new SubcategoriaData("Shampoo", UnidadDeMedida.KILOS),
        new SubcategoriaData("Acondicionador", UnidadDeMedida.KILOS),
        new SubcategoriaData("Desodorante", UnidadDeMedida.KILOS),
        new SubcategoriaData("Papel higienico", UnidadDeMedida.KILOS),
        new SubcategoriaData("Pasta dental", UnidadDeMedida.KILOS),
        new SubcategoriaData("Pañales", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Toallas femeninas", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Toallitas húmedas", UnidadDeMedida.UNIDADES)
    ));

    crearCategoria("Limpieza", TipoDeProducto.GENERICO, List.of(
        new SubcategoriaData("Lavandina", UnidadDeMedida.KILOS),
        new SubcategoriaData("Bolsas de consorcio", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Detergente", UnidadDeMedida.KILOS),
        new SubcategoriaData("Esponja", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Desinfectante", UnidadDeMedida.KILOS)
    ));

    crearCategoria("Utiles escolares", TipoDeProducto.GENERICO, List.of(
        new SubcategoriaData("Cuadernos", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Lapices", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Mochilas", UnidadDeMedida.UNIDADES),
        new SubcategoriaData("Libros", UnidadDeMedida.UNIDADES)
    ));
  }

  private record SubcategoriaData(String nombre, UnidadDeMedida unidadDeMedida) {}

  private void crearCategoria(String nombre, TipoDeProducto tipo,
                              List<SubcategoriaData> nombreSubcategorias) {
    Categoria categoria = new Categoria(nombre, tipo);
    categoria.setId(generadorCategorias.siguiente());
    categoriaRepository.save(categoria);

    nombreSubcategorias.forEach(subcategoriaData -> {
      Subcategoria sub = new Subcategoria(subcategoriaData.nombre(), categoria, subcategoriaData.unidadDeMedida());
      subcategoriaRepository.save(sub);
    });
  }
}
