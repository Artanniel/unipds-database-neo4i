package br.com.unipds.ordersystemneo4j.dto;

public record AverageOrderValueProjection(
    String userEmail,
    Double avgOrderValue,
    Long orderCount
) {}
