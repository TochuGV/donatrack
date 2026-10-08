package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.URL;
import java.util.List;

public record DonacionUpdateRequest(
    @Pattern(regexp = "^(EN_DEPOSITO|ASIGNACION_REALIZADA|LISTA_PARA_ENTREGAR|EN_TRASLADO|ENTREGADA|ENTREGA_FALLIDA|VENCIDA)$", message = "El estado enviado no es válido")
    String nuevoEstado,
    String motivo,
    @URL(protocol = "https", message = "Debe ser un enlace web válido y seguro")
    String urlFoto
) {
    @AssertTrue(message = "No se puede pasar nuevo estado y foto al mismo tiempo.")
    public boolean isUpdateValido() {
        return (nuevoEstado != null) ^ (urlFoto != null); // El operador ^ es XOR
    }
}
