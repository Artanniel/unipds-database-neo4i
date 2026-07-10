# OrderSystem - Neo4j

Sistema de pedidos utilizando Neo4j como banco de dados de grafos, demonstrando o poder dos relacionamentos nativos para análise de padrões de compra, recomendações e navegação eficiente entre entidades.

## Screenshots

![Screenshot 1](src/main/resources/images/Screenshot%20from%202026-07-10%2001-03-30.png)
![Screenshot 2](src/main/resources/images/Screenshot%20from%202026-07-10%2001-05-10.png)
![Screenshot 3](src/main/resources/images/Screenshot%20from%202026-07-10%2001-06-01.png)
![Screenshot 4](src/main/resources/images/Screenshot%20from%202026-07-10%2001-11-03.png)
![Screenshot 5](src/main/resources/images/Screenshot%20from%202026-07-10%2001-26-28.png)
![Screenshot 6](src/main/resources/images/Screenshot%20from%202026-07-10%2001-27-04.png)
![Screenshot 7](src/main/resources/images/Screenshot%20from%202026-07-10%2001-27-25.png)
![Screenshot 8](src/main/resources/images/Screenshot%20from%202026-07-10%2002-09-18.png)


## Tecnologias Utilizadas

- **Spring Boot 3.5.7** - Framework principal
- **Spring Data Neo4j** - Persistência e queries
- **Neo4j 5.25.1** - Banco de dados de grafos
- **Docker Compose** - Orquestração de containers
- **Java 21** - Linguagem de programação
- **Maven** - Gerenciamento de dependências
- **HTML/CSS/JS** - Dashboard frontend integrado (Vanilla)

## Estrutura do Projeto

```
src/main/java/br/com/unipds/ordersystemneo4j/
├── node/
│   ├── User.java                 # Nó de usuários
│   ├── Product.java              # Nó de produtos
│   └── Order.java                # Nó de pedidos
├── relationship/
│   ├── OrderItem.java            # Relacionamento CONTAINS (Order->Product)
│   └── ProductReview.java        # Relacionamento REVIEWED (User->Product)
├── repository/
│   ├── UserRepository.java       # Queries customizadas de usuários
│   ├── ProductRepository.java    # Queries customizadas de produtos
│   └── OrderRepository.java      # Queries customizadas de pedidos
├── service/
│   ├── UserService.java          # Lógica de negócio de usuários
│   ├── ProductService.java       # Lógica de negócio de produtos
│   └── OrderService.java         # Lógica de negócio de pedidos
├── controller/
│   ├── UserController.java       # API REST de usuários
│   ├── ProductController.java    # API REST de produtos
│   └── OrderController.java      # API REST de pedidos
├── dto/
│   ├── UserRequest.java          # DTO para criar/atualizar usuário
│   ├── ProductRequest.java       # DTO para criar/atualizar produto
│   ├── OrderRequest.java         # DTO para criar pedido
│   ├── OrderItemRequest.java     # DTO para item do pedido
│   └── ProductReviewRequest.java # DTO para avaliação de produto
└── enums/
    └── OrderStatus.java          # Status do pedido (CREATED, PAID, CANCELLED)
```

## Modelagem em Grafos do Neo4j

### Conceito Demonstrado: GRAPH-FIRST DATA MODELING

Diferente dos bancos relacionais que usam tabelas e JOINs, o Neo4j modela dados como **nós (nodes)** e **relacionamentos (relationships)** que formam um grafo. Isso torna a navegação entre entidades extremamente eficiente.

### Diferenças Fundamentais

| Aspecto | MySQL/Relacional | Neo4j |
|---------|------------------|-------|
| **Estrutura** | Tabelas com linhas e colunas | Nós e relacionamentos |
| **Relacionamentos** | Foreign Keys + JOINs caros | Relacionamentos nativos (O(1)) |
| **Navegação** | JOINs múltiplos degradam performance | Traversal eficiente em qualquer profundidade |
| **Queries** | SQL com JOINs complexos | Cypher com pattern matching |
| **Schema** | Rígido (DDL) | Flexível (schema-optional) |
| **Escalabilidade** | Vertical principalmente | Horizontal (causal clustering) |
| **Uso Ideal** | Transações ACID, reports | Relacionamentos complexos, recomendações |
| **Performance** | Degrada com JOINs profundos | Constante independente da profundidade |

## Modelo de Grafo

### Visualização do Grafo

```
(João:User)-[:PLACED]->(Order1:Order)-[:CONTAINS {quantity: 2, subtotal: 199.90}]->(Notebook:Product)
                                     └[:CONTAINS {quantity: 1, subtotal: 49.90}]->(Mouse:Product)

(João:User)-[:REVIEWED {rating: 5, comment: "Excelente!"}]->(Notebook:Product)

(Maria:User)-[:PLACED]->(Order2:Order)-[:CONTAINS]->(Notebook:Product)
```

