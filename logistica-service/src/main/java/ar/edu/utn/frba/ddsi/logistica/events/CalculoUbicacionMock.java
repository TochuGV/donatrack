package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import org.springframework.stereotype.Component;

@Component
public class CalculoUbicacionMock {

  private static final double RADIO_TIERRA_METROS = 6_371_000;
  private static final double METROS_POR_INTERVALO = 125;

  public Ubicacion calcularSiguienteUbicacion(Ubicacion actual, Ubicacion destino) {
	double distancia = distanciaMetros(actual, destino);
	if (distancia <= METROS_POR_INTERVALO) {
	  return new Ubicacion(destino.getLatitud(), destino.getLongitud());
	}

	double fraccion = METROS_POR_INTERVALO / distancia;
	return new Ubicacion(
		actual.getLatitud() + (destino.getLatitud() - actual.getLatitud()) * fraccion,
		actual.getLongitud() + (destino.getLongitud() - actual.getLongitud()) * fraccion
	);
  }

  public boolean llegoA(Ubicacion ubicacion, Ubicacion destino) {
	if (ubicacion == null || destino == null
		|| ubicacion.getLatitud() == null || ubicacion.getLongitud() == null
		|| destino.getLatitud() == null || destino.getLongitud() == null) {
	  return false;
	}
	return distanciaMetros(ubicacion, destino) < 0.01;
  }

  private double distanciaMetros(Ubicacion origen, Ubicacion destino) {
	double latitudOrigen = Math.toRadians(origen.getLatitud());
	double latitudDestino = Math.toRadians(destino.getLatitud());
	double diferenciaLatitud = latitudDestino - latitudOrigen;
	double diferenciaLongitud = Math.toRadians(destino.getLongitud() - origen.getLongitud());

	double a = Math.sin(diferenciaLatitud / 2) * Math.sin(diferenciaLatitud / 2)
		+ Math.cos(latitudOrigen) * Math.cos(latitudDestino)
		* Math.sin(diferenciaLongitud / 2) * Math.sin(diferenciaLongitud / 2);
	return RADIO_TIERRA_METROS * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  }
}
