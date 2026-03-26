package com.example.ecommerce_orders_api.domain;

/**
 * Estados posibles de un pedido en el sistema.
 */
public enum EstadoPedido {
    PENDIENTE,  // Pedido recién creado, a la espera de pago o validación
    PROCESANDO, // El almacén está preparando los productos
    ENVIADO,    // El pedido ha salido a reparto
    ENTREGADO,  // El cliente ya recibió el producto
    CANCELADO   // El pedido fue anulado
}