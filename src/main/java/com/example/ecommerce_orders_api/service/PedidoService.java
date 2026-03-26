package com.example.ecommerce_orders_api.service;

import com.example.ecommerce_orders_api.domain.*;
import com.example.ecommerce_orders_api.dto.PedidoRequestDTO;
import com.example.ecommerce_orders_api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Servicio de Capa de Negocio para la gestión integral de Pedidos.
 */
@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;

    /**
     * Recupera una lista paginada de todos los pedidos filtrando opcionalmente por estado y fecha.
     * * @param estado Estado del pedido (opcional)
     * @param fecha Fecha del pedido (opcional)
     * @param pageable Configuración de paginación
     * @return Page con los pedidos filtrados
     */
    public Page<Pedido> listarConFiltros(EstadoPedido estado, LocalDate fecha, Pageable pageable) {
        // Lógica de filtrado combinada
        if (estado != null && fecha != null) {
            return pedidoRepository.findByEstadoAndFecha(estado, fecha, pageable);
        } else if (estado != null) {
            return pedidoRepository.findByEstado(estado, pageable);
        } else if (fecha != null) {
            return pedidoRepository.findByFecha(fecha, pageable);
        } else {
            return pedidoRepository.findAll(pageable);
        }
    }

    /**
     * Recupera una lista paginada de todos los pedidos en el sistema.
     */
    public Page<Pedido> listarTodos(Pageable pageable) {
        return pedidoRepository.findAll(pageable);
    }

    /**
     * Busca un pedido específico por su identificador primario.
     */
    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado con ID: " + id));
    }

    /**
     * Actualiza el flujo de estado de un pedido aplicando reglas de validación.
     */
    @Transactional
    public Pedido actualizarEstado(Long id, EstadoPedido nuevoEstado) {
        Pedido pedido = buscarPorId(id);

        // VALIDACIÓN DE NEGOCIO: Bloqueo de pedidos cancelados
        if (EstadoPedido.CANCELADO.equals(pedido.getEstado())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Operación denegada: El pedido ya se encuentra CANCELADO y no permite más cambios."
            );
        }

        pedido.setEstado(nuevoEstado);
        return pedidoRepository.save(pedido);
    }

    /**
     * Elimina físicamente un pedido y sus líneas asociadas.
     */
    @Transactional
    public void eliminarPedido(Long id) {
        if (!pedidoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se puede eliminar: ID inexistente.");
        }
        pedidoRepository.deleteById(id);
    }

    /**
     * Registra una nueva orden de compra procesando el DTO de entrada.
     */
    @Transactional
    public Pedido crearPedido(PedidoRequestDTO dto) {
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado."));

        Pedido pedido = Pedido.builder()
                .cliente(cliente)
                .lineas(new ArrayList<>())
                .estado(EstadoPedido.PENDIENTE)
                .build();

        BigDecimal acumulado = BigDecimal.ZERO;

        for (var lDto : dto.getLineas()) {
            BigDecimal subtotal = lDto.getPrecioUnitario().multiply(BigDecimal.valueOf(lDto.getCantidad()));

            LineaPedido linea = LineaPedido.builder()
                    .productoCodigo(lDto.getProductoCodigo())
                    .productoNombre(lDto.getProductoNombre())
                    .cantidad(lDto.getCantidad())
                    .precioUnitario(lDto.getPrecioUnitario())
                    .subtotal(subtotal)
                    .pedido(pedido)
                    .build();

            pedido.getLineas().add(linea);
            acumulado = acumulado.add(subtotal);
        }

        pedido.setTotal(acumulado);
        return pedidoRepository.save(pedido);
    }
}