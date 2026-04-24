package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import lombok.Getter;

import java.util.Collections;
import java.util.List;

import static ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion.ASIGNADA;
@Getter
public class Donacion {
  private long donacionID;
  private List<ItemBien> bienes;
  private String descripcion;
  private SubCategoria subCategoria;
  private EstadoDonacion estadoDonacion;
  private Long idDonante;
  private Integer cantidad;

  public Void cambiarEstado(EstadoDonacion nuevoEstado) {
    estadoDonacion = nuevoEstado;
    return null;
  }

  //bienes ya filtrados por subcategoria
  public Donacion(List<ItemBien> bienes, String descripcion, SubCategoria subCategoria, Long donante) {
    this.donacionID = 1;
    this.bienes = bienes;
    this.descripcion = descripcion;
    this.subCategoria = subCategoria;
    this.idDonante = donante;
    this.estadoDonacion = EstadoDonacion.DISPONIBLE;
    this.cantidad = bienes.stream().mapToInt(itemBien -> itemBien.getCantidad()).sum();
  }
}