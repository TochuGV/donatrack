package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.SubCategoria;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
public class Donacion {
  @Setter
  private Long idDonacion;

  private List<ItemBien> bienes;
  //private String descripcion;
  private SubCategoria subCategoria;
  @Setter
  private EstadoDonacion estadoDonacion;
  private Long idDonante;
  private LocalDate fechaRegistro;

  /*public Void cambiarEstado(EstadoDonacion nuevoEstado) {
    estadoDonacion = nuevoEstado;
    return null;
  }*/

  //bienes ya filtrados por subcategoria
  public Donacion(List<ItemBien> bienes, SubCategoria subCategoria, Long donante) {
    //this.idDonacion = 1;
    this.bienes = bienes;
    this.subCategoria = subCategoria;
    this.idDonante = donante;
    this.estadoDonacion = EstadoDonacion.DISPONIBLE;
    this.fechaRegistro = LocalDate.now();
  }
}