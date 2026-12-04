CREATE TABLE cliente (
    id BIGINT NOT NULL AUTO_INCREMENT,
    ativo BOOLEAN NOT NULL,
    bairro VARCHAR(255),
    cep VARCHAR(255),
    cidade VARCHAR(255),
    complemento VARCHAR(255),
    cpf_cnpj VARCHAR(14) NOT NULL,
    data_cadastro DATE NOT NULL,
    email VARCHAR(50) NOT NULL,
    estado INTEGER,
    logradouro VARCHAR(255),
    nome VARCHAR(50) NOT NULL,
    numero VARCHAR(255),
    sexo VARCHAR(9),
    celular VARCHAR(11) NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id),
    CONSTRAINT uk_cliente_cpf_cnpj UNIQUE (cpf_cnpj),
    CONSTRAINT uk_cliente_email UNIQUE (email)
);

CREATE TABLE traje (
    id BIGINT NOT NULL AUTO_INCREMENT,
    condicao VARCHAR(13) NOT NULL,
    cor VARCHAR(8) NOT NULL,
    data_cadastro DATETIME(6) NOT NULL,
    descricao VARCHAR(200) NOT NULL,
    estampa VARCHAR(17) NOT NULL,
    genero VARCHAR(9) NOT NULL,
    imagem_url LONGTEXT,
    nome VARCHAR(50) NOT NULL,
    status VARCHAR(10) NOT NULL,
    tamanho VARCHAR(2) NOT NULL,
    tecido VARCHAR(10) NOT NULL,
    textura VARCHAR(9) NOT NULL,
    tipo VARCHAR(8) NOT NULL,
    valor_item DECIMAL(8, 2) NOT NULL,
    CONSTRAINT pk_traje PRIMARY KEY (id)
);

CREATE INDEX idx_traje_status ON traje (status);

CREATE TABLE medida (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cintura DECIMAL(5, 2) NOT NULL,
    data_medida DATE NOT NULL,
    manga DECIMAL(5, 2) NOT NULL,
    sexo VARCHAR(9) NOT NULL,
    id_cliente BIGINT NOT NULL,
    CONSTRAINT pk_medida PRIMARY KEY (id),
    CONSTRAINT fk_medida_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id)
);

CREATE TABLE medida_feminina (
    id BIGINT NOT NULL,
    altura_busto DECIMAL(5, 2) NOT NULL,
    corpo DECIMAL(5, 2) NOT NULL,
    comprimento_vestido DECIMAL(5, 2) NOT NULL,
    decote DECIMAL(5, 2) NOT NULL,
    ombro DECIMAL(5, 2) NOT NULL,
    quadril DECIMAL(5, 2) NOT NULL,
    raio_busto DECIMAL(5, 2) NOT NULL,
    CONSTRAINT pk_medida_feminina PRIMARY KEY (id),
    CONSTRAINT fk_medida_feminina_medida FOREIGN KEY (id) REFERENCES medida (id)
);

CREATE TABLE medida_masculina (
    id BIGINT NOT NULL,
    barra DECIMAL(5, 2) NOT NULL,
    colarinho DECIMAL(5, 2) NOT NULL,
    torax DECIMAL(5, 2) NOT NULL,
    CONSTRAINT pk_medida_masculina PRIMARY KEY (id),
    CONSTRAINT fk_medida_masculina_medida FOREIGN KEY (id) REFERENCES medida (id)
);

CREATE TABLE aluguel (
    id BIGINT NOT NULL AUTO_INCREMENT,
    data_aluguel DATE NOT NULL,
    data_devolucao DATE NOT NULL,
    data_retirada DATE NOT NULL,
    ocasiao VARCHAR(18),
    observacoes VARCHAR(200),
    status VARCHAR(9) NOT NULL,
    valor_desconto DECIMAL(8, 2),
    valor_multa DECIMAL(8, 2) NOT NULL,
    valor_total DECIMAL(8, 2) NOT NULL,
    id_cliente BIGINT NOT NULL,
    CONSTRAINT pk_aluguel PRIMARY KEY (id),
    CONSTRAINT fk_aluguel_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id)
);

CREATE INDEX idx_aluguel_status ON aluguel (status);
CREATE INDEX idx_aluguel_status_data_devolucao ON aluguel (status, data_devolucao);

CREATE TABLE item_aluguel (
    id BIGINT NOT NULL AUTO_INCREMENT,
    id_aluguel BIGINT NOT NULL,
    id_traje BIGINT NOT NULL,
    CONSTRAINT pk_item_aluguel PRIMARY KEY (id),
    CONSTRAINT fk_item_aluguel_aluguel FOREIGN KEY (id_aluguel) REFERENCES aluguel (id),
    CONSTRAINT fk_item_aluguel_traje FOREIGN KEY (id_traje) REFERENCES traje (id)
);

CREATE TABLE devolucao (
    id BIGINT NOT NULL AUTO_INCREMENT,
    data_devolucao DATE NOT NULL,
    observacoes VARCHAR(200),
    valor_multa DECIMAL(8, 2),
    id_aluguel BIGINT NOT NULL,
    CONSTRAINT pk_devolucao PRIMARY KEY (id),
    CONSTRAINT fk_devolucao_aluguel FOREIGN KEY (id_aluguel) REFERENCES aluguel (id)
);

CREATE TABLE conta_financeira (
    id BIGINT NOT NULL AUTO_INCREMENT,
    data_liquidacao DATE,
    data_vencimento DATE NOT NULL,
    descricao VARCHAR(150) NOT NULL,
    fornecedor VARCHAR(100),
    tipo VARCHAR(10) NOT NULL,
    valor DECIMAL(10, 2) NOT NULL,
    versao BIGINT,
    id_aluguel BIGINT,
    id_cliente BIGINT,
    CONSTRAINT pk_conta_financeira PRIMARY KEY (id),
    CONSTRAINT fk_conta_financeira_aluguel FOREIGN KEY (id_aluguel) REFERENCES aluguel (id),
    CONSTRAINT fk_conta_financeira_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id)
);

CREATE INDEX idx_financeiro_tipo_data_vencimento ON conta_financeira (tipo, data_vencimento);
CREATE INDEX idx_financeiro_tipo_data_liquidacao_vencimento ON conta_financeira (tipo, data_liquidacao, data_vencimento);