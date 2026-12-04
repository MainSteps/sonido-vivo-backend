package cl.sonidovivo.api.orden;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class OrdenIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void clienteCreaOrdenYConsultaSusOrdenes() throws Exception {
        String token = registrarYLoginCliente();
        String orden = """
                {"lineas":[{"productoId":1,"cantidad":2}]}
                """;

        mockMvc.perform(post("/api/v1/ordenes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orden))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("CREADA"))
                .andExpect(jsonPath("$.total").value(659980))
                .andExpect(jsonPath("$.detalles[0].cantidad").value(2));

        mockMvc.perform(get("/api/v1/ordenes/mias")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].detalles[0].productoNombre")
                        .value("Guitarra eléctrica Aurora"));
    }

    @Test
    void crearOrdenSinTokenResponde401Uniforme() throws Exception {
        mockMvc.perform(post("/api/v1/ordenes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lineas\":[{\"productoId\":1,\"cantidad\":1}]}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("No autenticado"));
    }

    @Test
    void adminNoPuedeCrearOrdenDeCliente() throws Exception {
        String token = login("admin@sonidovivo.cl", "Admin123!");

        mockMvc.perform(post("/api/v1/ordenes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lineas\":[{\"productoId\":1,\"cantidad\":1}]}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Acceso denegado"));
    }

    @Test
    void clienteNoPuedeListarTodasLasOrdenes() throws Exception {
        String token = registrarYLoginCliente();

        mockMvc.perform(get("/api/v1/ordenes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void vendedorPuedeListarOrdenesPeroNoCrear() throws Exception {
        String token = login("vendedor@sonidovivo.cl", "Vendedor123!");

        mockMvc.perform(get("/api/v1/ordenes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/ordenes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lineas\":[{\"productoId\":1,\"cantidad\":1}]}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void faltaDeStockResponde409YSinCrearOrden() throws Exception {
        String token = registrarYLoginCliente();

        mockMvc.perform(post("/api/v1/ordenes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lineas\":[{\"productoId\":1,\"cantidad\":999}]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Stock insuficiente")));

        mockMvc.perform(get("/api/v1/ordenes/mias")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    private String registrarYLoginCliente() throws Exception {
        String email = "cliente-" + UUID.randomUUID() + "@test.com";
        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Cliente","email":"%s","password":"password1"}
                                """.formatted(email)))
                .andExpect(status().isCreated());
        return login(email, "password1");
    }

    private String login(String email, String password) throws Exception {
        String json = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(json, "$.token");
    }
}