### Nós (Nodes)

#### 1. User (Usuário)

```java
@Node
public class User {
    @Id @GeneratedValue
    private Long id;
    private String name;
    private String email;
    private LocalDateTime createdAt;

    @Relationship(type = "PLACED", direction = OUTGOING)
    private Set<Order> orders;
}
```

**Conceito**: Usuários são nós centrais que criam pedidos e avaliam produtos.

**Relacionamentos**:
- `PLACED` → Order (usuário fez um pedido)
- `REVIEWED` → Product (usuário avaliou um produto)

#### 2. Product (Produto)

```java
@Node
public class Product {
    @Id @GeneratedValue
    private Long id;
    private String name;
    private BigDecimal price;
    private Integer stock;
    private LocalDateTime createdAt;
}
```

**Conceito**: Produtos são nós que se conectam a pedidos através de relacionamentos CONTAINS.

**Relacionamentos**:
- `CONTAINS` ← Order (produto está em um pedido)
- `REVIEWED` ← User (produto foi avaliado)

#### 3. Order (Pedido)

```java
@Node
public class Order {
    @Id @GeneratedValue
    private Long id;
    private BigDecimal total;
    private OrderStatus status; // CREATED, PAID, CANCELLED
    private LocalDateTime createdAt;

    @Relationship(type = "CONTAINS", direction = OUTGOING)
    private List<OrderItem> items;
}
```

**Conceito**: Pedidos conectam usuários a produtos, formando o histórico de compras.

**Relacionamentos**:
- `PLACED` ← User (usuário criou o pedido)
- `CONTAINS` → Product (pedido contém produtos)

### Relacionamentos (Relationships)

#### 1. PLACED (User → Order)

```cypher
(User)-[:PLACED]->(Order)
```

**Significado**: Usuário criou/realizou um pedido.

**Propriedades**: Nenhuma (o timestamp está no Order.createdAt)

#### 2. CONTAINS (Order → Product)

```cypher
(Order)-[:CONTAINS {quantity: 2, subtotal: 199.90, createdAt: ...}]->(Product)
```

**Significado**: Pedido contém produto (item do pedido).

**Propriedades**:
- `quantity`: Quantidade comprada
- `subtotal`: Valor total do item (quantidade × preço unitário)
- `createdAt`: Data/hora da adição ao pedido

**Vantagem**: Relacionamento com propriedades elimina a necessidade de uma entidade intermediária `OrderItem`.

#### 3. REVIEWED (User → Product)

```cypher
(User)-[:REVIEWED {rating: 5, comment: "Excelente!", createdAt: ...}]->(Product)
```

**Significado**: Usuário avaliou/revisou o produto.

**Propriedades**:
- `rating`: Nota de 1 a 5
- `comment`: Comentário sobre o produto
- `createdAt`: Data/hora da avaliação

## Conceitos Neo4j Demonstrados

### 1. Relacionamentos Nativos (O(1))

No Neo4j, atravessar relacionamentos é O(1) - tempo constante, não importa o tamanho do banco.

**MySQL (Join pesado)**:
```sql
-- Performance degrada com o crescimento da tabela
SELECT o.*, u.name, p.name
FROM orders o
JOIN users u ON o.user_id = u.id
JOIN order_items oi ON oi.order_id = o.id
JOIN products p ON oi.product_id = p.id
WHERE u.id = 123;
```

**Neo4j (Traversal eficiente)**:
```cypher
-- Performance constante, independente do tamanho
MATCH (u:User)-[:PLACED]->(o:Order)-[:CONTAINS]->(p:Product)
WHERE u.id = 123
RETURN u, o, p
```

### 2. Pattern Matching com Cypher

Cypher é declarativo e expressivo para descrever padrões de grafo.

**Exemplo**: Produtos frequentemente comprados juntos
```cypher
MATCH (p1:Product)<-[:CONTAINS]-(o:Order)-[:CONTAINS]->(p2:Product)
WHERE id(p1) < id(p2)
RETURN p1.name, p2.name, count(o) as frequency
ORDER BY frequency DESC
LIMIT 10
```

**No MySQL**: Precisaria de self-join complexo e subqueries.

### 3. Relacionamentos com Propriedades

```java
@RelationshipProperties
public class OrderItem {
    @Id @GeneratedValue
    private Long id;
    private Integer quantity;
    private BigDecimal subtotal;
    private LocalDateTime createdAt;

    @TargetNode
    private Product product;
}
```

**Conceito**: Relacionamentos podem ter propriedades, eliminando entidades intermediárias.

