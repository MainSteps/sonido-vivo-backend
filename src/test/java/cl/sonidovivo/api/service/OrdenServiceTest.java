package cl.sonidovivo.api.service;

import cl.sonidovivo.api.dto.CrearOrdenRequest;
import cl.sonidovivo.api.dto.LineaOrdenRequest;
import cl.sonidovivo.api.dto.OrdenResponse;
import cl.sonidovivo.api.entity.Orden;
import cl.sonidovivo.api.entity.Producto;
import cl.sonidovivo.api.entity.Usuario;
import cl.sonidovivo.api.exception.StockInsuficienteException;
import cl.sonidovivo.api.mapper.OrdenMapper;
import cl.sonidovivo.api.repository.OrdenRepository;
import cl.sonidovivo.api.repository.ProductoRepository;
import cl.sonidovivo.api.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdenServiceTest {

    @Mock
    private OrdenRepository ordenRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private OrdenMapper ordenMapper;

    @InjectMocks
    private OrdenService ordenService;

    @Test
    void crearConsolidaProductosDescuentaStockYCalculaTotal() {
        Usuario usuario = usuario();
        Producto producto = producto(1L, "Piano", "1500.00", 10);
        var request = new CrearOrdenRequest(List.of(
                new LineaOrdenRequest(1L, 2),
                new LineaOrdenRequest(1L, 1)));
        when(usuarioRepository.findByEmailIgnoreCase("cliente@test.com"))
                .thenReturn(Optional.of(usuario));
        when(productoRepository.findByIdAndActivoTrueForUpdate(1L))
                .thenReturn(Optional.of(producto));
        when(ordenRepository.save(any(Orden.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(ordenMapper.toResponse(any(Orden.class))).thenReturn(respuesta("4500.00"));

        OrdenResponse respuesta = ordenService.crear("cliente@test.com", request);

        ArgumentCaptor<Orden> captor = ArgumentCaptor.forClass(Orden.class);
        verify(ordenRepository).save(captor.capture());
        Orden orden = captor.getValue();
        assertThat(producto.getStock()).isEqualTo(7);
        assertThat(orden.getDetalles()).hasSize(1);
        assertThat(orden.getDetalles().getFirst().getCantidad()).isEqualTo(3);
        assertThat(orden.getTotal()).isEqualByComparingTo("4500.00");
        assertThat(respuesta.total()).isEqualByComparingTo("4500.00");
    }

    @Test
    void crearRechazaOrdenCuandoNoHayStock() {
        Usuario usuario = usuario();
        Producto producto = producto(1L, "Piano", "1500.00", 1);
        var request = new CrearOrdenRequest(List.of(new LineaOrdenRequest(1L, 2)));
        when(usuarioRepository.findByEmailIgnoreCase("cliente@test.com"))
                .thenReturn(Optional.of(usuario));
        when(productoRepository.findByIdAndActivoTrueForUpdate(1L))
                .thenReturn(Optional.of(producto));

        assertThatThrownBy(() -> ordenService.crear("cliente@test.com", request))
                .isInstanceOf(StockInsuficienteException.class)
                .hasMessageContaining("Disponible: 1");
        assertThat(producto.getStock()).isEqualTo(1);
        verify(ordenRepository, never()).save(any());
    }

    @Test
    void listarMiasFiltraPorCorreoAutenticado() {
        Orden orden = new Orden();
        when(ordenRepository.findByUsuarioEmailIgnoreCaseOrderByFechaDesc("cliente@test.com"))
                .thenReturn(List.of(orden));
        when(ordenMapper.toResponse(orden)).thenReturn(respuesta("1500.00"));

        List<OrdenResponse> ordenes = ordenService.listarMias("cliente@test.com");

        assertThat(ordenes).hasSize(1);
        verify(ordenRepository).findByUsuarioEmailIgnoreCaseOrderByFechaDesc("cliente@test.com");
    }

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(3L);
        usuario.setNombre("Cliente");
        usuario.setEmail("cliente@test.com");
        return usuario;
    }

    private Producto producto(Long id, String nombre, String precio, int stock) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setNombre(nombre);
        producto.setPrecio(new BigDecimal(precio));
        producto.setStock(stock);
        producto.setActivo(true);
        return producto;
    }

    private OrdenResponse respuesta(String total) {
        return new OrdenResponse(
                10L, 3L, "Cliente", Instant.now(),
                cl.sonidovivo.api.entity.EstadoOrden.CREADA,
                new BigDecimal(total), List.of());
    }
}
