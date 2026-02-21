package org.uteq.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.uteq.backend.entity.Producto;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByActivoTrueOrderByFechaCreacionDesc();

    Optional<Producto> findByIdAndActivoTrue(Long id);

    List<Producto> findByCategoriaIgnoreCaseAndActivoTrue(String categoria);

    @Query("""
        SELECT p FROM Producto p
        WHERE p.activo = true AND (
            LOWER(p.nombre)      LIKE LOWER(CONCAT('%', :q, '%')) OR
            LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :q, '%')) OR
            LOWER(p.categoria)   LIKE LOWER(CONCAT('%', :q, '%'))
        )
    """)
    List<Producto> buscar(@Param("q") String q);

    @Query("SELECT DISTINCT p.categoria FROM Producto p WHERE p.activo = true AND p.categoria IS NOT NULL ORDER BY p.categoria")
    List<String> findCategorias();

    boolean existsByNombreIgnoreCaseAndActivoTrue(String nombre);

    @Query("SELECT COUNT(p) > 0 FROM Producto p WHERE LOWER(p.nombre) = LOWER(:nombre) AND p.activo = true AND p.id <> :id")
    boolean existsByNombreIgnoreCaseAndIdNot(@Param("nombre") String nombre, @Param("id") Long id);
}
