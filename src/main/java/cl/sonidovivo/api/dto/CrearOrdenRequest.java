package cl.sonidovivo.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CrearOrdenRequest(
        @NotEmpty(message = "La orden debe incluir al menos un producto")
        List<@Valid LineaOrdenRequest> lineas
) {
}