**Comparação**:
- **MySQL**: Tabela `order_items` com FKs para `orders` e `products`
- **Neo4j**: Relacionamento `CONTAINS` com propriedades (mais natural)

### 4. Queries de Recomendação

**Sistema de Recomendação Colaborativo**:
```cypher
// Recomendar produtos baseado em usuários com padrão similar
MATCH (u1:User {email: 'joao@email.com'})-[:PLACED]->(:Order)-[:CONTAINS]->(p:Product)
MATCH (u2:User)-[:PLACED]->(:Order)-[:CONTAINS]->(p)
MATCH (u2)-[:PLACED]->(:Order)-[:CONTAINS]->(rec:Product)
WHERE u1 <> u2
  AND NOT (u1)-[:PLACED]->(:Order)-[:CONTAINS]->(rec)
RETURN rec.name, count(*) as score
ORDER BY score DESC
LIMIT 10
```

**Conceito**: Navega pelo grafo para encontrar padrões de compra similares.

### 5. Análise de Padrões de Compra

**Market Basket Analysis**:
```cypher
// Produtos frequentemente comprados juntos
MATCH (p1:Product)<-[:CONTAINS]-(o:Order)-[:CONTAINS]->(p2:Product)
WHERE id(p1) < id(p2)
RETURN p1.name, p2.name, count(o) as frequency
ORDER BY frequency DESC
```

**Detecção de Carrinhos Abandonados**:
```cypher
// Pedidos criados mas não pagos há mais de 24 horas
MATCH (u:User)-[:PLACED]->(o:Order {status: 'CREATED'})
WHERE o.createdAt < datetime() - duration({hours: 24})
RETURN u.name, u.email, o.id, o.total, o.createdAt
ORDER BY o.total DESC
```

## Configuração do Neo4j

### application.yml

```yaml
spring:
  application:
    name: ordersystem-neo4j

  neo4j:
    uri: bolt://localhost:7687
    authentication:
      username: neo4j
      password: neo4jpassword

  data:
    neo4j:
      database: neo4j

server:
  port: 8080
```

### docker-compose.yml

```yaml
services:
  neo4j:
    image: neo4j:5.25.1
    container_name: ordersystem-neo4j
    environment:
      NEO4J_AUTH: neo4j/neo4jpassword
      NEO4J_PLUGINS: '["apoc"]'
      NEO4J_dbms_security_procedures_unrestricted: apoc.*
      NEO4J_dbms_memory_heap_initial__size: 512m
      NEO4J_dbms_memory_heap_max__size: 2G
    ports:
      - "7474:7474"  # HTTP (Browser)
      - "7687:7687"  # Bolt Protocol
    volumes:
      - neo4j-data:/data
      - neo4j-logs:/logs
      - neo4j-import:/var/lib/neo4j/import
      - neo4j-plugins:/plugins
    healthcheck:
      test: ["CMD", "cypher-shell", "-u", "neo4j", "-p", "neo4jpassword", "RETURN 1"]
      interval: 10s
      timeout: 5s
      retries: 5
```

## Como Executar

### 1. Subir Neo4j via Docker Compose

```bash
docker-compose up -d
```

Isso irá criar:
- Container Neo4j 5.25.1
- Porta 7474 para Browser UI
- Porta 7687 para Bolt protocol
- Plugin APOC para funções avançadas
- Volumes persistentes

### 2. Verificar saúde do container

```bash
# Verificar status
docker-compose ps

# Logs do Neo4j
docker-compose logs neo4j

# Testar conectividade
docker exec ordersystem-neo4j cypher-shell -u neo4j -p neo4jpassword "RETURN 1"
```

### 3. Acessar Neo4j Browser

Abra http://localhost:7474 no navegador.

**Credenciais**:
- Usuário: `neo4j`
- Senha: `neo4jpassword`

### 4. (Opcional) Carregar Dados Iniciais

```bash
# Via linha de comando
docker exec -i ordersystem-neo4j cypher-shell -u neo4j -p neo4jpassword < init-data.cypher

# Ou copie e cole o conteúdo de init-data.cypher no Neo4j Browser
```

### 5. Executar a aplicação

```bash
# Linux/Mac
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run

# Ou via Maven
mvn spring-boot:run
```

A aplicação estará disponível em http://localhost:8080

### 6. Dashboard de Performance (Frontend Integrado)

Acesse o painel web para visualizar o inventário, testar as métricas de latência e gerenciar os produtos de forma visual.
Abra o navegador em: **http://localhost:8080/index.html**

### 7. Verificar dados no Neo4j Browser

