package br.com.unipds.ordersystemneo4j.node;

import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Node Product no Neo4j.
 *
 * CONCEITO DEMONSTRADO: ANÁLISE DE PRODUTOS E RECOMENDAÇÕES
 *
 * No modelo de grafo do Neo4j, produtos são nós centrais que se conectam
 * a usuários através de diferentes tipos de relacionamentos:
 * - PURCHASED: quando um produto foi comprado
 * - REVIEWED: quando um produto foi avaliado
 * - VIEWED: quando um produto foi visualizado (opcional)
 *
 * MODELO DE GRAFO:
 *
 * (User)-[:PURCHASED]->(Product)
 * (User)-[:REVIEWED {rating: 5, comment: "Ótimo!"}]->(Product)
 * (Product)-[:IN_CATEGORY]->(Category)
 * (Product)-[:SIMILAR_TO]->(Product)
 *
 * CASOS DE USO AVANÇADOS:
 *
 * 1. Sistema de Recomendação Baseado em Comportamento:
 * MATCH (u:User)-[:PURCHASED]->(p1:Product)
 * MATCH (p1)-[:SIMILAR_TO]-(p2:Product)
 * WHERE NOT (u)-[:PURCHASED]->(p2)
 * RETURN p2, count(*) as relevance
 * ORDER BY relevance DESC
 *
 * 2. Produtos Frequentemente Comprados Juntos:
 * MATCH (p1:Product)<-[:CONTAINS]-(:Order)-[:CONTAINS]->(p2:Product)
 * WHERE p1.id < p2.id
 * RETURN p1.name, p2.name, count(*) as frequency
 * ORDER BY frequency DESC
 * LIMIT 10
 *
 * 3. Análise de Sentimento e Tendências:
 * MATCH (p:Product)<-[r:REVIEWED]-(u:User)
 * WHERE r.createdAt > datetime() - duration({days: 30})
 * RETURN p.name, avg(r.rating) as avgRating, count(r) as reviewCount
 * ORDER BY avgRating DESC, reviewCount DESC
 *
 * VANTAGENS DO MODELO DE GRAFO PARA PRODUTOS:
 * - Recomendações em tempo real baseadas em padrões de compra
 * - Descoberta de relacionamentos não óbvios entre produtos
 * - Análise de influência de reviews na decisão de compra
 * - Detecção de tendências e produtos emergentes
 *
 * @see br.com.unipds.ordersystemneo4j.relationship.ProductReview
 */
@Node
public class Product {

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    private BigDecimal price;

    private Integer stock;

    private LocalDateTime createdAt;

    public Product() {
        this.createdAt = LocalDateTime.now();
    }

    public Product(String name, BigDecimal price, Integer stock) {
        this();
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    // Getters e Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                ", createdAt=" + createdAt +
                '}';
    }
}
