package cl.sonidovivo.api;

import cl.sonidovivo.api.config.AdminProperties;
import cl.sonidovivo.api.config.CorsProperties;
import cl.sonidovivo.api.config.JwtProperties;
import cl.sonidovivo.api.config.VendedorProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({
        JwtProperties.class,
        AdminProperties.class,
        VendedorProperties.class,
        CorsProperties.class
})
public class ApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiApplication.class, args);
    }
}
