package cl.sonidovivo.api.controller;

import cl.sonidovivo.api.ApiPaths;
import cl.sonidovivo.api.config.OpenApiConfig;
import cl.sonidovivo.api.dto.CrearOrdenRequest;
import cl.sonidovivo.api.dto.OrdenResponse;
import cl.sonidovivo.api.service.OrdenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.ORDENES)
@Tag(name = "Órdenes", description = "Compra del cliente y consulta administrativa")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    @PostMapping
    @Operation(summary = "Crear una orden", description = "Requiere rol CLIENTE. El servidor calcula precios y total.")
    public ResponseEntity<OrdenResponse> crear(
            Authentication authentication,
            @Valid @RequestBody CrearOrdenRequest request) {
        OrdenResponse creada = ordenService.crear(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @GetMapping("/mias")
    @Operation(summary = "Listar mis órdenes", description = "Usa el correo del JWT autenticado.")
    public List<OrdenResponse> listarMias(Authentication authentication) {
        return ordenService.listarMias(authentication.getName());
    }

    @GetMapping
    @Operation(summary = "Listar todas las órdenes", description = "Requiere rol ADMIN o VENDEDOR.")
    public List<OrdenResponse> listarTodas() {
        return ordenService.listarTodas();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una orden", description = "Requiere rol ADMIN o VENDEDOR.")
    public OrdenResponse obtener(@PathVariable Long id) {
        return ordenService.obtenerPorId(id);
    }
}
