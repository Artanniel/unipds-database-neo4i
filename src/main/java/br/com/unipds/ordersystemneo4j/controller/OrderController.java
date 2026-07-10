package br.com.unipds.ordersystemneo4j.controller;

import br.com.unipds.ordersystemneo4j.dto.OrderRequest;
import br.com.unipds.ordersystemneo4j.enums.OrderStatus;
import br.com.unipds.ordersystemneo4j.node.Order;
import br.com.unipds.ordersystemneo4j.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import br.com.unipds.ordersystemneo4j.dto.*;

/**
 * REST Controller para operações com pedidos.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@Valid @RequestBody OrderRequest request) {
        Order order = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUser(@PathVariable Long userId) {
        List<Order> orders = orderService.getOrdersByUser(userId);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable OrderStatus status) {
        List<Order> orders = orderService.getOrdersByStatus(status);
        return ResponseEntity.ok(orders);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(@PathVariable Long id,
                                                   @RequestParam OrderStatus status) {
        Order order = orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<Order> payOrder(@PathVariable Long id) {
        Order order = orderService.payOrder(id);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Order> cancelOrder(@PathVariable Long id) {
        Order order = orderService.cancelOrder(id);
        return ResponseEntity.ok(order);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    // Endpoints de análise e relatórios

    @GetMapping("/analytics/average-value")
    public ResponseEntity<List<AverageOrderValueProjection>> getAverageOrderValueByUser() {
        List<AverageOrderValueProjection> stats = orderService.getAverageOrderValueByUser();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/high-value")
    public ResponseEntity<List<Order>> getHighValueOrders(@RequestParam BigDecimal minTotal) {
        List<Order> orders = orderService.getHighValueOrders(minTotal);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/analytics/top-selling-period")
    public ResponseEntity<List<TopSellingProductsPeriodProjection>> getTopSellingProductsInPeriod(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<TopSellingProductsPeriodProjection> products = orderService.getTopSellingProductsInPeriod(startDate, endDate, limit);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/abandoned-carts")
    public ResponseEntity<List<Order>> getAbandonedCarts(@RequestParam(defaultValue = "24") Integer hours) {
        List<Order> orders = orderService.getAbandonedCarts(hours);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/analytics/sales-by-status")
    public ResponseEntity<List<SalesStatsProjection>> getSalesStatsByStatus() {
        List<SalesStatsProjection> stats = orderService.getSalesStatsByStatus();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/analytics/vip-customers")
    public ResponseEntity<List<VIPCustomerProjection>> getVIPCustomers(@RequestParam(defaultValue = "5") Integer minOrders) {
        List<VIPCustomerProjection> customers = orderService.getVIPCustomers(minOrders);
        return ResponseEntity.ok(customers);
    }
}
