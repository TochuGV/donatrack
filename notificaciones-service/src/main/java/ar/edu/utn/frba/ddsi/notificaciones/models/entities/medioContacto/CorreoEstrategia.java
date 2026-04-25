package ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto;

public class CorreoEstrategia implements MedioContactoEstrategia{
  @Override
  public void contactar(String destino, String mensaje){
    System.out.println("Simulando envío de EMAIL a " + destino + ": " + mensaje);
  }
}
