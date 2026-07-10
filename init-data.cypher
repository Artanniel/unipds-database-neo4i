// Script de inicialização de dados para Neo4j
// Este script cria dados de exemplo para o sistema de pedidos

// Limpar banco de dados (opcional - use com cuidado em produção!)
MATCH (n) DETACH DELETE n;

// Criar índices e constraints
CREATE CONSTRAINT user_email_unique IF NOT EXISTS FOR (u:User) REQUIRE u.email IS UNIQUE;
CREATE INDEX user_name_index IF NOT EXISTS FOR (u:User) ON (u.name);
CREATE INDEX product_name_index IF NOT EXISTS FOR (p:Product) ON (p.name);
CREATE INDEX order_status_index IF NOT EXISTS FOR (o:Order) ON (o.status);

// Criar usuários
CREATE (u1:User {id: 1, name: 'João Silva', email: 'joao@email.com', createdAt: datetime()})
CREATE (u2:User {id: 2, name: 'Maria Santos', email: 'maria@email.com', createdAt: datetime()})
CREATE (u3:User {id: 3, name: 'Pedro Oliveira', email: 'pedro@email.com', createdAt: datetime()})
CREATE (u4:User {id: 4, name: 'Ana Costa', email: 'ana@email.com', createdAt: datetime()})
CREATE (u5:User {id: 5, name: 'Carlos Souza', email: 'carlos@email.com', createdAt: datetime()});

// Criar produtos
CREATE (p1:Product {id: 1, name: 'Notebook Dell Inspiron', price: 3500.00, stock: 15, createdAt: datetime()})
CREATE (p2:Product {id: 2, name: 'Mouse Logitech MX Master', price: 350.00, stock: 50, createdAt: datetime()})
CREATE (p3:Product {id: 3, name: 'Teclado Mecânico Keychron', price: 650.00, stock: 30, createdAt: datetime()})
CREATE (p4:Product {id: 4, name: 'Monitor LG 27 4K', price: 2200.00, stock: 20, createdAt: datetime()})
CREATE (p5:Product {id: 5, name: 'Webcam Logitech C920', price: 450.00, stock: 25, createdAt: datetime()})
CREATE (p6:Product {id: 6, name: 'Headset HyperX Cloud II', price: 550.00, stock: 40, createdAt: datetime()})
CREATE (p7:Product {id: 7, name: 'SSD Samsung 1TB', price: 800.00, stock: 35, createdAt: datetime()})
CREATE (p8:Product {id: 8, name: 'Mousepad Gamer RGB', price: 120.00, stock: 60, createdAt: datetime()})
CREATE (p9:Product {id: 9, name: 'Cadeira Gamer DT3', price: 1500.00, stock: 12, createdAt: datetime()})
CREATE (p10:Product {id: 10, name: 'Hub USB-C 7 em 1', price: 280.00, stock: 45, createdAt: datetime()});

// Criar pedidos e relacionamentos
// Pedido 1: João compra notebook, mouse e teclado
CREATE (o1:Order {id: 1, total: 4500.00, status: 'PAID', createdAt: datetime()})
CREATE (u1)-[:PLACED]->(o1)
CREATE (o1)-[:CONTAINS {quantity: 1, subtotal: 3500.00, createdAt: datetime()}]->(p1)
CREATE (o1)-[:CONTAINS {quantity: 1, subtotal: 350.00, createdAt: datetime()}]->(p2)
CREATE (o1)-[:CONTAINS {quantity: 1, subtotal: 650.00, createdAt: datetime()}]->(p3);

// Pedido 2: Maria compra monitor e webcam
CREATE (o2:Order {id: 2, total: 2650.00, status: 'PAID', createdAt: datetime()})
CREATE (u2)-[:PLACED]->(o2)
CREATE (o2)-[:CONTAINS {quantity: 1, subtotal: 2200.00, createdAt: datetime()}]->(p4)
CREATE (o2)-[:CONTAINS {quantity: 1, subtotal: 450.00, createdAt: datetime()}]->(p5);

