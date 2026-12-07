-- Tabela de associados (torcedores)
CREATE TABLE IF NOT EXISTS associado (
    id             SERIAL PRIMARY KEY,
    cpf            VARCHAR(11)  UNIQUE NOT NULL,
    email          VARCHAR(150) UNIQUE NOT NULL,
    senha          VARCHAR(200) NOT NULL,   -- hash PBKDF2, nunca a senha pura
    telefone       VARCHAR(11)  NOT NULL,   -- DDD (2) + 9 digitos
    pais           VARCHAR(60),
    endereco       VARCHAR(150),
    numero         VARCHAR(20),
    complemento    VARCHAR(80),
    bairro         VARCHAR(80),
    estado         VARCHAR(2),
    cidade         VARCHAR(80),
    aceitou_termo  BOOLEAN DEFAULT FALSE,
    status         VARCHAR(10) DEFAULT 'PENDENTE',
    data_cadastro  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabela de produtos da loja
CREATE TABLE IF NOT EXISTS produto (
    id            SERIAL PRIMARY KEY,
    nome          VARCHAR(100) NOT NULL,
    descricao     TEXT,
    preco         NUMERIC(10,2) NOT NULL,
    estoque       INTEGER NOT NULL DEFAULT 0,
    imagem        VARCHAR(300),   -- arquivo em uploads, caminho /images/x.jpg ou URL
    imagem_verso  VARCHAR(300),
    data_cadastro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Pedidos (compras concluidas)
CREATE TABLE IF NOT EXISTS pedido (
    id              SERIAL PRIMARY KEY,
    associado_id    INTEGER REFERENCES associado(id),
    forma_pagamento VARCHAR(20),
    total           NUMERIC(10,2),
    data_pedido     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Itens do pedido (guarda o nome e o preco da epoca da compra)
CREATE TABLE IF NOT EXISTS pedido_item (
    id             SERIAL PRIMARY KEY,
    pedido_id      INTEGER REFERENCES pedido(id),
    produto_id     INTEGER REFERENCES produto(id) ON DELETE SET NULL,
    nome_produto   VARCHAR(100),
    quantidade     INTEGER,
    preco_unitario NUMERIC(10,2)
);

-- Tamanho escolhido na compra (P, M ou G). Banco ja existente ganha a coluna sem perder dados
ALTER TABLE pedido_item ADD COLUMN IF NOT EXISTS tamanho VARCHAR(2);

-- Produtos iniciais (so entram se a tabela estiver vazia). Precos e estoques sao exemplos: ajuste na area do administrador.
INSERT INTO produto(nome, descricao, preco, estoque, imagem, imagem_verso)
SELECT * FROM (VALUES
 ('Camiseta C10', 'Camiseta xadrez preta e branca da Torcida Camisa 10, com o escudo e o rosto do Rei no peito.', 89.90, 50, '/images/camiseta-frente.jpg', '/images/camiseta-verso.jpg'),
 ('Regata C10', 'Regata xadrez preta e branca da Torcida Camisa 10, ideal para o calor da arquibancada.', 79.90, 50, '/images/regata-frente.jpg', '/images/regata-verso.jpg'),
 ('Camiseta Beto Eterno', 'Camiseta em homenagem a Beto Bandeiras. Beto Eterno, sempre presente na nossa historia.', 99.90, 15, '/images/beto-eterno-frente.jpg', '/images/beto-eterno-verso.jpg')
) AS v(nome, descricao, preco, estoque, imagem, imagem_verso)
WHERE NOT EXISTS (SELECT 1 FROM produto);

-- Troca as fotos antigas da Camiseta Beto Eterno pelas novas (frente e verso). So mexe se ainda estiver a foto antiga
UPDATE produto SET imagem = '/images/beto-eterno-frente.jpg', imagem_verso = '/images/beto-eterno-verso.jpg'
WHERE imagem = '/images/beto-eterno.jpg';
