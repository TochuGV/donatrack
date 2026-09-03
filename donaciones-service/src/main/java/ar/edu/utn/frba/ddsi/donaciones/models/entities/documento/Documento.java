package ar.edu.utn.frba.ddsi.donaciones.models.entities.documento;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Embeddable
public class Documento {
    @Enumerated(EnumType.STRING)
    @Column(name = "tipoDocumento", columnDefinition = "VARCHAR(4)",nullable = false)
    private TipoDocumento tipo;
    @Column(name = "valorDocumento", columnDefinition = "VARCHAR(20)",nullable = false)
    private String valor;
    //dante
}
