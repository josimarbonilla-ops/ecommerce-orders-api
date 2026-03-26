package com.example.ecommerce_orders_api.controller;

import com.example.ecommerce_orders_api.domain.LineaPedido;
import com.example.ecommerce_orders_api.domain.Pedido;
import com.example.ecommerce_orders_api.repository.LineaPedidoRepository;
import com.example.ecommerce_orders_api.repository.PedidoRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Controlador para gestionar el detalle de los productos (Lineas de Pedido).
 * Permite consultar, actualizar cantidades y eliminar productos específicos de un pedido.
 */
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/lineas-pedido")
@RequiredArgsConstructor
@Tag(name = "Líneas de Pedido", description = "Gestión del detalle de productos y recalculo de totales")
public class LineaPedidoController {

    private final LineaPedidoRepository lineaPedidoRepository;
    private final PedidoRepository pedidoRepository;

    /**
     * Obtiene todas las líneas de pedido registradas de forma paginada.
     * Útil para reportes globales de productos vendidos.
     * GET /api/lineas-pedido?page=0&size=20
     */
    @Operation(summary = "Listar todas las líneas", description = "Obtiene un listado global de productos vendidos en todos los pedidos.")
    @GetMapping
    public ResponseEntity<Page<LineaPedido>> listarTodoPaginado(
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(lineaPedidoRepository.findAll(pageable));
    }

    /**
     * Obtiene todos los productos asociados a un pedido específico.
     * GET /api/lineas-pedido/pedido/{pedidoId}
     */
    @Operation(summary = "Listar líneas por Pedido", description = "Busca todos los productos y cantidades asociados a un ID de pedido específico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente"),
            @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    @GetMapping("/pedido/{pedidoId}")
    public List<LineaPedido> listarPorPedido(
            @Parameter(description = "ID del pedido padre") @PathVariable Long pedidoId) {
        return lineaPedidoRepository.findByPedidoId(pedidoId);
    }

    /**
     * Actualiza la cantidad de un producto en una línea específica.
     * También recalcula el subtotal de la línea y el total del pedido padre.
     * PATCH /api/lineas-pedido/{id}?nuevaCantidad=5
     */
    @Operation(summary = "Actualizar cantidad de producto", description = "Cambia la cantidad de una línea y recalcula automáticamente el total del pedido padre.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cantidad actualizada y total recalculado"),
            @ApiResponse(responseCode = "404", description = "Línea de pedido no encontrada")
    })
    @PatchMapping("/{id}")
    @Transactional
    public ResponseEntity<LineaPedido> actualizarCantidad(
            @PathVariable Long id,
            @Parameter(description = "Nueva cantidad (ej: 5)", required = true) @RequestParam Integer nuevaCantidad) {

        LineaPedido linea = lineaPedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Línea de pedido no encontrada"));

        // 1. Actualizar cantidad y subtotal de la línea
        linea.setCantidad(nuevaCantidad);
        linea.setSubtotal(linea.getPrecioUnitario().multiply(BigDecimal.valueOf(nuevaCantidad)));
        lineaPedidoRepository.save(linea);

        // 2. Recalcular el total del Pedido Padre para mantener la integridad
        recalcularTotalPedido(linea.getPedido());

        return ResponseEntity.ok(linea);
    }

    /**
     * Elimina una línea de producto específica.
     * Recalcula el total del pedido después de eliminar para que el monto sea correcto.
     * DELETE /api/lineas-pedido/{id}
     */
    @Operation(summary = "Eliminar línea de producto", description = "Borra un producto del pedido y resta su valor del total general del pedido.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Producto eliminado y total actualizado"),
            @ApiResponse(responseCode = "404", description = "Línea no encontrada")
    })
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> eliminarLinea(@PathVariable Long id) {
        LineaPedido linea = lineaPedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Línea de pedido no encontrada"));

        Pedido pedidoPadre = linea.getPedido();

        // 1. Eliminar la línea de la base de datos
        lineaPedidoRepository.delete(linea);

        // 2. Quitar la línea de la lista del objeto Pedido y recalcular total
        pedidoPadre.getLineas().remove(linea);
        recalcularTotalPedido(pedidoPadre);

        return ResponseEntity.noContent().build();
    }

    /**
     * Método privado de apoyo para sumar los subtotales de las líneas restantes
     * y actualizar el total general del pedido en la base de datos.
     */
    private void recalcularTotalPedido(Pedido pedido) {
        BigDecimal nuevoTotal = pedido.getLineas().stream()
                .map(LineaPedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        pedido.setTotal(nuevoTotal);
        pedidoRepository.save(pedido);
    }
}