CREATE TABLE obra (
    id SERIAL PRIMARY KEY,
    titulo VARCHAR(100) NOT NULL,
    autor VARCHAR(100) NOT NULL,
    ativa BOOLEAN NOT NULL DEFAULT TRUE,
    tipo_obra VARCHAR(30) NOT NULL,

    resolucao VARCHAR(50),
    software_utilizado VARCHAR(100),

    numero_poligonos INTEGER,
    engine VARCHAR(100),

    algoritmo VARCHAR(100),
    seed BIGINT,

    CONSTRAINT obra_unica UNIQUE (titulo, autor)
);

CREATE TABLE avaliacao (
    id SERIAL PRIMARY KEY,
    obra_id INTEGER NOT NULL,
    usuario VARCHAR(100) NOT NULL,
    nota INTEGER NOT NULL,
    comentario TEXT,

    CONSTRAINT avaliacao_obra_fk
        FOREIGN KEY (obra_id)
        REFERENCES obra (id)
        ON DELETE CASCADE,

    CONSTRAINT nota_valida
        CHECK (nota BETWEEN 0 AND 10)
);

CREATE TABLE exposicao (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE exposicao_obra (
    exposicao_id INTEGER NOT NULL,
    obra_id INTEGER NOT NULL,

    PRIMARY KEY (exposicao_id, obra_id),

    CONSTRAINT exposicao_fk
        FOREIGN KEY (exposicao_id)
        REFERENCES exposicao (id)
        ON DELETE CASCADE,

    CONSTRAINT obra_fk
        FOREIGN KEY (obra_id)
        REFERENCES obra (id)
        ON DELETE CASCADE
);