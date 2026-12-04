package cl.sonidovivo.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class DetalleOrdenId implements Serializable {

    @Column(name = "orden_id")
    private Long ordenId;

    @Column(name = "producto_id")
    private Long productoId;
}
