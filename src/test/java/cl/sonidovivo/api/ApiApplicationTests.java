package cl.sonidovivo.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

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
        Integer cantidad = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM producto WHERE activo = TRUE", Integer.class);
        assertThat(cantidad).isEqualTo(6);
    }
}
