package cl.sonidovivo.api.config;

import cl.sonidovivo.api.entity.Rol;
import cl.sonidovivo.api.entity.Usuario;
import cl.sonidovivo.api.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class VendedorSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(VendedorSeeder.class);

    private final VendedorProperties vendedorProperties;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public VendedorSeeder(
            VendedorProperties vendedorProperties,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        this.vendedorProperties = vendedorProperties;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        sembrarVendedorSiCorresponde();
    }

    void sembrarVendedorSiCorresponde() {
        if (!vendedorProperties.tieneCredenciales()) {
            log.warn("No se creó usuario VENDEDOR: faltan credenciales de desarrollo.");
            return;
        }
        String email = vendedorProperties.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        Usuario vendedor = new Usuario();
        vendedor.setNombre(vendedorProperties.nombreEfectivo());
        vendedor.setEmail(email);
        vendedor.setPasswordHash(passwordEncoder.encode(vendedorProperties.password()));
        vendedor.setRol(Rol.VENDEDOR);
        usuarioRepository.save(vendedor);
        log.info("Usuario VENDEDOR de desarrollo creado para el email configurado ({}).", email);
    }
}
