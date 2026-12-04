package cl.sonidovivo.api.controller;

import cl.sonidovivo.api.dto.OrdenResponse;
import cl.sonidovivo.api.entity.EstadoOrden;
import cl.sonidovivo.api.service.OrdenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrdenController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(cl.sonidovivo.api.exception.GlobalExceptionHandler.class)
class OrdenControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrdenService ordenService;

    @Test
    void crearValidaBodyYDevuelve201() throws Exception {
        when(ordenService.crear(any(), any())).thenReturn(respuesta());

        mockMvc.perform(post("/api/v1/ordenes")
                        .principal(new UsernamePasswordAuthenticationToken(
                                "cliente@test.com", null, List.of()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"lineas":[{"productoId":1,"cantidad":2}]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(2000));
    }

    @Test
    void crearRechazaOrdenSinLineas() throws Exception {
        mockMvc.perform(post("/api/v1/ordenes")
                        .principal(new UsernamePasswordAuthenticationToken(
                                "cliente@test.com", null, List.of()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lineas\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray());
    }

    @Test
    void listarTodasDevuelveRespuestaDelServicio() throws Exception {
        when(ordenService.listarTodas()).thenReturn(List.of(respuesta()));

        mockMvc.perform(get("/api/v1/ordenes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10));
    }

    private OrdenResponse respuesta() {
        return new OrdenResponse(
                10L, 3L, "Cliente", Instant.now(), EstadoOrden.CREADA,
                new BigDecimal("2000.00"), List.of());
    }
}
