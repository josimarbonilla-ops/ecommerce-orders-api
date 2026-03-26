package com.example.ecommerce_orders_api.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class LineaPedidoDTO {
    private String productoCodigo;
    private String productoNombre;
    private Integer cantidad;
    private BigDecimal precioUnitario;
}