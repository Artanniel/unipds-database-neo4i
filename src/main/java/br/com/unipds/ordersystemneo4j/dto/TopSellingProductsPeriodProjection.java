package br.com.unipds.ordersystemneo4j.dto;

public record TopSellingProductsPeriodProjection(
    String productName,
    Long totalSold,
    Double revenue
) {}
