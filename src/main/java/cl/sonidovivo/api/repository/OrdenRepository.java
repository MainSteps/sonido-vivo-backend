package cl.sonidovivo.api.repository;

import cl.sonidovivo.api.entity.Orden;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrdenRepository extends JpaRepository<Orden, Long> {

    @EntityGraph(attributePaths = {"usuario", "detalles", "detalles.producto"})
    List<Orden> findByUsuarioEmailIgnoreCaseOrderByFechaDesc(String email);

    @EntityGraph(attributePaths = {"usuario", "detalles", "detalles.producto"})
    List<Orden> findAllByOrderByFechaDesc();

    @Override
    @EntityGraph(attributePaths = {"usuario", "detalles", "detalles.producto"})
    Optional<Orden> findById(Long id);
}
