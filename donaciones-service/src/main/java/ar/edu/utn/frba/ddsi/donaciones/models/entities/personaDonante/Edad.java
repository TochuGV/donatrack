package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;

public class Edad {
    private Integer valor;

    public Edad (Integer valor) {
        if (valor == null) {
            throw new IllegalArgumentException("La edad no puede ser nula.");
        }
        if (valor < 0) {
            throw new IllegalArgumentException("La edad debe ser un valor positivo.");
        }
    }
}

// Revisar si puede ser 'record' en vez de 'class'.