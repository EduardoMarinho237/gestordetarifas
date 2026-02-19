CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE tabela_tarifaria (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID NOT NULL DEFAULT uuid_generate_v4(),
    nome VARCHAR(100) NOT NULL,
    vigencia_inicio DATE NOT NULL,
    vigencia_fim DATE NULL,
    visivel BOOLEAN NOT NULL DEFAULT TRUE,
    deletado_em TIMESTAMP WITH TIME ZONE NULL,
    atualizado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

ALTER TABLE tabela_tarifaria ADD CONSTRAINT uk_tabela_tarifaria_uuid
UNIQUE (uuid);

CREATE TABLE categoria_tarifa (
    id BIGSERIAL PRIMARY KEY,
    categoria VARCHAR(50) NOT NULL,
    tabela_tarifaria_id BIGINT NOT NULL,
    atualizado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    FOREIGN KEY (tabela_tarifaria_id) REFERENCES tabela_tarifaria(id) ON DELETE CASCADE
);

CREATE TABLE faixa_consumo (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID NOT NULL DEFAULT uuid_generate_v4(),
    inicio INTEGER NOT NULL,
    fim INTEGER,
    valor_unitario DECIMAL(10,2) NOT NULL,
    categoria_tarifa_id BIGINT NOT NULL,
    visivel BOOLEAN NOT NULL DEFAULT TRUE,
    deletado_em TIMESTAMP WITH TIME ZONE NULL,
    atualizado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    FOREIGN KEY (categoria_tarifa_id) REFERENCES categoria_tarifa(id) ON DELETE CASCADE
);

CREATE TABLE calculo (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID NOT NULL DEFAULT uuid_generate_v4(),
    consumo_informado INTEGER NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    tabela_tarifaria_id BIGINT NOT NULL,
    tabela_tarifaria_uuid UUID NOT NULL,
    data_hora_calculo TIMESTAMP WITH TIME ZONE NOT NULL,
    valor_total DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (tabela_tarifaria_id) REFERENCES tabela_tarifaria(id)
);

ALTER TABLE calculo ADD CONSTRAINT uk_calculo_uuid
UNIQUE (uuid);

CREATE TABLE calculo_detalhe_faixa (
    id BIGSERIAL PRIMARY KEY,
    calculo_id BIGINT NOT NULL,
    ordem INTEGER NOT NULL,
    inicio_faixa INTEGER NOT NULL,
    fim_faixa INTEGER,
    consumo_na_faixa INTEGER NOT NULL,
    valor_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (calculo_id) REFERENCES calculo(id) ON DELETE CASCADE
);

ALTER TABLE tabela_tarifaria ADD CONSTRAINT chk_tabela_tarifaria_vigencia_valida
CHECK (vigencia_fim IS NULL OR vigencia_fim >= vigencia_inicio);

ALTER TABLE categoria_tarifa ADD CONSTRAINT uk_categoria_tabela 
UNIQUE (categoria, tabela_tarifaria_id);

ALTER TABLE faixa_consumo ADD CONSTRAINT uk_faixa_consumo_uuid
UNIQUE (uuid);

ALTER TABLE faixa_consumo ADD CONSTRAINT uk_faixa_categoria 
UNIQUE (inicio, fim, categoria_tarifa_id);

ALTER TABLE faixa_consumo ADD CONSTRAINT chk_faixa_valida 
CHECK (fim IS NULL OR fim > inicio);

ALTER TABLE faixa_consumo ADD CONSTRAINT chk_valor_unitario_positivo 
CHECK (valor_unitario > 0);

ALTER TABLE faixa_consumo ADD CONSTRAINT chk_inicio_positivo 
CHECK (inicio >= 0);


ALTER TABLE calculo ADD CONSTRAINT chk_valor_total_positivo 
CHECK (valor_total >= 0);


ALTER TABLE calculo_detalhe_faixa ADD CONSTRAINT chk_subtotal_positivo 
CHECK (subtotal >= 0);

ALTER TABLE calculo_detalhe_faixa ADD CONSTRAINT chk_valor_unitario_positivo 
CHECK (valor_unitario > 0);

ALTER TABLE calculo_detalhe_faixa ADD CONSTRAINT chk_inicio_faixa_positivo 
CHECK (inicio_faixa >= 0);

ALTER TABLE calculo_detalhe_faixa ADD CONSTRAINT chk_faixa_valida 
CHECK (fim_faixa IS NULL OR fim_faixa >= inicio_faixa);


CREATE INDEX idx_tabela_tarifaria_uuid ON tabela_tarifaria(uuid);
CREATE INDEX idx_faixa_consumo_uuid ON faixa_consumo(uuid);
CREATE INDEX idx_faixa_consumo_visivel ON faixa_consumo(visivel);

CREATE INDEX idx_calculo_uuid ON calculo(uuid);
CREATE INDEX idx_calculo_data_hora_calculo ON calculo(data_hora_calculo DESC);
CREATE INDEX idx_calculo_categoria ON calculo(categoria);
CREATE INDEX idx_calculo_tabela_tarifaria_id ON calculo(tabela_tarifaria_id);
