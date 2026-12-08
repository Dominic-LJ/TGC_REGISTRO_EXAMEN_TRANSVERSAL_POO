-- =====================================================================
-- inventario_tcg : script de creación (versión revisada)
-- Cambios respecto a la versión original están marcados con [CAMBIO]
-- ADVERTENCIA: los DROP TABLE borran los datos existentes. Ejecutar
-- este script una sola vez (o solo cuando se desee reiniciar la BD).
-- =====================================================================
CREATE DATABASE IF NOT EXISTS inventario_tcg
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;   -- [CAMBIO] tildes/ñ
USE inventario_tcg;

DROP TABLE IF EXISTS carta_gradeada;
DROP TABLE IF EXISTS carta_suelta;
DROP TABLE IF EXISTS producto_sellado;
DROP TABLE IF EXISTS coleccionable;
DROP TABLE IF EXISTS estado_stock;
DROP TABLE IF EXISTS tipo_coleccionable;
DROP TABLE IF EXISTS cliente;

-- RUT guardado sin puntos, con guión y K mayúscula (ej.: 12345678-K)
CREATE TABLE cliente (
    run_clie VARCHAR(10) NOT NULL,
    nom_clie VARCHAR(50) NOT NULL,                       -- [CAMBIO] 15 -> 50
    tel_clie CHAR(9)     NOT NULL,                       -- [CAMBIO] INT -> CHAR(9)
    CONSTRAINT cliente_pk PRIMARY KEY (run_clie),
    CONSTRAINT cliente_tel_ck CHECK (tel_clie REGEXP '^[0-9]{9}$')
);

CREATE TABLE estado_stock (
    id_est_sto  TINYINT     NOT NULL,
    nom_est_sto VARCHAR(20) NOT NULL,
    CONSTRAINT estado_stock_pk PRIMARY KEY (id_est_sto)
);

CREATE TABLE tipo_coleccionable (
    id_tip_col  TINYINT     NOT NULL,
    nom_tip_col VARCHAR(20) NOT NULL,
    CONSTRAINT tipo_coleccionable_pk PRIMARY KEY (id_tip_col)
);

-- [CAMBIO] Datos base obligatorios: sin ellos las FK impiden registrar
INSERT INTO estado_stock (id_est_sto, nom_est_sto) VALUES
    (1, 'En bodega'),
    (2, 'En venta'),
    (3, 'Listo para retiro'),
    (4, 'Entregado');

INSERT INTO tipo_coleccionable (id_tip_col, nom_tip_col) VALUES
    (1, 'Carta suelta'),
    (2, 'Carta gradeada'),
    (3, 'Producto sellado');

CREATE TABLE coleccionable (
    id_cart_colec        VARCHAR(9)  NOT NULL,           -- TCG-1-001
    nom_cart_colec       VARCHAR(50) NOT NULL,           -- [CAMBIO] 25 -> 50
    prec_cart_colec      INT         NOT NULL,
    anio_lanz_cart_colec SMALLINT    NOT NULL,
    run_clie             VARCHAR(10) NULL,               -- [CAMBIO] 13 -> 10 (igual a cliente)
    id_est_sto           TINYINT     NOT NULL,
    id_tip_col           TINYINT     NOT NULL,
    CONSTRAINT coleccionable_pk PRIMARY KEY (id_cart_colec),
    CONSTRAINT col_cliente_fk FOREIGN KEY (run_clie)
        REFERENCES cliente (run_clie),
    CONSTRAINT col_estado_stock_fk FOREIGN KEY (id_est_sto)
        REFERENCES estado_stock (id_est_sto),
    CONSTRAINT col_tipo_col_fk FOREIGN KEY (id_tip_col)
        REFERENCES tipo_coleccionable (id_tip_col),
    -- [CAMBIO] reglas de dominio también a nivel de BD
    CONSTRAINT col_id_ck   CHECK (id_cart_colec REGEXP '^TCG-[1-3]-[0-9]{3}$'),
    CONSTRAINT col_prec_ck CHECK (prec_cart_colec >= 0),
    CONSTRAINT col_anio_ck CHECK (anio_lanz_cart_colec BETWEEN 1996 AND 2026)
);

CREATE TABLE carta_gradeada (
    id_cart_colec   VARCHAR(9)   NOT NULL,
    nota_carta_grad DECIMAL(3,1) NOT NULL,
    emp_carta_grad  VARCHAR(15)  NOT NULL,
    CONSTRAINT carta_gradeada_pk PRIMARY KEY (id_cart_colec),
    CONSTRAINT cg_coleccionable_fk FOREIGN KEY (id_cart_colec)
        REFERENCES coleccionable (id_cart_colec)
        ON DELETE CASCADE,
    CONSTRAINT cg_nota_ck CHECK (nota_carta_grad BETWEEN 1.0 AND 10.0)   -- [CAMBIO]
);

CREATE TABLE carta_suelta (
    id_cart_colec     VARCHAR(9)  NOT NULL,
    elem_cart_suel    VARCHAR(10) NOT NULL,
    es_holo_cart_suel TINYINT(1)  NOT NULL,
    CONSTRAINT carta_suelta_pk PRIMARY KEY (id_cart_colec),
    CONSTRAINT cs_coleccionable_fk FOREIGN KEY (id_cart_colec)
        REFERENCES coleccionable (id_cart_colec)
        ON DELETE CASCADE
);

CREATE TABLE producto_sellado (
    id_cart_colec       VARCHAR(9)  NOT NULL,
    cant_sobr_prod_sell TINYINT     NOT NULL,
    est_prod_sell       VARCHAR(11) NOT NULL,
    CONSTRAINT producto_sellado_pk PRIMARY KEY (id_cart_colec),
    CONSTRAINT ps_coleccionable_fk FOREIGN KEY (id_cart_colec)
        REFERENCES coleccionable (id_cart_colec)
        ON DELETE CASCADE,
    CONSTRAINT ps_sobres_ck CHECK (cant_sobr_prod_sell > 0),             -- [CAMBIO]
    CONSTRAINT ps_estado_ck CHECK (est_prod_sell IN ('Mal estado','Buen estado','Prístino'))  -- [CAMBIO]
);
