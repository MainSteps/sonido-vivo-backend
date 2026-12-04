package cl.sonidovivo.api.service;

import cl.sonidovivo.api.dto.CrearOrdenRequest;
import cl.sonidovivo.api.dto.LineaOrdenRequest;
import cl.sonidovivo.api.dto.OrdenResponse;
import cl.sonidovivo.api.entity.DetalleOrden;
import cl.sonidovivo.api.entity.EstadoOrden;
import cl.sonidovivo.api.entity.Orden;
import cl.sonidovivo.api.entity.Producto;
import cl.sonidovivo.api.entity.Usuario;
import cl.sonidovivo.api.exception.RecursoNoEncontradoException;
import cl.sonidovivo.api.exception.StockInsuficienteException;
import cl.sonidovivo.api.mapper.OrdenMapper;
import cl.sonidovivo.api.repository.OrdenRepository;
import cl.sonidovivo.api.repository.ProductoRepository;
import cl.sonidovivo.api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final OrdenMapper ordenMapper;

    public OrdenService(
            OrdenRepository ordenRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository,
            OrdenMapper ordenMapper) {
        this.ordenRepository = ordenRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.ordenMapper = ordenMapper;
    }

    @Transactional
    public OrdenResponse crear(String emailUsuario, CrearOrdenRequest request) {
        Usuario usuario = buscarUsuario(emailUsuario);
        Orden orden = new Orden();
        orden.setUsuario(usuario);
        orden.setEstado(EstadoOrden.CREADA);

        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> linea : consolidarLineas(request.lineas()).entrySet()) {
            Producto producto = productoRepository.findByIdAndActivoTrueForUpdate(linea.getKey())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
            int cantidad = linea.getValue();
            if (producto.getStock() < cantidad) {
                throw new StockInsuficienteException(producto.getNombre(), producto.getStock());
            }
            producto.setStock(producto.getStock() - cantidad);
            orden.agregarDetalle(new DetalleOrden(producto, cantidad, producto.getPrecio()));
            total = total.add(producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
        }

        orden.setTotal(total);
        return ordenMapper.toResponse(ordenRepository.save(orden));
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> listarMias(String emailUsuario) {
        return ordenRepository.findByUsuarioEmailIgnoreCaseOrderByFechaDesc(emailUsuario).stream()
                .map(ordenMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> listarTodas() {
        return ordenRepository.findAllByOrderByFechaDesc().stream()
                .map(ordenMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrdenResponse obtenerPorId(Long id) {
        Orden orden = ordenRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden no encontrada"));
        return ordenMapper.toResponse(orden);
    }

    private Usuario buscarUsuario(String emailUsuario) {
        return usuarioRepository.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    private Map<Long, Integer> consolidarLineas(List<LineaOrdenRequest> lineas) {
        Map<Long, Integer> consolidadas = new LinkedHashMap<>();
        for (LineaOrdenRequest linea : lineas) {
            consolidadas.merge(linea.productoId(), linea.cantidad(), Math::addExact);
        }
        return consolidadas;
    }
}
