package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import java.util.List;

import static ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion.ASIGNADA;

public class Donacion {
  private List<ItemBien> bienes;
  private String descripcion;
  private SubCategoria subCategoria;
  private EstadoDonacion estadoDonacion;

  public Void cambiarEstado(EstadoDonacion nuevoEstado){
    estadoDonacion = nuevoEstado;
  }

  /*public Void asignarA (EntidadBeneficiaria entidadBeneficiaria) {
    entidadBeneficiaria.recibirDonacion(this);
    cambiarEstado(ASIGNADA);
  }*/
}
