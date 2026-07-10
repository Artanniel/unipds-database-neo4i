package br.com.unipds.ordersystemneo4j.repository;

import br.com.unipds.ordersystemneo4j.enums.OrderStatus;
import br.com.unipds.ordersystemneo4j.node.Order;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import br.com.unipds.ordersystemneo4j.dto.*;

/**
 * Repository para operações com o node Order.
 *
 * CONCEITO DEMONSTRADO: ANÁLISE AVANÇADA DE PEDIDOS COM CYPHER
 *
 * Queries complexas para análise de vendas, comportamento de clientes
 * e detecção de padrões.
 */
@Repository
public interface OrderRepository extends Neo4jRepository<Order, Long> {

    /**
     * Busca pedidos por status.
     */
    List<Order> findByStatus(OrderStatus status);

    /**
     * Busca pedidos de um usuário específico com todos os itens.
     *
     * QUERY CYPHER:
     * MATCH (u:User)-[:PLACED]->(o:Order)-[c:CONTAINS]->(p:Product)
     * WHERE id(u) = $userId
     * RETURN o, collect(c), collect(p)
     * ORDER BY o.createdAt DESC
     */
    @Query("""
            MATCH (u:User)-[:PLACED]->(o:Order)-[c:CONTAINS]->(p:Product)
            WHERE id(u) = $userId
            RETURN o, collect(c), collect(p)
            ORDER BY o.createdAt DESC
            """)
    List<Order> findOrdersByUser(@Param("userId") Long userId);

    /**
     * Calcula o valor médio de pedidos por usuário.
     *
     * QUERY CYPHER:
     * MATCH (u:User)-[:PLACED]->(o:Order)
     * WHERE o.status = 'PAID'
     * RETURN u.email, avg(o.total) as avgOrderValue, count(o) as orderCount
     * ORDER BY avgOrderValue DESC
     */
    @Query("""
            MATCH (u:User)-[:PLACED]->(o:Order)
            WHERE o.status = 'PAID'
            RETURN u.email as userEmail, avg(toFloat(o.total)) as avgOrderValue, count(o) as orderCount
            ORDER BY avgOrderValue DESC
            """)
    List<AverageOrderValueProjection> calculateAverageOrderValueByUser();

    /**
     * Busca pedidos acima de um valor específico.
     *
     * QUERY CYPHER:
     * MATCH (o:Order)
     * WHERE o.total > $minTotal
     * RETURN o
     * ORDER BY o.total DESC
     */
    @Query("""
            MATCH (o:Order)
            WHERE toFloat(o.total) > $minTotal
            RETURN o
            ORDER BY toFloat(o.total) DESC
            """)
    List<Order> findHighValueOrders(@Param("minTotal") BigDecimal minTotal);

    /**
     * Análise de produtos mais vendidos em um período.
     *
     * QUERY CYPHER:
     * MATCH (o:Order)-[c:CONTAINS]->(p:Product)
     * WHERE o.createdAt >= datetime($startDate) AND o.createdAt <= datetime($endDate)
     * RETURN p.name as productName, sum(c.quantity) as totalSold, sum(c.subtotal) as revenue
     * ORDER BY totalSold DESC
     * LIMIT $limit
     */
    @Query("""
            MATCH (o:Order)-[c:CONTAINS]->(p:Product)
            WHERE o.createdAt >= datetime($startDate) AND o.createdAt <= datetime($endDate)
            RETURN p.name as productName, sum(c.quantity) as totalSold, sum(toFloat(c.subtotal)) as revenue
            ORDER BY totalSold DESC
            LIMIT $limit
            """)
    List<TopSellingProductsPeriodProjection> findTopSellingProductsInPeriod(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("limit") Integer limit);

    /**
     * Detecta possíveis carrinhos abandonados.
     *
     * QUERY CYPHER:
     * MATCH (u:User)-[:PLACED]->(o:Order)
     * WHERE o.status = 'CREATED'
     *   AND duration.between(o.createdAt, datetime()).hours > $hours
     * RETURN u, o
     * ORDER BY o.createdAt DESC
     */
    @Query("""
            MATCH (u:User)-[:PLACED]->(o:Order)
            WHERE o.status = 'CREATED'
              AND duration.between(o.createdAt, datetime()).hours > $hours
            RETURN o
            ORDER BY o.createdAt DESC
            """)
    List<Order> findAbandonedCarts(@Param("hours") Integer hours);

    /**
     * Calcula total de vendas por status.
     *
     * QUERY CYPHER:
     * MATCH (o:Order)
     * RETURN o.status as status, count(o) as orderCount, sum(o.total) as totalRevenue
     * ORDER BY totalRevenue DESC
     */
    @Query("""
            MATCH (o:Order)
            RETURN o.status as status, count(o) as orderCount, sum(toFloat(o.total)) as totalRevenue
            ORDER BY totalRevenue DESC
            """)
    List<SalesStatsProjection> getSalesStatsByStatus();

    /**
     * Busca clientes VIP (mais de X pedidos pagos).
     *
     * QUERY CYPHER:
     * MATCH (u:User)-[:PLACED]->(o:Order)
     * WHERE o.status = 'PAID'
     * WITH u, count(o) as orderCount, sum(o.total) as totalSpent
     * WHERE orderCount >= $minOrders
     * RETURN u, orderCount, totalSpent
     * ORDER BY totalSpent DESC
     */
    @Query("""
            MATCH (u:User)-[:PLACED]->(o:Order)
            WHERE o.status = 'PAID'
            WITH u.email as userEmail, u.name as userName, count(o) as orderCount, sum(toFloat(o.total)) as totalSpent
            WHERE orderCount >= $minOrders
            RETURN userEmail, userName, orderCount, totalSpent
            ORDER BY totalSpent DESC
            """)
    List<VIPCustomerProjection> findVIPCustomers(@Param("minOrders") Integer minOrders);
}
