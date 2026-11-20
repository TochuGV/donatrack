package ar.edu.utn.frba.ddsi.donaciones.models.entities.documento;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.regex.Pattern;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Embeddable
public class Documento {
    private static final Pattern DNI_PATTERN = Pattern.compile("^\\d{1,9}$");
    private static final Pattern CUIT_PATTERN = Pattern.compile("^\\d{11}$");

    @Enumerated(EnumType.STRING)
    @Column(name = "tipoDocumento", columnDefinition = "VARCHAR(4)",nullable = false)
    private TipoDocumento tipo;
    @Column(name = "valorDocumento", columnDefinition = "VARCHAR(20)",nullable = false)
    private String valor;

    public Documento(TipoDocumento tipo, String valor) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de documento es obligatorio.");
        }
        this.tipo = tipo;
        this.setValor(valor);
    }

    public void setValor(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El número de documento es obligatorio.");
        }
        String documentoNormalizado = valor.trim().replaceAll("[.\\-\\s]", "");
        if (this.tipo == TipoDocumento.DNI && !DNI_PATTERN.matcher(documentoNormalizado).matches()) {
            throw new IllegalArgumentException("El DNI debe contener solo números y tener entre 1 y 9 dígitos.");
        }
        if (this.tipo == TipoDocumento.CUIT && !CUIT_PATTERN.matcher(documentoNormalizado).matches()) {
            throw new IllegalArgumentException("El CUIT/CUIL debe contener solo números y tener exactamente 11 dígitos.");
        }
        this.valor = documentoNormalizado;
    }
}
