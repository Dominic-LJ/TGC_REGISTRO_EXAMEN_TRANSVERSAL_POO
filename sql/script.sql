DROP DATABASE IF EXISTS inventario_tcg;
CREATE DATABASE inventario_tcg;
USE inventario_tcg;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS carta_suelta;
DROP TABLE IF EXISTS carta_gradeada;
DROP TABLE IF EXISTS producto_sellado;
DROP TABLE IF EXISTS coleccionable;
DROP TABLE IF EXISTS comprador;
DROP TABLE IF EXISTS ESTADO_STOCK;
DROP TABLE IF EXISTS TIPO_COLECCIONABLE;
DROP TABLE IF EXISTS CLIENTE;

SET FOREIGN_KEY_CHECKS = 1;




CREATE TABLE COLECCIONABLE
(
    id_cart_colec                 VARCHAR(9)  NOT NULL ,
    nom_cart_colec                VARCHAR(50) NOT NULL ,
    prec_cart_colec               INT         NOT NULL ,
    anio_lanz_cart_colec          INT         NOT NULL ,
    CLIENTE_run_clie              VARCHAR(10) ,
    ESTADO_STOCK_id_est_sto       INT         NOT NULL ,
    TIPO_COLECCIONABLE_id_tip_col INT         NOT NULL
)
;

ALTER TABLE COLECCIONABLE
    ADD CONSTRAINT COLECCIONABLE_PK PRIMARY KEY ( id_cart_colec ) ;

CREATE TABLE CARTA_GRADEADA
(
    id_cart_colec   VARCHAR(9)   NOT NULL ,
    nota_carta_grad DECIMAL(3,1) NOT NULL ,
    emp_carta_grad  VARCHAR(15)  NOT NULL
)
;

ALTER TABLE CARTA_GRADEADA
    ADD CONSTRAINT CARTA_GRADEADA_PK PRIMARY KEY ( id_cart_colec ) ;

CREATE TABLE CARTA_SUELTA
(
    id_cart_colec     VARCHAR(9)  NOT NULL ,
    elem_cart_suel    VARCHAR(10) NOT NULL ,
    es_holo_cart_suel TINYINT(1)  NOT NULL
)
;

ALTER TABLE CARTA_SUELTA
    ADD CONSTRAINT CARTA_SUELTA_PK PRIMARY KEY ( id_cart_colec ) ;

CREATE TABLE CLIENTE
(
    run_clie VARCHAR(10) NOT NULL ,
    nom_clie VARCHAR(50) NOT NULL ,
    tel_clie CHAR(9)     NOT NULL
)
;

ALTER TABLE CLIENTE
    ADD CONSTRAINT CLIENTE_PK PRIMARY KEY ( run_clie ) ;



CREATE TABLE ESTADO_STOCK
(
    id_est_sto  INT         NOT NULL ,
    nom_est_sto VARCHAR(20) NOT NULL
)
;

ALTER TABLE ESTADO_STOCK
    ADD CONSTRAINT ESTADO_STOCK_PK PRIMARY KEY ( id_est_sto ) ;

CREATE TABLE PRODUCTO_SELLADO
(
    id_cart_colec       VARCHAR(9)  NOT NULL ,
    cant_sobr_prod_sell INT         NOT NULL ,
    est_prod_sell       VARCHAR(11) NOT NULL
)
;

ALTER TABLE PRODUCTO_SELLADO
    ADD CONSTRAINT PRODUCTO_SELLADO_PK PRIMARY KEY ( id_cart_colec ) ;

CREATE TABLE TIPO_COLECCIONABLE
(
    id_tip_col  INT         NOT NULL ,
    nom_tip_col VARCHAR(20) NOT NULL
)
;

ALTER TABLE TIPO_COLECCIONABLE
    ADD CONSTRAINT TIPO_COLECCIONABLE_PK PRIMARY KEY ( id_tip_col ) ;

ALTER TABLE CARTA_GRADEADA
    ADD CONSTRAINT CARTA_GRADEADA_COLECCIONABLE_FK FOREIGN KEY
        (
         id_cart_colec
            )
        REFERENCES COLECCIONABLE
            (
             id_cart_colec
                )
        ON DELETE CASCADE
;

ALTER TABLE CARTA_SUELTA
    ADD CONSTRAINT CARTA_SUELTA_COLECCIONABLE_FK FOREIGN KEY
        (
         id_cart_colec
            )
        REFERENCES COLECCIONABLE
            (
             id_cart_colec
                )
        ON DELETE CASCADE
;

ALTER TABLE COLECCIONABLE
    ADD CONSTRAINT COLECCIONABLE_CLIENTE_FK FOREIGN KEY
        (
         CLIENTE_run_clie
            )
        REFERENCES CLIENTE
            (
             run_clie
                )
;

ALTER TABLE COLECCIONABLE
    ADD CONSTRAINT COLECCIONABLE_ESTADO_STOCK_FK FOREIGN KEY
        (
         ESTADO_STOCK_id_est_sto
            )
        REFERENCES ESTADO_STOCK
            (
             id_est_sto
                )
;

ALTER TABLE COLECCIONABLE
    ADD CONSTRAINT COLECCIONABLE_TIPO_COLECCIONABLE_FK FOREIGN KEY
        (
         TIPO_COLECCIONABLE_id_tip_col
            )
        REFERENCES TIPO_COLECCIONABLE
            (
             id_tip_col
                )
;

ALTER TABLE PRODUCTO_SELLADO
    ADD CONSTRAINT PRODUCTO_SELLADO_COLECCIONABLE_FK FOREIGN KEY
        (
         id_cart_colec
            )
        REFERENCES COLECCIONABLE
            (
             id_cart_colec
                )
        ON DELETE CASCADE
;
INSERT INTO ESTADO_STOCK (id_est_sto, nom_est_sto) VALUES
                                                       (1, 'En bodega'),
                                                       (2, 'En venta'),
                                                       (3, 'Listo para retiro'),
                                                       (4, 'Entregado');

INSERT INTO TIPO_COLECCIONABLE (id_tip_col, nom_tip_col) VALUES
                                                             (1, 'Carta suelta'),
                                                             (2, 'Carta gradeada'),
                                                             (3, 'Producto sellado');

INSERT INTO CLIENTE (run_clie, nom_clie, tel_clie) VALUES
    ('11111111-1', 'Ines Trellado', '980081359');

INSERT INTO COLECCIONABLE (id_cart_colec, nom_cart_colec, prec_cart_colec,
                           anio_lanz_cart_colec, CLIENTE_run_clie, ESTADO_STOCK_id_est_sto,
                           TIPO_COLECCIONABLE_id_tip_col)
VALUES ('TCG-1-001', 'Mew',7500 , 2015, NULL, 1, 1);

INSERT INTO CARTA_SUELTA (id_cart_colec, elem_cart_suel, es_holo_cart_suel)
VALUES ('TCG-1-001', 'Planta', 0);

INSERT INTO COLECCIONABLE (id_cart_colec, nom_cart_colec, prec_cart_colec,
                           anio_lanz_cart_colec, CLIENTE_run_clie, ESTADO_STOCK_id_est_sto,
                           TIPO_COLECCIONABLE_id_tip_col)
VALUES ('TCG-1-002', 'Pawmi', 1000, 2020, NULL, 1, 1);

INSERT INTO CARTA_SUELTA (id_cart_colec, elem_cart_suel, es_holo_cart_suel)
VALUES ('TCG-1-002', 'Fuego', 1);