package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DonacionUpdateRequest(
    @Pattern(regexp = "^(EN_DEPOSITO|ASIGNACION_REALIZADA|LISTA_PARA_ENTREGAR|EN_TRASLADO|ENTREGADA|ENTREGA_FALLIDA|VENCIDA)$", message = "El estado enviado no es válido")
    String nuevoEstado,
    String motivo,
    @Size(max = 100, message = "La referencia de la foto no puede superar los 100 caracteres")
    @Pattern(
        regexp = "^((?!.*\\.\\.)/(?!/)[a-zA-Z0-9_./-]+|(?!.*\\.\\.)[a-zA-Z0-9_-]+/[a-zA-Z0-9_.-]+)$",
        message = "Debe ser una ruta o clave relativa de imagen válida"
    )
    String urlFoto
) {
    @AssertTrue(message = "No se puede pasar nuevo estado y foto al mismo tiempo.")
    public boolean isUpdateValido() {
        return (nuevoEstado != null) ^ (urlFoto != null); // El operador ^ es XOR
    }
}
