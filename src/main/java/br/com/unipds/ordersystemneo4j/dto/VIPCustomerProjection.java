package br.com.unipds.ordersystemneo4j.dto;

public record VIPCustomerProjection(
    String userEmail,
    String userName,
    Long orderCount,
    Double totalSpent
) {}