// Pedido 3: Pedro compra headset e mousepad
CREATE (o3:Order {id: 3, total: 670.00, status: 'PAID', createdAt: datetime()})
CREATE (u3)-[:PLACED]->(o3)
CREATE (o3)-[:CONTAINS {quantity: 1, subtotal: 550.00, createdAt: datetime()}]->(p6)
CREATE (o3)-[:CONTAINS {quantity: 1, subtotal: 120.00, createdAt: datetime()}]->(p8);

// Pedido 4: Ana compra notebook e mouse (padrão similar ao João)
CREATE (o4:Order {id: 4, total: 3850.00, status: 'PAID', createdAt: datetime()})
CREATE (u4)-[:PLACED]->(o4)
CREATE (o4)-[:CONTAINS {quantity: 1, subtotal: 3500.00, createdAt: datetime()}]->(p1)
CREATE (o4)-[:CONTAINS {quantity: 1, subtotal: 350.00, createdAt: datetime()}]->(p2);

// Pedido 5: Carlos compra cadeira e SSD
CREATE (o5:Order {id: 5, total: 2300.00, status: 'CREATED', createdAt: datetime()})
CREATE (u5)-[:PLACED]->(o5)
CREATE (o5)-[:CONTAINS {quantity: 1, subtotal: 1500.00, createdAt: datetime()}]->(p9)
CREATE (o5)-[:CONTAINS {quantity: 1, subtotal: 800.00, createdAt: datetime()}]->(p7);

// Pedido 6: João compra mais produtos
CREATE (o6:Order {id: 6, total: 730.00, status: 'PAID', createdAt: datetime()})
CREATE (u1)-[:PLACED]->(o6)
CREATE (o6)-[:CONTAINS {quantity: 1, subtotal: 450.00, createdAt: datetime()}]->(p5)
CREATE (o6)-[:CONTAINS {quantity: 1, subtotal: 280.00, createdAt: datetime()}]->(p10);

// Criar reviews (avaliações de produtos)
MATCH (u1:User {email: 'joao@email.com'}), (p1:Product {name: 'Notebook Dell Inspiron'})
CREATE (u1)-[:REVIEWED {rating: 5, comment: 'Excelente notebook! Super recomendo!', createdAt: datetime()}]->(p1);

MATCH (u1:User {email: 'joao@email.com'}), (p2:Product {name: 'Mouse Logitech MX Master'})
CREATE (u1)-[:REVIEWED {rating: 5, comment: 'Melhor mouse que já usei!', createdAt: datetime()}]->(p2);

MATCH (u2:User {email: 'maria@email.com'}), (p4:Product {name: 'Monitor LG 27 4K'})
CREATE (u2)-[:REVIEWED {rating: 4, comment: 'Ótima qualidade de imagem, mas poderia ser mais barato.', createdAt: datetime()}]->(p4);

MATCH (u3:User {email: 'pedro@email.com'}), (p6:Product {name: 'Headset HyperX Cloud II'})
CREATE (u3)-[:REVIEWED {rating: 5, comment: 'Som perfeito para games e música!', createdAt: datetime()}]->(p6);

MATCH (u4:User {email: 'ana@email.com'}), (p1:Product {name: 'Notebook Dell Inspiron'})
CREATE (u4)-[:REVIEWED {rating: 4, comment: 'Bom custo-benefício, performance ótima.', createdAt: datetime()}]->(p1);

MATCH (u4:User {email: 'ana@email.com'}), (p2:Product {name: 'Mouse Logitech MX Master'})
CREATE (u4)-[:REVIEWED {rating: 5, comment: 'Ergonomia perfeita!', createdAt: datetime()}]->(p2);

// Mensagem de confirmação
RETURN 'Dados inicializados com sucesso!' as message;
