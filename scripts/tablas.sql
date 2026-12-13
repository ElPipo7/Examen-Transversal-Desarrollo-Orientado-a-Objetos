CREATE DATABASE IF NOT EXISTS sonidosur_db;
USE sonidosur_db;

CREATE TABLE TIPO_EQUIPO (
                             id_tipo INT PRIMARY KEY,
                             descripcion VARCHAR(30) NOT NULL UNIQUE
);

-- Datos iniciales (Catálogo de tipos)
INSERT INTO TIPO_EQUIPO (id_tipo, descripcion) VALUES (1, 'Sistema de Sonido');
INSERT INTO TIPO_EQUIPO (id_tipo, descripcion) VALUES (2, 'Iluminación Escénica');
INSERT INTO TIPO_EQUIPO (id_tipo, descripcion) VALUES (3, 'Pantalla / Proyección');

CREATE TABLE CLIENTE (
                         rut VARCHAR(9) PRIMARY KEY,
                         nombre_razon_social VARCHAR(100) NOT NULL,
                         telefono VARCHAR(9) NOT NULL,
                         correo VARCHAR(100) NOT NULL
);

CREATE TABLE EQUIPO_AUDIOVISUAL (
    codigo_inventario VARCHAR(10) PRIMARY KEY,
    id_tipo INT NOT NULL,
    marca VARCHAR(60) NOT NULL,
    modelo VARCHAR(60) NOT NULL,
    dias_arriendo INT NOT NULL,
    valor_comercial DOUBLE NOT NULL,
    estado VARCHAR(30) NOT NULL,
    rut_cliente VARCHAR(9) NOT NULL,
    potencia_watts INT NULL,
    tipo_sistema VARCHAR(30) NULL,
    tipo_tecnologia VARCHAR(30) NULL,
    consumo_electrico_watts INT NULL,
    tamano_pulgadas INT NULL,
    resolucion VARCHAR(20) NULL,
    CONSTRAINT fk_equipo_tipo FOREIGN KEY (id_tipo) REFERENCES TIPO_EQUIPO(id_tipo),
    CONSTRAINT fk_equipo_cliente FOREIGN KEY (rut_cliente) REFERENCES CLIENTE(rut)
);
