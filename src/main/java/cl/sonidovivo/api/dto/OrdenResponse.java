package cl.sonidovivo.api.dto;

import cl.sonidovivo.api.entity.EstadoOrden;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrdenResponse(
        Long id,
        Long usuarioId,
        String usuarioNombre,
        Instant fecha,
        EstadoOrden estado,
        BigDecimal total,
        List<DetalleOrdenResponse> detalles
) {
}
