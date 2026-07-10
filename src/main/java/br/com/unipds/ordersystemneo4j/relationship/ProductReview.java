package br.com.unipds.ordersystemneo4j.relationship;

import br.com.unipds.ordersystemneo4j.node.Product;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.RelationshipProperties;
import org.springframework.data.neo4j.core.schema.TargetNode;

import java.time.LocalDateTime;

/**
 * Relationship Properties para REVIEWED (User -> Product).
 *
 * CONCEITO DEMONSTRADO: ANÁLISE DE SENTIMENTO E RECOMENDAÇÕES
 *
 * Reviews são modelados como relacionamentos entre usuários e produtos,
 * permitindo análises sofisticadas sobre comportamento e preferências.
 *
 * MODELO DE GRAFO:
 *
 * (User)-[:REVIEWED {rating: 5, comment: "Excelente!", createdAt: ...}]->(Product)
 *
 * CASOS DE USO AVANÇADOS:
 *
 * 1. Sistema de Recomendação Colaborativo:
 * // Encontrar usuários com gostos similares
 * MATCH (u1:User)-[r1:REVIEWED]->(p:Product)<-[r2:REVIEWED]-(u2:User)
 * WHERE u1 <> u2 AND abs(r1.rating - r2.rating) <= 1
 * WITH u1, u2, count(p) as commonProducts
 * WHERE commonProducts > 3
 * RETURN u1, u2, commonProducts
 *
 * // Recomendar produtos baseado em usuários similares
 * MATCH (u1:User {email: 'user@email.com'})-[r1:REVIEWED]->(p1:Product)
 * MATCH (p1)<-[r2:REVIEWED]-(u2:User)-[r3:REVIEWED]->(p2:Product)
 * WHERE NOT (u1)-[:REVIEWED]->(p2) AND r3.rating >= 4
 * RETURN DISTINCT p2, avg(r3.rating) as avgRating, count(*) as recommendations
 * ORDER BY recommendations DESC, avgRating DESC
 *
 * 2. Análise de Tendências de Produtos:
 * MATCH (u:User)-[r:REVIEWED]->(p:Product)
 * WHERE r.createdAt > datetime() - duration({days: 7})
 * RETURN p.name, avg(r.rating) as weeklyRating, count(r) as reviewCount
 * ORDER BY reviewCount DESC, weeklyRating DESC
 *
 * 3. Detecção de Reviews Suspeitas:
 * // Usuários que avaliam muitos produtos em curto período
 * MATCH (u:User)-[r:REVIEWED]->(p:Product)
 * WHERE r.createdAt > datetime() - duration({hours: 1})
 * WITH u, count(r) as reviewCount
 * WHERE reviewCount > 10
 * RETURN u.email, reviewCount
 *
 * 4. Correlação entre Compra e Review:
 * MATCH (u:User)-[:PLACED]->(o:Order)-[:CONTAINS]->(p:Product)
 * OPTIONAL MATCH (u)-[r:REVIEWED]->(p)
 * RETURN p.name,
 *        count(DISTINCT o) as purchases,
 *        count(r) as reviews,
 *        toFloat(count(r)) / count(DISTINCT o) as reviewRate
 * ORDER BY reviewRate DESC
 *
 * 5. Produtos Mais Controversos (alta variação em ratings):
 * MATCH (u:User)-[r:REVIEWED]->(p:Product)
 * WITH p, collect(r.rating) as ratings
 * RETURN p.name,
 *        avg(ratings) as avgRating,
 *        stdev(ratings) as ratingStdDev
 * ORDER BY ratingStdDev DESC
 *
 * VANTAGENS DO MODELO DE GRAFO PARA REVIEWS:
 * - Recomendações personalizadas baseadas em usuários similares
 * - Análise de influência e credibilidade de reviewers
 * - Detecção de padrões e anomalias em reviews
 * - Correlação entre diferentes aspectos do comportamento do usuário
 * - Segmentação de clientes por preferências
 *
 * @see br.com.unipds.ordersystemneo4j.node.User
 * @see br.com.unipds.ordersystemneo4j.node.Product
 */
@RelationshipProperties
public class ProductReview {

    @Id
    @GeneratedValue
    private Long id;

    private Integer rating;

    private String comment;

    private LocalDateTime createdAt;

    @TargetNode
    private Product product;

    public ProductReview() {
        this.createdAt = LocalDateTime.now();
    }

    public ProductReview(Product product, Integer rating, String comment) {
        this();
        this.product = product;
        this.rating = rating;
        this.comment = comment;
    }

    // Getters e Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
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
        return "ProductReview{" +
                "id=" + id +
                ", rating=" + rating +
                ", comment='" + comment + '\'' +
                ", product=" + (product != null ? product.getName() : "null") +
                ", createdAt=" + createdAt +
                '}';
    }
}
