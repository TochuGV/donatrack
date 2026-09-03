package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@DiscriminatorValue("COMPLETITUD")
public class ReglaCompletitud extends Regla {
  @OneToMany(mappedBy = "regla", cascade = CascadeType.ALL)
  private Set<CategoriaDonada> categoriasDonadas = new HashSet<>();

  @Override
  public Integer procesar(Donacion donacion, Integer progresoActual) {
    //if (donacion.getCategoria() != null && !categoriasDonadas.contains(donacion.getCategoria())) {
      //categoriasDonadas.add(donacion.getCategoria());
    String categoria = donacion.getCategoria();
    boolean yaDonada = categoriasDonadas.stream()
            .anyMatch(c -> c.getCategoriaDonada().equals(categoria));
    if (categoria != null && !yaDonada) {
      categoriasDonadas.add(new CategoriaDonada(categoria, this));
      return progresoActual + 1;
    }
    return progresoActual;
  }
}