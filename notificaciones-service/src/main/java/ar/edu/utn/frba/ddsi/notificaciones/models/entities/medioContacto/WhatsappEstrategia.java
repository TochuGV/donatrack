package ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto;

public class WhatsappEstrategia implements MedioContactoEstrategia{
  @Override
  public void contactar(String destino, String mensaje){
    System.out.println("Simulando envío de WPP a " + destino + ": " + mensaje);
  }
}
