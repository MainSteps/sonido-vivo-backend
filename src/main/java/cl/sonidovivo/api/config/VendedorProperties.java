package cl.sonidovivo.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.vendedor")
public record VendedorProperties(String email, String password, String nombre) {

    public boolean tieneCredenciales() {
        return email != null && !email.isBlank() && password != null && !password.isBlank();
    }

    public String nombreEfectivo() {
        return (nombre == null || nombre.isBlank()) ? "Vendedor" : nombre.trim();
    }
}
