package com.stockly.stocklybackend.ventas.repository;

import com.stockly.stocklybackend.ventas.entity.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    boolean existsByVentaNegocioIdAndProductoId(Long negocioId, Long productoId);
}
