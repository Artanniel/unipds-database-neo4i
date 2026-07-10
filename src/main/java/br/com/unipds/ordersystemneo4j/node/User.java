package br.com.unipds.ordersystemneo4j.node;

import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Node User no Neo4j.
 *
 * CONCEITO DEMONSTRADO: GRAFO DE RELACIONAMENTOS
 *
 * No Neo4j, os usuários são nós (nodes) que se conectam a outros nós através
 * de relacionamentos (relationships). Isso permite navegação eficiente e
 * queries complexas sobre a rede de conexões.
 *
 * MODELO DE GRAFO:
 *
 * (User)-[:PLACED]->(Order)-[:CONTAINS]->(Product)
 * (User)-[:REVIEWED {rating, comment}]->(Product)
 *
 * VANTAGENS DO GRAFO:
 * - Navegação natural entre entidades relacionadas
 * - Queries eficientes para encontrar padrões de compra
 * - Recomendações baseadas em relacionamentos
 * - Análise de comportamento de usuários
 *
 * EXEMPLOS DE QUERIES CYPHER:
 *
 * 1. Encontrar produtos comprados por um usuário:
 * MATCH (u:User {email: 'user@email.com'})-[:PLACED]->(o:Order)-[:CONTAINS]->(p:Product)
 * RETURN p
 *
 * 2. Encontrar usuários que compraram produtos similares:
 * MATCH (u1:User)-[:PLACED]->(:Order)-[:CONTAINS]->(p:Product)<-[:CONTAINS]-(:Order)<-[:PLACED]-(u2:User)
 * WHERE u1.id <> u2.id
 * RETURN DISTINCT u2
 *
 * 3. Produtos mais bem avaliados por usuários que compraram X:
 * MATCH (u:User)-[:PLACED]->(:Order)-[:CONTAINS]->(p1:Product {name: 'Produto X'})
 * MATCH (u)-[:REVIEWED]->(p2:Product)
 * WHERE p1 <> p2
 * RETURN p2, avg(r.rating) as avgRating
 * ORDER BY avgRating DESC
 *
 * @see br.com.unipds.ordersystemneo4j.node.Order
 * @see br.com.unipds.ordersystemneo4j.node.Product
 */
@Node
public class User {

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    private String email;

    private LocalDateTime createdAt;

    /**
     * Relacionamento com pedidos criados pelo usuário.
     * O relacionamento PLACED conecta User -> Order
     */
    @Relationship(type = "PLACED", direction = Relationship.Direction.OUTGOING)
    private Set<Order> orders = new HashSet<>();

    public User() {
        this.createdAt = LocalDateTime.now();
    }

    public User(String name, String email) {
        this();
        this.name = name;
        this.email = email;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Set<Order> getOrders() {
        return orders;
    }

    public void setOrders(Set<Order> orders) {
        this.orders = orders;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
