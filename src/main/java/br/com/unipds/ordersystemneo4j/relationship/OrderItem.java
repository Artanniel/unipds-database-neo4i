package br.com.unipds.ordersystemneo4j.relationship;

import br.com.unipds.ordersystemneo4j.node.Product;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.RelationshipProperties;
import org.springframework.data.neo4j.core.schema.TargetNode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Relationship Properties para CONTAINS (Order -> Product).
 *
 * CONCEITO DEMONSTRADO: RELACIONAMENTOS COM PROPRIEDADES
 *
 * No Neo4j, relacionamentos podem ter propriedades, o que é perfeito para
 * modelar itens de pedido. Em vez de criar um nó separado para OrderItem,
 * podemos armazenar quantidade e subtotal diretamente no relacionamento.
 *
 * MODELO DE GRAFO:
 *
 * (Order)-[:CONTAINS {quantity: 2, subtotal: 199.90, createdAt: ...}]->(Product)
 *
 * VANTAGENS:
 * - Modelo mais natural e simples
 * - Queries mais eficientes (menos nós para atravessar)
 * - Mantém o contexto do relacionamento
 *
 * EXEMPLOS DE QUERIES CYPHER:
 *
 * 1. Itens de um pedido específico:
 * MATCH (o:Order {id: 123})-[c:CONTAINS]->(p:Product)
 * RETURN p.name, c.quantity, c.subtotal
 *
 * 2. Total de produtos vendidos:
 * MATCH (:Order)-[c:CONTAINS]->(p:Product)
 * RETURN p.name, sum(c.quantity) as totalSold
 * ORDER BY totalSold DESC
 *
 * 3. Produtos mais lucrativos:
 * MATCH (:Order)-[c:CONTAINS]->(p:Product)
 * RETURN p.name, sum(c.subtotal) as revenue
 * ORDER BY revenue DESC
 *
 * COMPARAÇÃO COM MODELO RELACIONAL:
 * MySQL: Precisa de tabela order_items com FKs para orders e products
 * Neo4j: Relacionamento direto com propriedades, sem tabela intermediária
 *
 * @see br.com.unipds.ordersystemneo4j.node.Order
 * @see br.com.unipds.ordersystemneo4j.node.Product
 */
@RelationshipProperties
public class OrderItem {

    @Id
    @GeneratedValue
    private Long id;

    private Integer quantity;

    private BigDecimal subtotal;

    private LocalDateTime createdAt;

    /**
     * O produto que está sendo comprado neste item do pedido.
     * Esta é a entidade de destino do relacionamento CONTAINS.
     */
    @TargetNode
    private Product product;

    public OrderItem() {
        this.createdAt = LocalDateTime.now();
    }

    public OrderItem(Product product, Integer quantity, BigDecimal subtotal) {
        this();
        this.product = product;
        this.quantity = quantity;
        this.subtotal = subtotal;
    }

    // Getters e Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "id=" + id +
                ", quantity=" + quantity +
                ", subtotal=" + subtotal +
                ", product=" + (product != null ? product.getName() : "null") +
                '}';
    }
}
