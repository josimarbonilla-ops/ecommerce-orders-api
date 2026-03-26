package com.example.ecommerce_orders_api.controller;

import com.example.ecommerce_orders_api.domain.EstadoPedido;
import com.example.ecommerce_orders_api.domain.Pedido;
import com.example.ecommerce_orders_api.dto.PedidoRequestDTO;
import com.example.ecommerce_orders_api.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * Controlador REST para la gestión de Pedidos.
 * Expone los endpoints bajo la ruta base /api/pedidos.
 */
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "Operaciones principales para la creación y seguimiento de órdenes de compra")
public class PedidoController {

    private final PedidoService pedidoService;

    /**
     * Endpoint para listar pedidos con paginación y filtros opcionales.
     * Ruta: GET /api/pedidos?estado=ENVIADO&fecha=2024-03-26
     */
    @Operation(
            summary = "Listar pedidos con filtros",
            description = "Retorna una lista paginada de pedidos. Permite filtrar opcionalmente por estado y por una fecha específica."
    )
    @GetMapping
    public ResponseEntity<Page<Pedido>> listar(
            @Parameter(description = "Filtrar por estado (PENDIENTE, PROCESANDO, etc.)")
            @RequestParam(required = false) EstadoPedido estado,

            @Parameter(description = "Filtrar por fecha específica (formato yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,

            @PageableDefault(size = 10, sort = "fecha", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {

        // Llamada al servicio que ahora maneja la lógica de filtros
        return ResponseEntity.ok(pedidoService.listarConFiltros(estado, fecha, pageable));
    }

    /**
     * Endpoint para buscar un pedido específico por ID.
     */
    @Operation(summary = "Obtener pedido por ID", description = "Busca los detalles de un pedido, incluyendo su cliente y sus líneas de producto.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
            @ApiResponse(responseCode = "404", description = "El pedido solicitado no existe")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> obtenerPorId(
            @Parameter(description = "ID único del pedido") @PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.buscarPorId(id));
    }

    /**
     * Endpoint para actualizar parcialmente el estado de un pedido.
     */
    @Operation(summary = "Actualizar estado del pedido", description = "Permite cambiar el estado de una orden.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Estado actualizado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Estado de pedido no válido")
    })
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Pedido> actualizarEstado(
            @PathVariable Long id,
            @RequestParam("nuevoEstado") String nuevoEstadoStr
    ) {
        EstadoPedido estado = EstadoPedido.valueOf(nuevoEstadoStr.toUpperCase());
        return ResponseEntity.ok(pedidoService.actualizarEstado(id, estado));
    }

    /**
     * Endpoint para eliminar un pedido y sus líneas.
     */
    @Operation(summary = "Eliminar pedido", description = "Borra el pedido y todas sus líneas asociadas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Pedido eliminado con éxito"),
            @ApiResponse(responseCode = "404", description = "No se encontró el pedido para eliminar")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pedidoService.eliminarPedido(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Endpoint para la creación de un nuevo pedido.
     */
    @Operation(summary = "Crear un nuevo pedido", description = "Registra una nueva orden en el sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Pedido creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Error en los datos de entrada")
    })
    @PostMapping
    public ResponseEntity<Pedido> crear(@RequestBody PedidoRequestDTO dto) {
        return new ResponseEntity<>(pedidoService.crearPedido(dto), HttpStatus.CREATED);
    }
}