```cypher
// Visualizar todos os nós e relacionamentos (limite de 25)
MATCH (n) RETURN n LIMIT 25

// Contar nós por tipo
MATCH (u:User) RETURN count(u) as users
MATCH (p:Product) RETURN count(p) as products
MATCH (o:Order) RETURN count(o) as orders

// Visualizar grafo de pedidos
MATCH path = (u:User)-[:PLACED]->(o:Order)-[:CONTAINS]->(p:Product)
RETURN path LIMIT 10

// Ver todos os pedidos de um usuário
MATCH (u:User {email: 'joao@email.com'})-[:PLACED]->(o:Order)
RETURN u, o

// Ver produtos comprados juntos
MATCH (p1:Product)<-[:CONTAINS]-(o:Order)-[:CONTAINS]->(p2:Product)
WHERE id(p1) < id(p2)
RETURN p1.name, p2.name, count(o) as frequency
ORDER BY frequency DESC
```

## API REST

### Endpoints Disponíveis

#### Users (Usuários)

| Método | Endpoint | Descrição | Exemplo |
|--------|----------|-----------|---------|
| **GET** | `/api/users` | Lista todos os usuários | - |
| **GET** | `/api/users/{id}` | Busca usuário por ID | 1 |
| **GET** | `/api/users/{id}/with-orders` | Busca usuário com pedidos | 1 |
| **GET** | `/api/users/email/{email}` | Busca usuário por email | joao@email.com |
| **GET** | `/api/users/by-product/{productId}` | Usuários que compraram produto | 1 |
| **GET** | `/api/users/{id}/similar?minCommonProducts=3` | Usuários com padrão similar | 1 |
| **POST** | `/api/users` | Cria novo usuário | Ver exemplo abaixo |
| **PUT** | `/api/users/{id}` | Atualiza usuário | Ver exemplo abaixo |
| **DELETE** | `/api/users/{id}` | Deleta usuário | 1 |

#### Products (Produtos)

| Método | Endpoint | Descrição | Exemplo |
|--------|----------|-----------|---------|
| **GET** | `/api/products` | Lista todos os produtos | - |
| **GET** | `/api/products/{id}` | Busca produto por ID | 1 |
| **GET** | `/api/products/search?name={name}` | Busca produtos por nome | Notebook |
| **GET** | `/api/products/top-selling?limit=10` | Produtos mais vendidos | - |
| **GET** | `/api/products/{id}/frequently-bought-together?limit=5` | Produtos comprados juntos | 1 |
| **GET** | `/api/products/recommendations?userId={id}&limit=10` | Recomendações para usuário | 1 |
| **GET** | `/api/products/top-revenue?limit=10` | Produtos com maior receita | - |
| **GET** | `/api/products/low-stock?threshold=10` | Produtos com estoque baixo | - |
| **POST** | `/api/products` | Cria novo produto | Ver exemplo abaixo |
| **PUT** | `/api/products/{id}` | Atualiza produto | Ver exemplo abaixo |
| **DELETE** | `/api/products/{id}` | Deleta produto | 1 |

#### Orders (Pedidos)

| Método | Endpoint | Descrição | Exemplo |
|--------|----------|-----------|---------|
| **GET** | `/api/orders` | Lista todos os pedidos | - |
| **GET** | `/api/orders/{id}` | Busca pedido por ID | 1 |
| **GET** | `/api/orders/user/{userId}` | Pedidos de um usuário | 1 |
| **GET** | `/api/orders/status/{status}` | Pedidos por status | CREATED, PAID, CANCELLED |
| **GET** | `/api/orders/high-value?minTotal=1000` | Pedidos de alto valor | - |
| **GET** | `/api/orders/abandoned-carts?hours=24` | Carrinhos abandonados | - |
| **GET** | `/api/orders/analytics/average-value` | Valor médio por usuário | - |
| **GET** | `/api/orders/analytics/top-selling-period?startDate=X&endDate=Y&limit=10` | Mais vendidos no período | - |
| **GET** | `/api/orders/analytics/sales-by-status` | Estatísticas por status | - |
| **GET** | `/api/orders/analytics/vip-customers?minOrders=5` | Clientes VIP | - |
| **POST** | `/api/orders` | Cria novo pedido | Ver exemplo abaixo |
| **POST** | `/api/orders/{id}/pay` | Marcar como pago | 1 |
| **POST** | `/api/orders/{id}/cancel` | Cancelar pedido | 1 |
| **PATCH** | `/api/orders/{id}/status?status={status}` | Atualizar status | PAID |
| **DELETE** | `/api/orders/{id}` | Deleta pedido | 1 |

### Exemplos de Requisições

#### 1. Criar Usuário

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "João Silva",
    "email": "joao@email.com"
  }'
```

#### 2. Criar Produto

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "MacBook Pro M3",
    "price": 12999.00,
    "stock": 10
  }'
```

