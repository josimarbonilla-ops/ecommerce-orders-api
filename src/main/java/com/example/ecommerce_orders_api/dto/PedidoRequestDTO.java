package com.example.ecommerce_orders_api.dto;

import lombok.Data;
import java.util.List;

@Data
public class PedidoRequestDTO {
    private Long clienteId;
    private List<LineaPedidoDTO> lineas;
}