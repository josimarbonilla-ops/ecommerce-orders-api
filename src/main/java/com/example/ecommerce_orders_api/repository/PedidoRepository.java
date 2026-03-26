package com.example.ecommerce_orders_api.repository;

import com.example.ecommerce_orders_api.domain.EstadoPedido;
import com.example.ecommerce_orders_api.domain.Pedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Filtro por Estado y Fecha (ignorando la hora)
    @Query("SELECT p FROM Pedido p WHERE p.estado = :estado AND CAST(p.fecha AS date) = :fecha")
    Page<Pedido> findByEstadoAndFecha(@Param("estado") EstadoPedido estado, @Param("fecha") LocalDate fecha, Pageable pageable);

    // Filtro solo por Estado
    Page<Pedido> findByEstado(EstadoPedido estado, Pageable pageable);

    // Filtro solo por Fecha (ignorando la hora)
    @Query("SELECT p FROM Pedido p WHERE CAST(p.fecha AS date) = :fecha")
    Page<Pedido> findByFecha(@Param("fecha") LocalDate fecha, Pageable pageable);
}