#### 3. Criar Pedido

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "items": [
      {
        "productId": 1,
        "quantity": 2
      },
      {
        "productId": 2,
        "quantity": 1
      }
    ]
  }'
```

#### 4. Buscar pedidos de um usuário

```bash
curl http://localhost:8080/api/orders/user/1
```

#### 5. Buscar produtos mais vendidos

```bash
curl http://localhost:8080/api/products/top-selling?limit=10
```

#### 6. Buscar produtos comprados juntos

```bash
curl http://localhost:8080/api/products/1/frequently-bought-together?limit=5
```

#### 7. Buscar recomendações para usuário

```bash
curl "http://localhost:8080/api/products/recommendations?userId=1&limit=10"
```

#### 8. Marcar pedido como pago

```bash
curl -X POST http://localhost:8080/api/orders/1/pay
```

#### 9. Buscar carrinhos abandonados

```bash
curl "http://localhost:8080/api/orders/abandoned-carts?hours=24"
```

#### 10. Buscar clientes VIP

```bash
curl "http://localhost:8080/api/orders/analytics/vip-customers?minOrders=5"
```

## Queries Cypher Avançadas

### 1. Buscar Histórico Completo de Compras

```cypher
MATCH path = (u:User {email: 'joao@email.com'})-[:PLACED]->(o:Order)-[:CONTAINS]->(p:Product)
RETURN path
```

### 2. Produtos Mais Vendidos

```cypher
MATCH (:Order)-[c:CONTAINS]->(p:Product)
RETURN p.name, sum(c.quantity) as totalSold, sum(c.subtotal) as revenue
ORDER BY totalSold DESC
LIMIT 10
```

### 3. Produtos Frequentemente Comprados Juntos (Market Basket)

```cypher
MATCH (p1:Product)<-[:CONTAINS]-(o:Order)-[:CONTAINS]->(p2:Product)
WHERE id(p1) < id(p2)
RETURN p1.name, p2.name, count(o) as frequency
ORDER BY frequency DESC
LIMIT 10
```

### 4. Sistema de Recomendação (Collaborative Filtering)

```cypher
// Recomendar produtos baseado em usuários com padrões similares
MATCH (u1:User {email: 'joao@email.com'})-[:PLACED]->(:Order)-[:CONTAINS]->(p:Product)
MATCH (u2:User)-[:PLACED]->(:Order)-[:CONTAINS]->(p)
MATCH (u2)-[:PLACED]->(:Order)-[:CONTAINS]->(rec:Product)
WHERE u1 <> u2
  AND NOT (u1)-[:PLACED]->(:Order)-[:CONTAINS]->(rec)
RETURN rec.name, count(*) as score
ORDER BY score DESC
LIMIT 10
```

### 5. Usuários com Padrão de Compra Similar

```cypher
MATCH (u1:User {id: 1})-[:PLACED]->(:Order)-[:CONTAINS]->(p:Product)<-[:CONTAINS]-(:Order)<-[:PLACED]-(u2:User)
WHERE u1 <> u2
WITH u1, u2, count(DISTINCT p) as commonProducts
WHERE commonProducts >= 3
RETURN u2.name, u2.email, commonProducts
ORDER BY commonProducts DESC
```

### 6. Valor Médio de Pedidos por Usuário

```cypher
MATCH (u:User)-[:PLACED]->(o:Order {status: 'PAID'})
RETURN u.name,
       avg(o.total) as avgOrderValue,
       count(o) as orderCount,
       sum(o.total) as totalSpent
ORDER BY avgOrderValue DESC
```

### 7. Análise de Carrinhos Abandonados

```cypher
MATCH (u:User)-[:PLACED]->(o:Order {status: 'CREATED'})
WHERE o.createdAt < datetime() - duration({hours: 24})
RETURN u.name, u.email, o.id, o.total, o.createdAt
ORDER BY o.total DESC
```

### 8. Detecção de Padrões Anormais (Possível Fraude)

```cypher
MATCH (u:User)-[:PLACED]->(o:Order)
WHERE o.createdAt > datetime() - duration({hours: 1})
WITH u, count(o) as orderCount, sum(o.total) as totalSpent
WHERE orderCount > 5 AND totalSpent > 5000
RETURN u.name, u.email, orderCount, totalSpent
ORDER BY totalSpent DESC
```

### 9. Produtos Mais Bem Avaliados

```cypher
MATCH (u:User)-[r:REVIEWED]->(p:Product)
RETURN p.name,
       avg(r.rating) as avgRating,
       count(r) as reviewCount
