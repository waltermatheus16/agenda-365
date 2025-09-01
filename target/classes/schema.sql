DROP TABLE IF EXISTS agendamento;
DROP TABLE IF EXISTS cliente;
DROP TABLE IF EXISTS profissional;
DROP TABLE IF EXISTS servico;
DROP TABLE IF EXISTS recurso;
DROP TABLE IF EXISTS usuarios;
DROP TABLE IF EXISTS empresa;

CREATE TABLE empresa (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cnpj VARCHAR(18) NOT NULL UNIQUE,
    telefone VARCHAR(20),
    endereco VARCHAR(200),
    cidade VARCHAR(100),
    estado VARCHAR(2),
    cep VARCHAR(10),
    descricao TEXT,
    hora_abertura TIME DEFAULT '08:00:00',
    hora_fechamento TIME DEFAULT '18:00:00',
    intervalo_minutos INT DEFAULT 30,
    tipo_negocio VARCHAR(50),
    ativa BOOLEAN DEFAULT TRUE
);

CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    tipo_usuario VARCHAR(20) NOT NULL,
    empresa_id BIGINT,
    ativo BOOLEAN DEFAULT TRUE,
    
    CONSTRAINT fk_usuario_empresa FOREIGN KEY (empresa_id) REFERENCES empresa(id)
);

CREATE TABLE cliente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    empresa_id BIGINT,
    
    CONSTRAINT fk_cliente_empresa FOREIGN KEY (empresa_id) REFERENCES empresa(id)
);

CREATE TABLE profissional (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT,
    ativo BOOLEAN DEFAULT TRUE,
    especialidade VARCHAR(50),
    empresa_id BIGINT,
    
    CONSTRAINT fk_profissional_empresa FOREIGN KEY (empresa_id) REFERENCES empresa(id)
);

CREATE TABLE recurso (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    tipo_quadra VARCHAR(50),
    descricao TEXT,
    capacidade INT,
    ativo BOOLEAN DEFAULT TRUE,
    empresa_id BIGINT,
    
    CONSTRAINT fk_recurso_empresa FOREIGN KEY (empresa_id) REFERENCES empresa(id)
);

CREATE TABLE servico (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    duracao_em_minutos INT NOT NULL,
    preco DECIMAL(10, 2) NOT NULL,
    empresa_id BIGINT,
    recurso_id BIGINT,
    
    CONSTRAINT fk_servico_empresa FOREIGN KEY (empresa_id) REFERENCES empresa(id),
    CONSTRAINT fk_servico_recurso FOREIGN KEY (recurso_id) REFERENCES recurso(id)
);

CREATE TABLE agendamento (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cliente_id BIGINT NOT NULL,
    profissional_id BIGINT,
    recurso_id BIGINT,
    servico_id BIGINT NOT NULL,
    empresa_id BIGINT NOT NULL,
    data DATE NOT NULL,
    hora TIME NOT NULL,
    status VARCHAR(20) NOT NULL,

    CONSTRAINT fk_agendamento_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(id),
    CONSTRAINT fk_agendamento_profissional FOREIGN KEY (profissional_id) REFERENCES profissional(id),
    CONSTRAINT fk_agendamento_recurso FOREIGN KEY (recurso_id) REFERENCES recurso(id),
    CONSTRAINT fk_agendamento_servico FOREIGN KEY (servico_id) REFERENCES servico(id),
    CONSTRAINT fk_agendamento_empresa FOREIGN KEY (empresa_id) REFERENCES empresa(id),
    CONSTRAINT chk_profissional_ou_recurso CHECK (
        (profissional_id IS NOT NULL AND recurso_id IS NULL) OR 
        (profissional_id IS NULL AND recurso_id IS NOT NULL)
    )
);
