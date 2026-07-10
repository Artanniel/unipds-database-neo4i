package br.com.unipds.ordersystemneo4j.service;

import br.com.unipds.ordersystemneo4j.dto.OrderRequest;
import br.com.unipds.ordersystemneo4j.enums.OrderStatus;
import br.com.unipds.ordersystemneo4j.node.Order;
import br.com.unipds.ordersystemneo4j.node.Product;
import br.com.unipds.ordersystemneo4j.node.User;
import br.com.unipds.ordersystemneo4j.relationship.OrderItem;
import br.com.unipds.ordersystemneo4j.repository.OrderRepository;
import br.com.unipds.ordersystemneo4j.repository.ProductRepository;
import br.com.unipds.ordersystemneo4j.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import br.com.unipds.ordersystemneo4j.dto.*;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                       UserRepository userRepository,
                       ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Order createOrder(OrderRequest request) {
        // Busca o usuário
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + request.userId()));

        // Cria o pedido
        Order order = new Order();

        // Processa os itens do pedido
        BigDecimal total = BigDecimal.ZERO;

        for (var itemRequest : request.items()) {
            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new RuntimeException("Product not found with id: " + itemRequest.productId()));

            // Verifica estoque
            if (product.getStock() < itemRequest.quantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            // Calcula subtotal
            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity()));
            total = total.add(subtotal);

            // Cria o item do pedido (relacionamento CONTAINS)
            OrderItem orderItem = new OrderItem(product, itemRequest.quantity(), subtotal);
            order.addItem(orderItem);

            // Atualiza estoque
            product.setStock(product.getStock() - itemRequest.quantity());
            productRepository.save(product);
        }

        order.setTotal(total);
        order.setStatus(OrderStatus.CREATED);

        // Adiciona o pedido ao usuário
        user.getOrders().add(order);

        // Salva o usuário (que cascateia para o pedido)
        userRepository.save(user);

        return order;
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findOrdersByUser(userId);
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    @Transactional
    public Order updateOrderStatus(Long id, OrderStatus status) {
        Order order = getOrderById(id);
        order.setStatus(status);
        return orderRepository.save(order);
    }

    @Transactional
    public Order payOrder(Long id) {
        return updateOrderStatus(id, OrderStatus.PAID);
    }

    @Transactional
    public Order cancelOrder(Long id) {
        Order order = getOrderById(id);

        if (order.getStatus() == OrderStatus.PAID) {
            throw new RuntimeException("Cannot cancel a paid order");
        }

        // Devolve o estoque
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            productRepository.save(product);
        }

        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    @Transactional
    public void deleteOrder(Long id) {
        Order order = getOrderById(id);

        // Só permite deletar pedidos criados (não pagos)
        if (order.getStatus() == OrderStatus.PAID) {
            throw new RuntimeException("Cannot delete a paid order");
        }

        // Devolve o estoque se o pedido não foi cancelado
        if (order.getStatus() == OrderStatus.CREATED) {
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                product.setStock(product.getStock() + item.getQuantity());
                productRepository.save(product);
            }
        }

        orderRepository.deleteById(id);
    }

    // Métodos de análise

    @Transactional(readOnly = true)
    public List<AverageOrderValueProjection> getAverageOrderValueByUser() {
        return orderRepository.calculateAverageOrderValueByUser();
    }

    @Transactional(readOnly = true)
    public List<Order> getHighValueOrders(BigDecimal minTotal) {
        return orderRepository.findHighValueOrders(minTotal);
    }

    @Transactional(readOnly = true)
    public List<TopSellingProductsPeriodProjection> getTopSellingProductsInPeriod(String startDate, String endDate, Integer limit) {
        return orderRepository.findTopSellingProductsInPeriod(startDate, endDate, limit);
    }

    @Transactional(readOnly = true)
    public List<Order> getAbandonedCarts(Integer hours) {
        return orderRepository.findAbandonedCarts(hours);
    }

    @Transactional(readOnly = true)
    public List<SalesStatsProjection> getSalesStatsByStatus() {
        return orderRepository.getSalesStatsByStatus();
    }

    @Transactional(readOnly = true)
    public List<VIPCustomerProjection> getVIPCustomers(Integer minOrders) {
        return orderRepository.findVIPCustomers(minOrders);
    }
}
