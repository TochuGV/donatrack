package ar.edu.utn.frba.ddsi.donaciones.config.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.TipoDeProducto;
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
    crearCategoria("Alimentos", TipoDeProducto.PERECIBLE, List.of(
        "Leche", "Arroz", "Fideos secos", "Aceite vegetal",
         "Azucar"
    ));

    crearCategoria("Lacteos", TipoDeProducto.PERECIBLE, List.of(
        "Leche", "Queso Crema", "Queso", "Dulce de Leche", "Manteca", "Yogurt"
    ));

    crearCategoria("Harinas", TipoDeProducto.PERECIBLE, List.of(
        "Fideos secos", "Harina"
    ));

    crearCategoria("Panificados", TipoDeProducto.PERECIBLE, List.of(
        "Pan Lactal", "Pan Negro", "Pan Integral", "Galletitas de Agua"
    ));

    crearCategoria("Enlatados", TipoDeProducto.PERECIBLE, List.of(
        "Tomate en lata", "Atun en Lata"
    ));

    crearCategoria("Granos", TipoDeProducto.PERECIBLE, List.of(
        "Arroz"
    ));


    crearCategoria("Vestimenta", TipoDeProducto.UTILIZABLE, List.of(
        "Remeras", "Pantalones", "Ropa infantil"
    ));

    crearCategoria("Calzado", TipoDeProducto.UTILIZABLE, List.of(
        "Zapatillas Adulto", "Zapatillas Infatniles", "Botas", "Botines"
    ));

    crearCategoria("Abrigo", TipoDeProducto.UTILIZABLE, List.of(
        "Camperas", "Sacos", "Guantes", "Gorros", "Buzos", "Medias"
    ));
    crearCategoria("Ropa Interior", TipoDeProducto.UTILIZABLE, List.of(
        "Ropa Interior Femenina", "Ropa Interior Masculina", "Ropa Interior Infantil"
    ));

    crearCategoria("Mobiliario", TipoDeProducto.UTILIZABLE, List.of(
        "Sillas", "Mesas", "Bancos", "Escritorios",
        "Colchones", "Frazadas"
    ));

    crearCategoria("Higiene", TipoDeProducto.GENERICO, List.of(
        "Jabon", "Shampoo", "Papel higienico",
        "Pasta dental", "Pañales"
    ));

    crearCategoria("Utiles escolares", TipoDeProducto.GENERICO, List.of(
        "Cuadernos", "Lapices", "Mochilas", "Libros"
    ));
  }

  private void crearCategoria(String nombre, TipoDeProducto tipo,
                              List<String> nombreSubcategorias) {
    Categoria categoria = new Categoria(nombre, tipo);
    categoria.setId(generadorCategorias.siguiente());
    categoriaRepository.save(categoria);

    nombreSubcategorias.forEach(nombreSub -> {
      Subcategoria sub = new Subcategoria(nombreSub, categoria);
      sub.setId(generadorSubcategorias.siguiente());
      subcategoriaRepository.save(sub);
    });
  }
}