ORDER BY avgRating DESC, reviewCount DESC
LIMIT 10
```

### 10. Análise de Coorte - Clientes VIP

```cypher
MATCH (u:User)-[:PLACED]->(o:Order {status: 'PAID'})
WITH u, count(o) as orderCount, sum(o.total) as totalSpent
WHERE orderCount >= 5
RETURN u.name, u.email, orderCount, totalSpent
ORDER BY totalSpent DESC
```

### 11. Produtos com Baixo Estoque e Alta Demanda

```cypher
MATCH (:Order)-[c:CONTAINS]->(p:Product)
WHERE p.stock < 10
WITH p, sum(c.quantity) as totalSold
RETURN p.name, p.stock, totalSold
ORDER BY totalSold DESC
```

### 12. Caminho Mais Curto entre Usuários (Six Degrees)

```cypher
MATCH path = shortestPath(
  (u1:User {email: 'joao@email.com'})-[*]-(u2:User {email: 'maria@email.com'})
)
RETURN path
```

## Neo4j vs Outros Bancos de Dados

### Comparação Técnica

| Aspecto | Neo4j | MySQL | MongoDB | Cassandra |
|---------|-------|-------|---------|-----------|
| **Tipo** | Grafo | Relacional | Documento | Colunar |
| **Relacionamentos** | Nativos (O(1)) | Foreign Keys + JOINs | Referências ou Embedding | Denormalização |
| **Query Language** | Cypher | SQL | MQL | CQL |
| **Schema** | Flexível | Rígido | Flexível | Rígido |
| **ACID** | Sim | Sim | Sim (4.0+) | Tunável |
| **Escalabilidade** | Horizontal (Causal Clustering) | Vertical | Horizontal | Horizontal (Linear) |
| **Performance Joins** | Constante (O(1)) | Degrada com profundidade | Não nativo | Não suportado |
| **Recomendações** | Excelente | Limitado | Moderado | Fraco |
| **Time-Series** | Bom | Bom | Bom | Excelente |
| **Caso de Uso Ideal** | Relacionamentos complexos | Transações complexas | Documentos hierárquicos | Grandes volumes de escrita |

### Quando Usar Neo4j

#### ✅ Ideal Para:

1. **Sistemas de Recomendação**
   - E-commerce (produtos relacionados)
   - Streaming (filmes/músicas similares)
   - Redes sociais (pessoas que você pode conhecer)

2. **Análise de Redes Sociais**
   - Grafos de amizades
   - Influenciadores e comunidades
   - Detecção de fraude

3. **Grafos de Conhecimento**
   - Knowledge graphs
   - Ontologias
   - Sistemas de pesquisa semântica

4. **Análise de Dependências**
   - Árvores de dependências de software
   - Supply chain management
   - Network topology

5. **Pattern Detection**
   - Detecção de fraude financeira
   - Análise de comportamento
   - Investigações forenses

6. **Navegação Multi-hop**
   - Árvores organizacionais
   - Hierarquias de produtos
   - Navegação em menus profundos

#### ❌ Quando NÃO Usar:

1. **Grandes Volumes de Escrita**
   - IoT com milhões de eventos/segundo
   - Use Cassandra ou InfluxDB

2. **Queries Analíticas Complexas (OLAP)**
   - Data warehousing
   - Use ClickHouse ou Snowflake

3. **Dados Totalmente Independentes**
   - Logs simples sem relacionamentos
   - Use Elasticsearch ou MongoDB

4. **Transações Financeiras Críticas**
   - Banking systems com ACID extremo
   - Use PostgreSQL ou Oracle

### Exemplo Comparativo: Query de Recomendação

#### MySQL (Complexo e Lento)

```sql
-- 3 JOINs, performance degrada com crescimento
SELECT DISTINCT p3.name, COUNT(*) as relevance
FROM users u1
JOIN orders o1 ON u1.id = o1.user_id
JOIN order_items oi1 ON o1.id = oi1.order_id
JOIN products p1 ON oi1.product_id = p1.id
JOIN order_items oi2 ON p1.id = oi2.product_id AND oi2.order_id != o1.id
JOIN orders o2 ON oi2.order_id = o2.id
JOIN users u2 ON o2.user_id = u2.id AND u2.id != u1.id
JOIN orders o3 ON u2.id = o3.user_id
JOIN order_items oi3 ON o3.id = oi3.order_id
JOIN products p3 ON oi3.product_id = p3.id
WHERE u1.email = 'joao@email.com'
  AND NOT EXISTS (
    SELECT 1 FROM orders o4
    JOIN order_items oi4 ON o4.id = oi4.order_id
    WHERE o4.user_id = u1.id AND oi4.product_id = p3.id
  )
