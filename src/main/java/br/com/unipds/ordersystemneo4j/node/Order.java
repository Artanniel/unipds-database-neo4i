package br.com.unipds.ordersystemneo4j.node;

import br.com.unipds.ordersystemneo4j.enums.OrderStatus;
import br.com.unipds.ordersystemneo4j.relationship.OrderItem;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Node Order no Neo4j.
 *
 * CONCEITO DEMONSTRADO: NAVEGAÇÃO EM GRAFOS E ANÁLISE DE PEDIDOS
 *
 * No modelo de grafo, pedidos conectam usuários a produtos através de
 * relacionamentos ricos em informação. Isso permite análises complexas
 * sobre padrões de compra e comportamento do cliente.
 *
 * MODELO DE GRAFO:
 *
 * (User)-[:PLACED]->(Order)-[:CONTAINS {quantity, subtotal}]->(Product)
 *
 * CASOS DE USO AVANÇADOS:
 *
 * 1. Análise de Carrinho Abandonado (baseado em timestamp):
 * MATCH (u:User)-[:PLACED]->(o:Order {status: 'CREATED'})
 * WHERE o.createdAt < datetime() - duration({hours: 24})
 * RETURN u, o, count(o) as abandonedCarts
 *
 * 2. Valor Médio de Pedido por Usuário:
 * MATCH (u:User)-[:PLACED]->(o:Order {status: 'PAID'})
 * RETURN u.name, avg(o.total) as avgOrderValue, count(o) as orderCount
 * ORDER BY avgOrderValue DESC
 *
 * 3. Produtos Frequentemente Comprados Juntos:
 * MATCH (o:Order)-[:CONTAINS]->(p1:Product)
 * MATCH (o)-[:CONTAINS]->(p2:Product)
 * WHERE id(p1) < id(p2)
 * RETURN p1.name, p2.name, count(o) as frequency
 * ORDER BY frequency DESC
 * LIMIT 10
 *
 * 4. Histórico Completo de Compras de um Usuário:
 * MATCH path = (u:User {email: 'user@email.com'})-[:PLACED]->(o:Order)-[:CONTAINS]->(p:Product)
 * RETURN path
 *
 * 5. Detecção de Fraude (padrões anormais):
 * MATCH (u:User)-[:PLACED]->(o:Order)
 * WHERE o.total > 1000 AND o.createdAt > datetime() - duration({hours: 1})
 * WITH u, count(o) as orderCount, sum(o.total) as totalSpent
 * WHERE orderCount > 5
 * RETURN u, orderCount, totalSpent
 *
 * VANTAGENS DO MODELO DE GRAFO PARA PEDIDOS:
 * - Rastreamento eficiente de toda a jornada do cliente
 * - Análise de padrões de compra em tempo real
 * - Recomendações baseadas em histórico de pedidos
 * - Detecção de anomalias e fraudes
 * - Análise de coorte e segmentação de clientes
 *
 * @see br.com.unipds.ordersystemneo4j.node.User
 * @see br.com.unipds.ordersystemneo4j.relationship.OrderItem
 */
@Node
public class Order {

    @Id
    @GeneratedValue
    private Long id;

    private BigDecimal total;

    private OrderStatus status;

    private LocalDateTime createdAt;

    /**
     * Relacionamento CONTAINS com propriedades (OrderItem).
     * Cada OrderItem contém informações sobre quantidade e subtotal
     * do produto no contexto deste pedido específico.
     */
    @Relationship(type = "CONTAINS", direction = Relationship.Direction.OUTGOING)
    private List<OrderItem> items = new ArrayList<>();

    public Order() {
        this.createdAt = LocalDateTime.now();
        this.status = OrderStatus.CREATED;
    }

    public Order(BigDecimal total) {
        this();
        this.total = total;
    }

    // Métodos auxiliares

    public void addItem(OrderItem item) {
        this.items.add(item);
    }

    // Getters e Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", total=" + total +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", itemCount=" + (items != null ? items.size() : 0) +
                '}';
    }
}
