package br.com.unipds.ordersystemneo4j.repository;

import br.com.unipds.ordersystemneo4j.node.User;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository para operações com o node User.
 *
 * CONCEITO DEMONSTRADO: QUERIES CYPHER CUSTOMIZADAS
 *
 * Spring Data Neo4j fornece métodos básicos de CRUD, mas também permite
 * queries Cypher customizadas para operações mais complexas usando @Query.
 *
 * EXEMPLOS DE QUERIES CYPHER:
 *
 * 1. Derived Query Methods (Spring Data gera automaticamente):
 * - findByEmail -> MATCH (u:User {email: $email}) RETURN u
 * - findByNameContaining -> MATCH (u:User) WHERE u.name CONTAINS $name RETURN u
 *
 * 2. Custom Queries com @Query:
 * - Controle total sobre a query Cypher
 * - Permite queries complexas com múltiplos relacionamentos
 * - Otimização de performance
 */
@Repository
public interface UserRepository extends Neo4jRepository<User, Long> {

    /**
     * Busca usuário por email (derived query method).
     * Spring Data Neo4j gera automaticamente a query Cypher.
     */
    Optional<User> findByEmail(String email);

    /**
     * Busca usuário com todos os seus pedidos e itens.
     *
     * QUERY CYPHER:
     * MATCH (u:User)-[:PLACED]->(o:Order)-[c:CONTAINS]->(p:Product)
     * WHERE u.id = $userId
     * RETURN u, collect(o), collect(c), collect(p)
     *
     * Esta query retorna o usuário com todos os relacionamentos carregados,
     * evitando o problema N+1 de queries.
     */
    @Query("""
            MATCH (u:User)
            WHERE id(u) = $userId
            OPTIONAL MATCH (u)-[:PLACED]->(o:Order)-[c:CONTAINS]->(p:Product)
            RETURN u, collect(o), collect(c), collect(p)
            """)
    Optional<User> findByIdWithOrders(@Param("userId") Long userId);

    /**
     * Busca usuários que compraram um produto específico.
     *
     * QUERY CYPHER:
     * MATCH (u:User)-[:PLACED]->(:Order)-[:CONTAINS]->(p:Product)
     * WHERE id(p) = $productId
     * RETURN DISTINCT u
     */
    @Query("""
            MATCH (u:User)-[:PLACED]->(:Order)-[:CONTAINS]->(p:Product)
            WHERE id(p) = $productId
            RETURN DISTINCT u
            """)
    List<User> findUsersByProductPurchased(@Param("productId") Long productId);

    /**
     * Busca usuários com padrões de compra similares.
     *
     * QUERY CYPHER:
     * MATCH (u1:User)-[:PLACED]->(:Order)-[:CONTAINS]->(p:Product)
     *       <-[:CONTAINS]-(:Order)<-[:PLACED]-(u2:User)
     * WHERE id(u1) = $userId AND u1 <> u2
     * WITH u2, count(DISTINCT p) as commonProducts
     * WHERE commonProducts >= $minCommonProducts
     * RETURN u2
     * ORDER BY commonProducts DESC
     */
    @Query("""
            MATCH (u1:User)-[:PLACED]->(:Order)-[:CONTAINS]->(p:Product)
                  <-[:CONTAINS]-(:Order)<-[:PLACED]-(u2:User)
            WHERE id(u1) = $userId AND u1 <> u2
            WITH u2, count(DISTINCT p) as commonProducts
            WHERE commonProducts >= $minCommonProducts
            RETURN u2
            ORDER BY commonProducts DESC
            """)
    List<User> findSimilarUsers(@Param("userId") Long userId,
                                @Param("minCommonProducts") Integer minCommonProducts);
}
