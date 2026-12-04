package cl.sonidovivo.api.mapper;

import cl.sonidovivo.api.dto.DetalleOrdenResponse;
import cl.sonidovivo.api.dto.OrdenResponse;
import cl.sonidovivo.api.entity.DetalleOrden;
import cl.sonidovivo.api.entity.Orden;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class OrdenMapper {

    public OrdenResponse toResponse(Orden orden) {
        return new OrdenResponse(
                orden.getId(),
                orden.getUsuario().getId(),
                orden.getUsuario().getNombre(),
                orden.getFecha(),
                orden.getEstado(),
                orden.getTotal(),
                orden.getDetalles().stream().map(this::toDetalleResponse).toList());
    }

    private DetalleOrdenResponse toDetalleResponse(DetalleOrden detalle) {
        BigDecimal subtotal = detalle.getPrecioUnitario()
                .multiply(BigDecimal.valueOf(detalle.getCantidad()));
        return new DetalleOrdenResponse(
                detalle.getProducto().getId(),
                detalle.getProducto().getNombre(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                subtotal);
    }
}
