package cl.sonidovivo.api.config;

import cl.sonidovivo.api.entity.Rol;
import cl.sonidovivo.api.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("dev")
class VendedorSeederTest {

    @Autowired
    private VendedorSeeder vendedorSeeder;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void creaVendedorSoloUnaVezEnDesarrollo() {
        var vendedor = usuarioRepository.findByEmailIgnoreCase("vendedor@sonidovivo.cl");
        assertThat(vendedor).isPresent();
        assertThat(vendedor.orElseThrow().getRol()).isEqualTo(Rol.VENDEDOR);
        long cantidadAntes = usuarioRepository.count();

        vendedorSeeder.sembrarVendedorSiCorresponde();

        assertThat(usuarioRepository.count()).isEqualTo(cantidadAntes);
    }
}
