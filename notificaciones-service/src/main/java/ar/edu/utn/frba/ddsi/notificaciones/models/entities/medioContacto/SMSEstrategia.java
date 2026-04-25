package ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto;

public class SMSEstrategia implements MedioContactoEstrategia{
  @Override
  public void contactar(String destino, String mensaje){
    System.out.println("Simulando envío de SMS a " + destino + ": " + mensaje);
  }
}
