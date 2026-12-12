DROP DATABASE IF EXISTS maximarket;
CREATE DATABASE maximarket CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE maximarket;

CREATE TABLE tipo_producto (
                               id_tipo      INT          NOT NULL,
                               descripcion  VARCHAR(20)  NOT NULL,
                               CONSTRAINT pk_tipo_producto PRIMARY KEY (id_tipo),
                               CONSTRAINT uq_tipo_producto_descripcion UNIQUE (descripcion)
);

CREATE TABLE estado_producto (
                                 id_estado    INT          NOT NULL,
                                 descripcion  VARCHAR(20)  NOT NULL,
                                 CONSTRAINT pk_estado_producto PRIMARY KEY (id_estado),
                                 CONSTRAINT uq_estado_producto_descripcion UNIQUE (descripcion)
);

CREATE TABLE proveedor (
                           codigo    CHAR(6)       NOT NULL,
                           rut       VARCHAR(10)   NOT NULL,
                           nombre    VARCHAR(60)   NOT NULL,
                           telefono  CHAR(9)       NOT NULL,
                           CONSTRAINT pk_proveedor PRIMARY KEY (codigo),
                           CONSTRAINT uq_proveedor_rut UNIQUE (rut)
);

CREATE TABLE producto (
                          codigo             CHAR(6)       NOT NULL,
                          id_tipo            INT           NOT NULL,
                          nombre             VARCHAR(50)   NOT NULL,
                          marca              VARCHAR(30)   NOT NULL,
                          precio_costo       INT           NOT NULL,
                          stock              INT           NOT NULL,
                          id_estado          INT           NOT NULL,
                          codigo_proveedor   CHAR(6)       NOT NULL,
                          fecha_vencimiento  DATE          NULL,
                          volumen            DECIMAL(3,2)  NULL,
                          contenido_ml       INT           NULL,
                          subtipo            VARCHAR(20)   NOT NULL,
                          CONSTRAINT pk_producto PRIMARY KEY (codigo),
                          CONSTRAINT fk_producto_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_producto (id_tipo),
                          CONSTRAINT fk_producto_estado FOREIGN KEY (id_estado) REFERENCES estado_producto (id_estado),
                          CONSTRAINT fk_producto_proveedor FOREIGN KEY (codigo_proveedor) REFERENCES proveedor (codigo),
                          CONSTRAINT ck_producto_costo CHECK (precio_costo > 0),
                          CONSTRAINT ck_producto_stock CHECK (stock >= 0),
                          CONSTRAINT ck_producto_volumen CHECK (volumen IS NULL OR volumen BETWEEN 0.1 AND 5),
                          CONSTRAINT ck_producto_contenido CHECK (contenido_ml IS NULL OR contenido_ml BETWEEN 100 AND 5000)
);

INSERT INTO tipo_producto (id_tipo, descripcion) VALUES (1, 'Alimenticio');
INSERT INTO tipo_producto (id_tipo, descripcion) VALUES (2, 'Bebida');
INSERT INTO tipo_producto (id_tipo, descripcion) VALUES (3, 'Limpieza');

INSERT INTO estado_producto (id_estado, descripcion) VALUES (1, 'Registrado');
INSERT INTO estado_producto (id_estado, descripcion) VALUES (2, 'Disponible');
INSERT INTO estado_producto (id_estado, descripcion) VALUES (3, 'Descontinuado');
