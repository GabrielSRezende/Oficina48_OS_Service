-- =========================
-- ESQUEMAS
-- =========================
CREATE SCHEMA IF NOT EXISTS ordem_servico;
CREATE SCHEMA IF NOT EXISTS dados_veiculo;
CREATE SCHEMA IF NOT EXISTS dados_cliente;
CREATE SCHEMA IF NOT EXISTS integracao_montadoras;
CREATE SCHEMA IF NOT EXISTS catalogo_servicos;
CREATE SCHEMA IF NOT EXISTS pecas;
CREATE SCHEMA IF NOT EXISTS insumos;
CREATE SCHEMA IF NOT EXISTS faturamento;
CREATE SCHEMA IF NOT EXISTS comunicacao;
CREATE SCHEMA IF NOT EXISTS autenticacao;
CREATE SCHEMA IF NOT EXISTS estoque;

-- =========================
-- PERFIL
-- =========================
CREATE TABLE IF NOT EXISTS perfil (
                        id SERIAL PRIMARY KEY,
                        nome VARCHAR(50) NOT NULL
);

-- =========================
-- USUARIO
-- =========================
CREATE TABLE IF NOT EXISTS usuario (
                         id SERIAL PRIMARY KEY,
                         nome VARCHAR(100) NOT NULL,
                         email VARCHAR(150) NOT NULL UNIQUE,
                         senha VARCHAR(255) NOT NULL,
                         ativo BOOLEAN NOT NULL DEFAULT TRUE,
                         criado_em TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =========================
-- USUARIO_PERFIL
-- =========================
CREATE TABLE IF NOT EXISTS usuario_perfil (
                                usuario_id INT NOT NULL REFERENCES usuario(id),
                                perfil_id INT NOT NULL REFERENCES perfil(id),
                                PRIMARY KEY (usuario_id, perfil_id)
);

-- =========================
-- CLIENTE
-- =========================
CREATE TABLE IF NOT EXISTS dados_cliente.cliente (
                                         id SERIAL PRIMARY KEY,
                                         nome VARCHAR(150) NOT NULL,
                                         documento VARCHAR(20) NOT NULL UNIQUE,
                                         telefone VARCHAR(20),
                                         data_cadastro TIMESTAMP NOT NULL DEFAULT NOW(),
                                         usuario_id INT NOT NULL REFERENCES usuario(id)
);

-- =========================
-- VEÍCULO
-- =========================
CREATE TABLE IF NOT EXISTS dados_veiculo.veiculo (
                                          id SERIAL PRIMARY KEY,
                                          marca VARCHAR(50) NOT NULL,
                                          modelo VARCHAR(50) NOT NULL,
                                          ano INT NOT NULL,
                                          placa VARCHAR(10) NOT NULL UNIQUE,
                                          cor INT,
                                          combustivel INT,
                                          quilometragem INT,
                                          renavam VARCHAR(20),
                                          cliente_id INT NOT NULL REFERENCES dados_cliente.cliente(id)
);

-- =========================
-- SERVIÇO
-- =========================
CREATE TABLE IF NOT EXISTS catalogo_servicos.servico (
                                             id SERIAL PRIMARY KEY,
                                             nome VARCHAR(100) NOT NULL,
                                             descricao TEXT,
                                             preco_base NUMERIC(10,2) NOT NULL
);

-- =========================
-- PECA
-- =========================
CREATE TABLE IF NOT EXISTS pecas.peca (
                              id SERIAL PRIMARY KEY,
                              nome VARCHAR(100) NOT NULL,
                              codigo_fabricante VARCHAR(50),
                              preco NUMERIC(10,2) NOT NULL,
                              quantidade_estoque INT NOT NULL DEFAULT 0
);

-- =========================
-- INSUMO
-- =========================
CREATE TABLE IF NOT EXISTS insumos.insumo (
                                  id SERIAL PRIMARY KEY,
                                  nome VARCHAR(100) NOT NULL,
                                  unidade VARCHAR(20),
                                  preco_unitario NUMERIC(10,2) NOT NULL,
                                  quantidade_estoque NUMERIC(10,2) NOT NULL DEFAULT 0
);

-- =========================
-- ORDEM_SERVICO
-- =========================
CREATE TABLE IF NOT EXISTS ordem_servico.ordem_servico (
                                               id SERIAL PRIMARY KEY,
                                               veiculo_id INT NOT NULL REFERENCES dados_veiculo.veiculo(id),
                                               status VARCHAR(50) NOT NULL,
                                               saga_id VARCHAR(100),
                                               saga_status VARCHAR(50),
                                               ultimo_evento_saga_id_processado VARCHAR(100),
                                               motivo_falha_saga TEXT,
                                               observacoes TEXT,
                                               data_abertura TIMESTAMP NOT NULL DEFAULT NOW(),
                                               data_fechamento TIMESTAMP,
                                               data_ultima_alteracao TIMESTAMP,
                                               valor_orcamento NUMERIC(10,2)
);

-- =========================
-- ORDEM_SERVICO - SERVIÇO
-- =========================
CREATE TABLE IF NOT EXISTS ordem_servico.item_servico (
                                              id SERIAL PRIMARY KEY,
                                              ordem_servico_id INT NOT NULL REFERENCES ordem_servico.ordem_servico(id),
                                              servico_id INT NOT NULL REFERENCES catalogo_servicos.servico(id),
                                              quantidade INT NOT NULL DEFAULT 1,
                                              valor_unitario NUMERIC(10,2) NOT NULL,
                                              inicio_execucao TIMESTAMP,
                                              fim_execucao TIMESTAMP
);

-- =========================
-- ORDEM_SERVICO - PEÇA
-- =========================
CREATE TABLE IF NOT EXISTS ordem_servico.item_peca (
                                           id SERIAL PRIMARY KEY,
                                           ordem_servico_id INT NOT NULL REFERENCES ordem_servico.ordem_servico(id),
                                           peca_id INT NOT NULL REFERENCES pecas.peca(id),
                                           quantidade INT NOT NULL DEFAULT 1,
                                           valor_unitario NUMERIC(10,2) NOT NULL
);

-- =========================
-- ORDEM_SERVICO - INSUMO
-- =========================
CREATE TABLE IF NOT EXISTS ordem_servico.item_insumo (
                                             id SERIAL PRIMARY KEY,
                                             ordem_servico_id INT NOT NULL REFERENCES ordem_servico.ordem_servico(id),
                                             insumo_id INT NOT NULL REFERENCES insumos.insumo(id),
                                             quantidade NUMERIC(10,2) NOT NULL,
                                             valor_unitario NUMERIC(10,2) NOT NULL
);


-- =========================
-- PERFIL
-- =========================
INSERT INTO perfil (id, nome)
SELECT v.id, v.nome
FROM (
    VALUES
        (1, 'ADMIN'),
        (2, 'USER')
) AS v(id, nome)
WHERE NOT EXISTS (
    SELECT 1 FROM perfil p WHERE p.id = v.id
);
SELECT setval('perfil_id_seq', (SELECT COALESCE(MAX(id), 1) FROM perfil), true);


-- =========================
-- USUARIO
-- =========================
INSERT INTO usuario (id, nome, email, senha, ativo, criado_em)
SELECT v.id, v.nome, v.email, v.senha, v.ativo, v.criado_em
FROM (
    VALUES
        (1, 'Administrador', 'admin@oficina48.com', '$2a$10$8FwNgrhua2mBg.34ObUwLuE4Fq7pnCAGoyR7k5AojhxDvsudk1SLS', true, NOW()),
        (2, 'João Silva',     'joao@oficina48.com',  '$2a$10$8FwNgrhua2mBg.34ObUwLuE4Fq7pnCAGoyR7k5AojhxDvsudk1SLS', true, NOW()),
        (3, 'Maria Oliveira', 'maria@oficina48.com', '$2a$10$8FwNgrhua2mBg.34ObUwLuE4Fq7pnCAGoyR7k5AojhxDvsudk1SLS', true, NOW()),
        (4, 'Carlos Santos',  'carlos@oficina48.com','$2a$10$8FwNgrhua2mBg.34ObUwLuE4Fq7pnCAGoyR7k5AojhxDvsudk1SLS', true, NOW()),
        (5, 'Ana Costa',      'ana@oficina48.com',   '$2a$10$8FwNgrhua2mBg.34ObUwLuE4Fq7pnCAGoyR7k5AojhxDvsudk1SLS', true, NOW()),
        (6, 'Pedro Lima',     'pedro@oficina48.com', '$2a$10$8FwNgrhua2mBg.34ObUwLuE4Fq7pnCAGoyR7k5AojhxDvsudk1SLS', true, NOW())
) AS v(id, nome, email, senha, ativo, criado_em)
WHERE NOT EXISTS (
    SELECT 1 FROM usuario u WHERE u.email = v.email
);
SELECT setval('usuario_id_seq', (SELECT COALESCE(MAX(id), 1) FROM usuario), true);
                                                                

-- =========================
-- USUARIO_PERFIL
-- =========================
INSERT INTO usuario_perfil (usuario_id, perfil_id)
SELECT v.usuario_id, v.perfil_id
FROM (
    VALUES
        (1, 1),
        (2, 2),
        (3, 2),
        (4, 2),
        (5, 2),
        (6, 2)
) AS v(usuario_id, perfil_id)
WHERE NOT EXISTS (
    SELECT 1
    FROM usuario_perfil up
    WHERE up.usuario_id = v.usuario_id
      AND up.perfil_id = v.perfil_id
);
                                                     

-- =========================
-- CLIENTE
-- =========================
INSERT INTO dados_cliente.cliente
(id, nome, documento, telefone, data_cadastro, usuario_id)
SELECT v.id, v.nome, v.documento, v.telefone, v.data_cadastro, v.usuario_id
FROM (
    VALUES
        (1, 'Oficina do João', '35498838034', '11999990001', NOW(), 2),
        (2, 'Auto Center Maria', '62996268016', '11999990002', NOW(), 3),
        (3, 'Mecânica Santos', '05025301033', '11999990003', NOW(), 4),
        (4, 'Garage Ana', '64517781097', '11999990004', NOW(), 5),
        (5, 'Lima Serviços Automotivos', '05890487086', '11999990005', NOW(), 6)
) AS v(id, nome, documento, telefone, data_cadastro, usuario_id)
WHERE NOT EXISTS (
    SELECT 1 FROM dados_cliente.cliente c
    WHERE c.documento = v.documento
);
SELECT setval(
  'dados_cliente.cliente_id_seq',
  (SELECT COALESCE(MAX(id), 1) FROM dados_cliente.cliente),
  true
);
    

-- =========================
-- VEÍCULO
-- =========================
INSERT INTO dados_veiculo.veiculo
(id, marca, modelo, ano, placa, cor, combustivel, quilometragem, renavam, cliente_id)
SELECT v.id, v.marca, v.modelo, v.ano, v.placa, v.cor, v.combustivel,
       v.quilometragem, v.renavam, v.cliente_id
FROM (
    VALUES
        (1, 'Toyota', 'Corolla', 2018, 'ABC1D23', 2, 1, 85000, '12345678901', 1),
        (2, 'Honda', 'Civic', 2020, 'DEF4G56', 1, 1, 42000, '12345678902', 1),
        (3, 'Volkswagen', 'Gol', 2016, 'GHI7J89', 0, 1, 120000, '12345678903', 2),
        (4, 'Chevrolet', 'Onix', 2019, 'JKL0M12', 2, 1, 60000, '12345678904', 3),
        (5, 'Fiat', 'Argo', 2021, 'NOP3Q45', 3, 1, 30000, '12345678905', 3),
        (6, 'Hyundai', 'HB20', 2017, 'RST6U78', 4, 1, 90000, '12345678906', 4),
        (7, 'Ford', 'Ka', 2015, 'VWX9Y01', 1, 1, 140000, '12345678907', 5),
        (8, 'Renault', 'Sandero', 2018, 'ZAB2C34', 2, 1, 80000, '12345678908', 5)
) AS v(id, marca, modelo, ano, placa, cor, combustivel, quilometragem, renavam, cliente_id)
WHERE NOT EXISTS (
    SELECT 1 FROM dados_veiculo.veiculo ve
    WHERE ve.placa = v.placa
);
SELECT setval(
  'dados_veiculo.veiculo_id_seq',
  (SELECT COALESCE(MAX(id), 1) FROM dados_veiculo.veiculo),
  true
);


-- =========================
-- SERVIÇO
-- =========================
INSERT INTO catalogo_servicos.servico (id, nome, descricao, preco_base)
SELECT v.id, v.nome, v.descricao, v.preco_base
FROM (
    VALUES
        (1, 'Troca de Óleo',
         'Substituição do óleo do motor e verificação básica de filtros',
         150.00),

        (2, 'Alinhamento e Balanceamento',
         'Ajuste de alinhamento e balanceamento das rodas',
         180.00),

        (3, 'Revisão Preventiva',
         'Inspeção geral do veículo com checklist de segurança',
         250.00),

        (4, 'Troca de Pastilhas de Freio',
         'Substituição das pastilhas de freio dianteiras ou traseiras',
         220.00),

        (5, 'Diagnóstico Eletrônico',
         'Leitura de falhas e diagnóstico via scanner automotivo',
         120.00)
) AS v(id, nome, descricao, preco_base)
WHERE NOT EXISTS (
    SELECT 1
    FROM catalogo_servicos.servico s
    WHERE s.nome = v.nome
);

SELECT setval(
  'catalogo_servicos.servico_id_seq',
  (SELECT COALESCE(MAX(id), 1) FROM catalogo_servicos.servico),
  true
);


-- =========================
-- PECA
-- =========================
INSERT INTO pecas.peca (id, nome, codigo_fabricante, preco, quantidade_estoque)
SELECT v.id, v.nome, v.codigo_fabricante, v.preco, v.quantidade_estoque
FROM (
    VALUES
        (1, 'Filtro de Óleo', 'FO-001', 35.00, 50),
        (2, 'Filtro de Ar', 'FA-002', 45.00, 40),
        (3, 'Filtro de Combustível', 'FC-003', 60.00, 30),
        (4, 'Pastilha de Freio', 'PF-004', 180.00, 25),
        (5, 'Disco de Freio', 'DF-005', 320.00, 15),
        (6, 'Correia Dentada', 'CD-006', 150.00, 20),
        (7, 'Vela de Ignição', 'VI-007', 30.00, 100),
        (8, 'Bateria 60Ah', 'BT-008', 520.00, 10),
        (9, 'Amortecedor', 'AM-009', 450.00, 18),
        (10, 'Kit Embreagem', 'KE-010', 780.00, 8),
        (11, 'Radiador', 'RD-011', 650.00, 6),
        (12, 'Bomba de Combustível', 'BC-012', 400.00, 12)
) AS v(id, nome, codigo_fabricante, preco, quantidade_estoque)
WHERE NOT EXISTS (
    SELECT 1
    FROM pecas.peca p
    WHERE p.codigo_fabricante = v.codigo_fabricante
);
SELECT setval(
  'pecas.peca_id_seq',
  (SELECT COALESCE(MAX(id), 1) FROM pecas.peca),
  true
);
   

-- =========================
-- INSUMO
-- =========================
INSERT INTO insumos.insumo (id, nome, unidade, preco_unitario, quantidade_estoque)
SELECT v.id, v.nome, v.unidade, v.preco_unitario, v.quantidade_estoque
FROM (
    VALUES
        (1, 'Óleo Lubrificante 5W30', 'LITRO', 45.00, 120.0),
        (2, 'Fluido de Freio DOT 4', 'LITRO', 35.00, 50.0),
        (3, 'Fluido de Arrefecimento', 'LITRO', 30.00, 80.0),
        (4, 'Graxa Lubrificante', 'KG', 25.00, 20.0),
        (5, 'Aditivo para Radiador', 'LITRO', 28.00, 40.0),
        (6, 'Limpador de Bicos', 'UNIDADE', 22.00, 35.0),
        (7, 'Desengraxante', 'LITRO', 18.00, 60.0),
        (8, 'Água Desmineralizada', 'LITRO', 8.00, 100.0)
) AS v(id, nome, unidade, preco_unitario, quantidade_estoque)
WHERE NOT EXISTS (
    SELECT 1
    FROM insumos.insumo i
    WHERE i.nome = v.nome
);

SELECT setval(
  'insumos.insumo_id_seq',
  (SELECT COALESCE(MAX(id), 1) FROM insumos.insumo),
  true
);
   

-- =========================
-- ORDEM_SERVICO
-- =========================
INSERT INTO ordem_servico.ordem_servico
(id, veiculo_id, status, observacoes, data_abertura, data_fechamento, valor_orcamento)
SELECT v.id, v.veiculo_id, v.status, v.observacoes,
       v.data_abertura, v.data_fechamento, v.valor_orcamento
FROM (
    VALUES
        (1, 1, 'FINALIZADA', 'Troca de óleo e verificação geral',
         NOW() - INTERVAL '5 days', NOW() - INTERVAL '4 days', 195.00),

        (2, 2, 'EM_EXECUCAO', 'Revisão preventiva completa',
         NOW() - INTERVAL '2 days', NULL, 520.00),

        (3, 3, 'RECEBIDA', 'Cliente relata falha intermitente',
         NOW(), NULL, 120.00),

        (4, 4, 'FINALIZADA', 'Troca de pastilhas e discos de freio',
         NOW() - INTERVAL '10 days', NOW() - INTERVAL '8 days', 860.00),

        (5, 5, 'AGUARDANDO_APROVACAO', 'Troca de óleo e verificação geral',
         NOW() - INTERVAL '5 days', NOW() - INTERVAL '4 days', 195.00),

        (6, 6, 'EM_EXECUCAO', 'Revisão preventiva completa',
         NOW() - INTERVAL '2 days', NULL, 520.00),

        (7, 7, 'EM_DIAGNOSTICO', 'Cliente relata falha intermitente',
         NOW(), NULL, 120.00),

        (8, 8, 'RECEBIDA', 'Troca de pastilhas e discos de freio',
         NOW() - INTERVAL '10 days', NOW() - INTERVAL '8 days', 860.00)
) AS v(id, veiculo_id, status, observacoes, data_abertura, data_fechamento, valor_orcamento)
WHERE NOT EXISTS (
    SELECT 1
    FROM ordem_servico.ordem_servico os
    WHERE os.id = v.id
);

SELECT setval(
  'ordem_servico.ordem_servico_id_seq',
  (SELECT COALESCE(MAX(id), 1) FROM ordem_servico.ordem_servico),
  true
);
  

-- =========================
-- ORDEM_SERVICO - SERVIÇO
-- =========================
INSERT INTO ordem_servico.item_servico
(id, ordem_servico_id, servico_id, quantidade, valor_unitario, inicio_execucao, fim_execucao)
SELECT v.id, v.ordem_servico_id, v.servico_id,
       v.quantidade, v.valor_unitario, v.inicio_execucao, v.fim_execucao
FROM (
    VALUES
        (1, 1, 1, 1, 150.00, NOW() - INTERVAL '5 days', NOW() - INTERVAL '4 days'),
        (2, 2, 3, 1, 250.00, NOW() - INTERVAL '2 days', NOW() - INTERVAL '1 days'),
        (3, 3, 5, 1, 120.00, NULL, NULL),
        (4, 4, 4, 1, 220.00, NOW() - INTERVAL '10 days', NOW() - INTERVAL '8 days')
) AS v(id, ordem_servico_id, servico_id, quantidade, valor_unitario, inicio_execucao, fim_execucao)
WHERE NOT EXISTS (
    SELECT 1
    FROM ordem_servico.item_servico isv
    WHERE isv.ordem_servico_id = v.ordem_servico_id
      AND isv.servico_id = v.servico_id
);

SELECT setval(
  'ordem_servico.item_servico_id_seq',
  (SELECT COALESCE(MAX(id), 1) FROM ordem_servico.item_servico),
  true
);


-- =========================
-- ORDEM_SERVICO - PEÇA
-- =========================
INSERT INTO ordem_servico.item_peca
(id, ordem_servico_id, peca_id, quantidade, valor_unitario)
SELECT v.id, v.ordem_servico_id, v.peca_id, v.quantidade, v.valor_unitario
FROM (
    VALUES
        (1, 2, 1, 1, 35.00),
        (2, 2, 2, 1, 45.00),
        (3, 4, 4, 1, 180.00),
        (4, 4, 5, 2, 320.00)
) AS v(id, ordem_servico_id, peca_id, quantidade, valor_unitario)
WHERE NOT EXISTS (
    SELECT 1
    FROM ordem_servico.item_peca ip
    WHERE ip.ordem_servico_id = v.ordem_servico_id
      AND ip.peca_id = v.peca_id
);

SELECT setval(
  'ordem_servico.item_peca_id_seq',
  (SELECT COALESCE(MAX(id), 1) FROM ordem_servico.item_peca),
  true
);

-- =========================
-- ORDEM_SERVICO - INSUMO
-- =========================
INSERT INTO ordem_servico.item_insumo
(id, ordem_servico_id, insumo_id, quantidade, valor_unitario)
SELECT v.id, v.ordem_servico_id, v.insumo_id, v.quantidade, v.valor_unitario
FROM (
    VALUES
        (1, 1, 1, 4.0, 45.00),
        (2, 2, 1, 5.0, 45.00),
        (3, 2, 3, 2.0, 30.00),
        (4, 4, 2, 1.0, 35.00)
) AS v(id, ordem_servico_id, insumo_id, quantidade, valor_unitario)
WHERE NOT EXISTS (
    SELECT 1
    FROM ordem_servico.item_insumo ii
    WHERE ii.ordem_servico_id = v.ordem_servico_id
      AND ii.insumo_id = v.insumo_id
);

SELECT setval(
  'ordem_servico.item_insumo_id_seq',
  (SELECT COALESCE(MAX(id), 1) FROM ordem_servico.item_insumo),
  true
);
