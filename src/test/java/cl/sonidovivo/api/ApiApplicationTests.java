package cl.sonidovivo.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ApiApplicationTests {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void contextLoads() {
    }

    @Test
    void cargaLosSeisProductosIniciales() {
        List<String> nombres = jdbcTemplate.queryForList(
                "SELECT nombre FROM producto WHERE activo = TRUE", String.class);
        assertThat(nombres).contains(
                "Guitarra eléctrica Aurora",
                "Bajo eléctrico Pulse",
                "Teclado Nova 61",
                "Micrófono Stage Dynamic",
                "Audífonos Studio One",
                "Pedal Eco Delay");
    }
}
