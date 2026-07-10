package br.com.unipds.ordersystemneo4j.dto;

import br.com.unipds.ordersystemneo4j.enums.OrderStatus;

public record SalesStatsProjection(
    OrderStatus status,
    Long orderCount,
    Double totalRevenue
) {}