GROUP BY p3.id, p3.name
ORDER BY relevance DESC
LIMIT 10;
```

#### Neo4j (Simples e Rápido)

```cypher
-- Performance constante, independente do tamanho do grafo
MATCH (u1:User {email: 'joao@email.com'})-[:PLACED]->(:Order)-[:CONTAINS]->(p:Product)
MATCH (u2:User)-[:PLACED]->(:Order)-[:CONTAINS]->(p)
MATCH (u2)-[:PLACED]->(:Order)-[:CONTAINS]->(rec:Product)
WHERE u1 <> u2
  AND NOT (u1)-[:PLACED]->(:Order)-[:CONTAINS]->(rec)
RETURN rec.name, count(*) as score
ORDER BY score DESC
LIMIT 10
```

**Performance**:
- MySQL: O(n²) ou pior com múltiplos JOINs
- Neo4j: O(d) onde d é a profundidade do grafo (constante)

## Comandos Úteis Neo4j

### Conectar ao Cypher Shell

```bash
# Via Docker
docker exec -it ordersystem-neo4j cypher-shell -u neo4j -p neo4jpassword

# Local (se instalado)
cypher-shell -u neo4j -p neo4jpassword
```

### Queries Básicas de Manutenção

```cypher
// Ver todos os labels (tipos de nós)
CALL db.labels()

// Ver todos os tipos de relacionamentos
CALL db.relationshipTypes()

// Contar nós por tipo
MATCH (n:User) RETURN count(n) as users
MATCH (n:Product) RETURN count(n) as products
MATCH (n:Order) RETURN count(n) as orders

// Ver índices e constraints
CALL db.indexes()
CALL db.constraints()

// Estatísticas do banco
CALL dbms.queryJmx("org.neo4j:instance=kernel#0,name=Store sizes")

// Limpar todo o banco (CUIDADO!)
MATCH (n) DETACH DELETE n

// Ver tamanho do banco
MATCH (n) RETURN count(n) as totalNodes
MATCH ()-[r]->() RETURN count(r) as totalRelationships
```

### Criar Índices e Constraints

```cypher
// Criar constraint de unicidade (também cria índice)
CREATE CONSTRAINT user_email_unique IF NOT EXISTS
FOR (u:User) REQUIRE u.email IS UNIQUE

// Criar índices para buscas rápidas
CREATE INDEX user_name_index IF NOT EXISTS
FOR (u:User) ON (u.name)

CREATE INDEX product_name_index IF NOT EXISTS
FOR (p:Product) ON (p.name)

CREATE INDEX order_status_index IF NOT EXISTS
FOR (o:Order) ON (o.status)

// Criar índice composto
CREATE INDEX order_status_date IF NOT EXISTS
FOR (o:Order) ON (o.status, o.createdAt)

// Remover índice
DROP INDEX user_name_index IF EXISTS
```

### Análise de Performance

```cypher
// Ver query plan (explicação)
EXPLAIN
MATCH (u:User)-[:PLACED]->(o:Order)
RETURN u, o

// Ver query plan com estatísticas reais
PROFILE
MATCH (u:User)-[:PLACED]->(o:Order)
RETURN u, o

// Queries mais lentas
CALL dbms.listQueries()
```

### Operações de Dados

```cypher
// Atualizar propriedade de nós
MATCH (p:Product {name: 'Notebook Dell Inspiron'})
SET p.stock = 20
RETURN p

// Adicionar nova propriedade a todos os nós
MATCH (u:User)
SET u.updatedAt = datetime()
RETURN count(u)

// Remover propriedade
MATCH (u:User)
REMOVE u.updatedAt

// Deletar nós com seus relacionamentos
MATCH (u:User {email: 'teste@email.com'})
DETACH DELETE u

// Criar relacionamento entre nós existentes
MATCH (u:User {id: 1}), (p:Product {id: 5})
CREATE (u)-[:VIEWED {viewedAt: datetime()}]->(p)
```

### Backup e Restore

```bash
# Backup (dump)
docker exec ordersystem-neo4j neo4j-admin database dump neo4j --to-path=/data/dumps/

# Restore
docker exec ordersystem-neo4j neo4j-admin database load neo4j --from-path=/data/dumps/

