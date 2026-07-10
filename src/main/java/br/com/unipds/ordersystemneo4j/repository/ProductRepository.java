package br.com.unipds.ordersystemneo4j.repository;

import br.com.unipds.ordersystemneo4j.node.Product;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository para operações com o node Product.
 *
 * CONCEITO DEMONSTRADO: ANÁLISE DE DADOS COM CYPHER
 *
 * Queries Cypher permitem análises complexas sobre produtos e seus
 * relacionamentos, incluindo recomendações, análise de vendas e reviews.
 */
@Repository
public interface ProductRepository extends Neo4jRepository<Product, Long> {

    /**
     * Busca produtos por nome (derived query).
     */
    List<Product> findByNameContainingIgnoreCase(String name);

    /**
     * Busca produtos mais vendidos.
     *
     * QUERY CYPHER:
     * MATCH (:Order)-[c:CONTAINS]->(p:Product)
     * RETURN p, sum(c.quantity) as totalSold
     * ORDER BY totalSold DESC
     * LIMIT $limit
     *
     * Análise: Soma as quantidades de todos os relacionamentos CONTAINS
     * que apontam para cada produto, ordenando pelos mais vendidos.
     */
    @Query("""
            MATCH (:Order)-[c:CONTAINS]->(p:Product)
            WITH p, sum(c.quantity) as totalSold
            ORDER BY totalSold DESC
            LIMIT $limit
            RETURN p
            """)
    List<Product> findTopSellingProducts(@Param("limit") Integer limit);

    /**
     * Busca produtos frequentemente comprados juntos.
     *
     * QUERY CYPHER:
     * MATCH (p1:Product)<-[:CONTAINS]-(o:Order)-[:CONTAINS]->(p2:Product)
     * WHERE id(p1) = $productId AND p1 <> p2
     * RETURN p2, count(o) as frequency
     * ORDER BY frequency DESC
     * LIMIT $limit
     *
     * Análise: Encontra produtos que aparecem nos mesmos pedidos
     * que o produto especificado (market basket analysis).
     */
    @Query("""
            MATCH (p1:Product)<-[:CONTAINS]-(o:Order)-[:CONTAINS]->(p2:Product)
            WHERE id(p1) = $productId AND p1 <> p2
            RETURN p2, count(o) as frequency
            ORDER BY frequency DESC
            LIMIT $limit
            """)
    List<Product> findFrequentlyBoughtTogether(@Param("productId") Long productId,
                                               @Param("limit") Integer limit);

    /**
     * Busca produtos recomendados baseado em compras de usuários similares.
     *
     * QUERY CYPHER:
     * MATCH (u1:User)-[:PLACED]->(:Order)-[:CONTAINS]->(p1:Product)
     * WHERE id(u1) = $userId
     * MATCH (u2:User)-[:PLACED]->(:Order)-[:CONTAINS]->(p1)
     * MATCH (u2)-[:PLACED]->(:Order)-[:CONTAINS]->(p2:Product)
     * WHERE NOT (u1)-[:PLACED]->(:Order)-[:CONTAINS]->(p2)
     * RETURN p2, count(DISTINCT u2) as recommendations
     * ORDER BY recommendations DESC
     * LIMIT $limit
     *
     * Análise: Encontra produtos comprados por usuários que compraram
     * os mesmos produtos que o usuário atual (collaborative filtering).
     */
    @Query("""
            MATCH (u1:User)-[:PLACED]->(:Order)-[:CONTAINS]->(p1:Product)
            WHERE id(u1) = $userId
            MATCH (u2:User)-[:PLACED]->(:Order)-[:CONTAINS]->(p1)
            MATCH (u2)-[:PLACED]->(:Order)-[:CONTAINS]->(p2:Product)
            WHERE NOT (u1)-[:PLACED]->(:Order)-[:CONTAINS]->(p2)
            RETURN p2, count(DISTINCT u2) as recommendations
            ORDER BY recommendations DESC
            LIMIT $limit
            """)
    List<Product> findRecommendedProducts(@Param("userId") Long userId,
                                          @Param("limit") Integer limit);

    /**
     * Calcula receita total por produto.
     *
     * QUERY CYPHER:
     * MATCH (:Order {status: 'PAID'})-[c:CONTAINS]->(p:Product)
     * RETURN p, sum(c.subtotal) as revenue
     * ORDER BY revenue DESC
     * LIMIT $limit
     */
    @Query("""
            MATCH (o:Order)-[c:CONTAINS]->(p:Product)
            WHERE o.status = 'PAID'
            WITH p, sum(toFloat(c.subtotal)) as revenue
            ORDER BY revenue DESC
            LIMIT $limit
            RETURN p
            """)
    List<Product> findTopRevenueProducts(@Param("limit") Integer limit);

    /**
     * Busca produtos em estoque baixo.
     */
    @Query("""
            MATCH (p:Product)
            WHERE p.stock < $threshold
            RETURN p
            ORDER BY p.stock ASC
            """)
    List<Product> findLowStockProducts(@Param("threshold") Integer threshold);
}
