package br.com.unipds.ordersystemneo4j;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;

/**
 * Aplicação Spring Boot com Neo4j.
 *
 * CONCEITO DEMONSTRADO: ORDEM DE SISTEMA COM BANCO DE DADOS DE GRAFO
 *
 * Esta aplicação demonstra o uso do Neo4j, um banco de dados de grafos,
 * para modelar um sistema de pedidos (order system).
 *
 * POR QUE NEO4J PARA ORDER SYSTEMS?
 *
 * 1. Relacionamentos Naturais:
 *    - Usuários fazem pedidos
 *    - Pedidos contêm produtos
 *    - Usuários avaliam produtos
 *    - Tudo isso são relacionamentos naturais em um grafo
 *
 * 2. Queries Eficientes:
 *    - Encontrar produtos comprados juntos: 1 query Cypher
 *    - Recomendações baseadas em comportamento: navegação direta no grafo
 *    - Análise de padrões de compra: queries que seriam complexas em SQL
 *
 * 3. Performance:
 *    - Relacionamentos são cidadãos de primeira classe
 *    - Não há necessidade de JOINs custosos
 *    - Navegação no grafo é O(1) para relacionamentos
 *
 * MODELO DE DADOS:
 *
 * Nodes:
 * - User: Usuários do sistema
 * - Product: Produtos disponíveis
 * - Order: Pedidos realizados
 *
 * Relationships:
 * - User -[:PLACED]-> Order
 * - Order -[:CONTAINS {quantity, subtotal}]-> Product
 * - User -[:REVIEWED {rating, comment}]-> Product
 *
 * CASOS DE USO DEMONSTRADOS:
 *
 * 1. Recomendações de Produtos:
 *    - Baseadas em usuários com comportamento similar
 *    - Produtos frequentemente comprados juntos
 *
 * 2. Análise de Vendas:
 *    - Produtos mais vendidos
 *    - Receita por produto
 *    - Valor médio de pedidos por usuário
 *
 * 3. Detecção de Padrões:
 *    - Carrinhos abandonados
 *    - Clientes VIP
 *    - Produtos em baixo estoque
 *
 * COMPARAÇÃO COM OUTROS BANCOS:
 *
 * MySQL (Relacional):
 * + Transações ACID completas
 * + Consistência forte
 * - JOINs complexos para recomendações
 * - Performance degradada com muitos relacionamentos
 *
 * MongoDB (Documento):
 * + Schema flexível
 * + Boa para dados hierárquicos
 * - Relacionamentos não são naturais
 * - Necessidade de embedding ou referências
 *
 * Neo4j (Grafo):
 * + Relacionamentos naturais e eficientes
 * + Queries expressivas com Cypher
 * + Excelente para recomendações e análises
 * - Menos familiaridade com a tecnologia
 * - Escalabilidade horizontal mais complexa
 *
 * @see br.com.unipds.ordersystemneo4j.node.User
 * @see br.com.unipds.ordersystemneo4j.node.Product
 * @see br.com.unipds.ordersystemneo4j.node.Order
 */
@SpringBootApplication
@EnableNeo4jRepositories
public class OrdersystemNeo4jApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrdersystemNeo4jApplication.class, args);
    }

}