# Copiar dump para host
docker cp ordersystem-neo4j:/data/dumps/neo4j.dump ./backup/
```

## Boas Práticas

### Recomendações

1. **Use Índices Adequadamente**
   - Crie índices para propriedades usadas em WHERE/MATCH
   - Use constraints para garantir unicidade
   - Índices compostos para queries com múltiplos filtros

2. **Modelagem Eficiente**
   - Use relacionamentos com propriedades quando apropriado
   - Evite nós muito conectados (super nodes)
   - Considere criar nós intermediários para relacionamentos N:M

3. **Queries Otimizadas**
   - Sempre comece MATCH com o nó mais específico
   - Use PROFILE para analisar performance
   - Limite resultados com LIMIT
   - Use `WITH` para pipeline de transformações

4. **Relacionamentos Direcionados**
   - Sempre use direção em relacionamentos
   - Bom: `(u:User)-[:PLACED]->(o:Order)`
   - Ruim: `(u:User)-[:PLACED]-(o:Order)` (mais lento)

5. **Evite Cartesian Products**
   - Ruim: Múltiplos MATCH sem conexão
   - Bom: MATCH com padrões conectados

### O Que Evitar

1. **Nós Sem Relacionamentos**
   - Neo4j é para grafos, não para dados isolados
   - Se não há relacionamentos, use MongoDB

2. **Super Nodes (Hub Nodes)**
   - Nós com milhões de relacionamentos
   - Degrada performance drasticamente
   - Solução: Bucketing ou fanout pattern

3. **Queries Sem Filtros**
   ```cypher
   // Ruim - retorna tudo
   MATCH (n) RETURN n

   // Bom - filtrado e limitado
   MATCH (u:User) WHERE u.createdAt > datetime('2025-01-01') RETURN u LIMIT 100
   ```

4. **Ignorar Direção dos Relacionamentos**
   ```cypher
   // Lento (verifica ambas direções)
   MATCH (u:User)-[:PLACED]-(o:Order)

   // Rápido (direção específica)
   MATCH (u:User)-[:PLACED]->(o:Order)
   ```

5. **Múltiplos MATCH Não Conectados**
   ```cypher
   // Ruim - Cartesian product
   MATCH (u:User)
   MATCH (p:Product)
   RETURN u, p

   // Bom - conectados por padrão
   MATCH (u:User)-[:PLACED]->(:Order)-[:CONTAINS]->(p:Product)
   RETURN u, p
   ```

## Troubleshooting

### Neo4j não conecta

```bash
# 1. Verificar se container está rodando
docker-compose ps

# 2. Verificar logs
docker logs ordersystem-neo4j

# 3. Testar conectividade Bolt
docker exec ordersystem-neo4j cypher-shell -u neo4j -p neo4jpassword "RETURN 1"

# 4. Verificar porta 7687
netstat -an | grep 7687
# Windows:
netstat -an | findstr 7687
```

### Aplicação não inicia

```bash
# 1. Verificar Neo4j Browser
# Abrir http://localhost:7474 e testar login

# 2. Verificar configurações em application.yml
# - uri: bolt://localhost:7687
# - username: neo4j
# - password: neo4jpassword

# 3. Ver logs da aplicação
mvn spring-boot:run

# 4. Testar conexão via cypher-shell
docker exec -it ordersystem-neo4j cypher-shell -u neo4j -p neo4jpassword
```

### Query muito lenta

```cypher
-- 1. Usar PROFILE para analisar
PROFILE
MATCH (u:User)-[:PLACED]->(o:Order)
RETURN u, o

-- 2. Verificar se há índices
CALL db.indexes()

-- 3. Criar índices necessários
CREATE INDEX IF NOT EXISTS FOR (u:User) ON (u.email)

-- 4. Analisar padrão de relacionamentos
MATCH (n)
RETURN labels(n), count(n) as count
ORDER BY count DESC

-- 5. Ver queries em execução
CALL dbms.listQueries()
```

### Erros Comuns

**Erro: Unable to connect to localhost:7687**
```bash
# Solução: Verificar se Neo4j está rodando
docker-compose up -d
docker logs ordersystem-neo4j
```

**Erro: Authentication failed**
```bash
# Solução: Resetar senha
docker exec -it ordersystem-neo4j cypher-shell -u neo4j -p neo4j
# No prompt, alterar para: ALTER CURRENT USER SET PASSWORD FROM 'neo4j' TO 'neo4jpassword'
```

**Erro: Node(X) already exists**
```cypher
-- Solução: Usar MERGE em vez de CREATE
MERGE (u:User {email: 'joao@email.com'})
ON CREATE SET u.name = 'João Silva', u.createdAt = datetime()
ON MATCH SET u.updatedAt = datetime()
RETURN u
```

## Recursos Adicionais

- [Neo4j Documentation](https://neo4j.com/docs/)
- [Cypher Query Language Reference](https://neo4j.com/docs/cypher-manual/current/)
- [Spring Data Neo4j Reference](https://docs.spring.io/spring-data/neo4j/docs/current/reference/html/)
- [Neo4j GraphAcademy (Free Courses)](https://graphacademy.neo4j.com/)
- [Awesome Procedures On Cypher (APOC)](https://neo4j.com/labs/apoc/)
- [Neo4j Graph Data Science Library](https://neo4j.com/docs/graph-data-science/current/)

## Autor

Projeto desenvolvido para fins educacionais - Pós-graduação Java - UniPDS

**Rodrigo Fernandes - RAMBO**

## Licença

Este projeto é livre para uso educacional.