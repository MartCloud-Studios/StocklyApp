package com.stockly.stocklybackend.catalogo.repository;

import com.stockly.stocklybackend.catalogo.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByNegocioIdOrderByNombreAsc(Long negocioId);
    Optional<Producto> findByIdAndNegocioId(Long id, Long negocioId);
    Optional<Producto> findByIdAndNegocioIdAndActivoTrue(Long id, Long negocioId);
    boolean existsByNegocioIdAndCodigoBarras(Long negocioId, String codigoBarras);
    boolean existsByNegocioIdAndCodigoBarrasAndIdNot(
            Long negocioId, String codigoBarras, Long id);
}
