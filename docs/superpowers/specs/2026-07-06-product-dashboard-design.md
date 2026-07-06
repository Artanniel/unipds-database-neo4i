# Dashboard de Produtos (Neo4j Graph Database Monitor)

## Contexto

O projeto irmão `unipds-database-cassandra` possui um dashboard estático Glassmorphism
(`src/main/resources/static/index.html` + `app.js` + `styles.css`) usado como página de
teste de performance e persistência: mede a latência de cada chamada REST, anima o
número exibido, classifica a resposta como rápida/lenta, e oferece CRUD completo de
produtos com um painel de estatísticas globais.

O projeto `unipds-database-neo4j` não possui nenhum artefato equivalente (não existe
pasta `src/main/resources/static/`). Este spec adapta o mesmo padrão visual e de
instrumentação de latência para o Neo4j, sem alterar o node `Product` nem adicionar
dependências novas (Swagger não será incluído — não existe `springdoc` no `pom.xml`
deste projeto e não foi pedido).

A diferença central em relação à Cassandra: em vez de expor um toggle "Somente
Disponíveis" (que dependeria de um campo `active` inexistente em `Product`), o
dashboard do Neo4j expõe explicitamente o diferencial de grafo do banco — uma ação
"Mais Vendidos" (`/top-selling`) e, por produto, um painel de "Comprados Juntos"
alimentado por `/frequently-bought-together`, mostrando travessia de relacionamento em
tempo real.

## Escopo

Novos arquivos, todos em `src/main/resources/static/` do projeto Neo4j:

```
src/main/resources/static/
├── index.html
├── app.js
└── styles.css
```

Nenhum arquivo Java é criado ou alterado. Nenhuma dependência é adicionada ao `pom.xml`.

## `index.html`

Estrutura (Tailwind via CDN + FontAwesome via CDN, igual ao padrão Cassandra):

- **Header:** título "🕸️ Neo4j Graph Database Monitor" com subtítulo explicando o
  propósito (dashboard de testes de performance e travessia de grafo). Sem link de
  Swagger.
- **Barra de ações** (coluna principal, acima da tabela):
  - Botão "Buscar Todos" → `GET /api/products`
  - Botão "Mais Vendidos" → `GET /api/products/top-selling?limit=10`
  - Campo de busca por nome + botão → `GET /api/products/search?name=`
- **Tabela de produtos** (coluna principal): colunas ID, Nome, Preço (R$), Estoque,
  Ações. Botão "Novo Produto" acima da tabela abre o modal de criação.
  - Ações por linha (aparecem no hover, como no Cassandra): Atualizar Estoque
    (ícone `fa-boxes-stacked`), Comprados Juntos (ícone `fa-diagram-project`, **novo**),
    Editar (ícone `fa-pen`), Excluir (ícone `fa-trash`).
- **Painel lateral** (coluna secundária), três cards, nesta ordem:
  1. **Performance**: latência animada da última chamada (`#latencyDisplay`) +
     indicador de status rápido/lento (`#dbStatusContainer`), textos adaptados para
     Neo4j ("Resposta rápida do Neo4j" / "Travessia processada pelo grafo").
  2. **🕸️ Relações do Grafo** (novo card): nome do produto selecionado + lista dos
     produtos frequentemente comprados junto com ele. Estado vazio inicial: "Clique no
     ícone de rede em um produto para ver relações." Estado vazio quando a API retorna
     lista vazia: "Nenhuma relação encontrada para este produto."
  3. **Estatísticas Globais**: total de produtos cadastrados e valor total em estoque
     (`price * stock` somado sobre todos os produtos).
- **Modal de criar/editar produto**: campos Nome, Preço, Estoque. Sem categoria/ativo
  (não existem em `Product`).
- **Toast container**: igual ao Cassandra (canto inferior direito, sucesso/erro/info).

## `app.js`

Reaproveita a lógica de `unipds-database-cassandra/src/main/resources/static/app.js`
quase integralmente, pois já é agnóstica de banco. Pontos que mudam:

- `API_BASE = '/api/products'` (mesmo endpoint base).
- `apiFetch`, `updatePerformance`, `showToast`: idênticos em estrutura; apenas os
  textos do indicador de status são adaptados ao Neo4j.
- `loadProducts()`: `GET /api/products` (sem endpoint `/active`, que não existe).
- **Novo** `loadTopSelling()`: `GET /api/products/top-selling?limit=10`, popula a
  mesma tabela.
- `searchProducts()`: usa `GET /api/products/search?name=<termo>` diretamente (a API
  já suporta busca server-side, diferente do Cassandra que filtrava client-side).
- `loadStats()`: usa `GET /api/products` (todos os produtos, já que não há flag
  `active`) para somar contagem e valor total em estoque.
- `deleteProduct(id)`, `updateStock(id)`, `saveProduct(e)`: mesma lógica do Cassandra,
  mas o payload de `saveProduct` contém apenas `{ name, price, stock }`, batendo com
  `ProductRequest` do Neo4j (sem `category`/`active`).
- **Novo** `loadFrequentlyBoughtTogether(id, name)`: chamado pelo ícone
  `fa-diagram-project` de cada linha. Faz `GET /api/products/{id}/frequently-bought-together?limit=5`,
  atualiza o card "Relações do Grafo" com o nome do produto de origem e a lista de
  produtos retornados (nome + preço formatado). Trata lista vazia com a mensagem de
  estado vazio descrita acima.
- `window.onload`: chama apenas `loadStats()` (mesma escolha do Cassandra, para deixar
  a primeira leitura de latência real acontecer no clique do usuário).

## `styles.css`

Mesma base Glassmorphism do Cassandra (`glass-panel`, `glass-button`, `glass-input`,
scrollbar customizada, keyframes `blob`, animações de toast `slideInRight`/`fadeOut`).
Único ajuste: paleta dos blobs de fundo e acentos de botão migram de
roxo/azul/rosa (`purple-600`/`blue-600`/`pink-600`) para tons de verde/petróleo
associados à marca Neo4j (ex.: `#00b359` / `#008cc1` / petróleo escuro), mantendo a
mesma estrutura de animação e opacidade.

## Fora de escopo

- Alterações em `Product.java`, `ProductRequest`, `ProductController` ou
  `ProductService` — os endpoints e campos já existentes cobrem tudo que o dashboard
  precisa.
- Adição de Swagger/OpenAPI ao `pom.xml`.
- Qualquer alteração no README do projeto Neo4j (fora de escopo desta spec; pode ser
  tratado como follow-up separado se desejado).
