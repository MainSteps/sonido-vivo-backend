package cl.sonidovivo.api;

/**
 * Rutas base de la API. El healthcheck no se versiona; los recursos de
 * negocio viven bajo {@link #V1}.
 */
public final class ApiPaths {

    public static final String API = "/api";
    public static final String V1 = API + "/v1";
    public static final String HEALTH = API + "/health";
    public static final String AUTH = V1 + "/auth";
    public static final String PRODUCTOS = V1 + "/productos";
    public static final String CONTACTO = V1 + "/contacto";
    public static final String ORDENES = V1 + "/ordenes";

    private ApiPaths() {
    }
}
