-- =========================================================================
-- EVALUACIÓN FINAL TRANSVERSAL (DSY1102 - SECCIÓN 005D) - SISTEMA PRINTEXPRESS
-- Docente: Eduardo Baeza | Integrantes: Noelia Contreras y Alan Uribe
-- Motor: MySQL 8.0+ | Normalización: 3FN (Herencia Table-Per-Type)
-- =========================================================================

DROP DATABASE IF EXISTS printexpress_db;
CREATE DATABASE printexpress_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE printexpress_db;

CREATE TABLE cliente (
    rut VARCHAR(12) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    tipo_cliente VARCHAR(20) NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT chk_tipo_cliente CHECK (tipo_cliente IN ('Particular', 'Empresa'))
);

CREATE TABLE orden_impresion (
    codigo VARCHAR(8) NOT NULL,
    rut_cliente VARCHAR(12) NOT NULL,
    tipo_orden VARCHAR(30) NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    cantidad_ejemplares INT NOT NULL,
    urgencia VARCHAR(15) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Recibido',
    precio_total DECIMAL(10, 2) NOT NULL,
    CONSTRAINT pk_orden PRIMARY KEY (codigo),
    CONSTRAINT fk_orden_cliente FOREIGN KEY (rut_cliente)
        REFERENCES cliente(rut) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_cantidad CHECK (cantidad_ejemplares BETWEEN 1 AND 5000),
    CONSTRAINT chk_urgencia CHECK (urgencia IN ('Normal', 'Urgente')),
    CONSTRAINT chk_estado CHECK (estado IN ('Recibido', 'En diseño', 'En producción', 'Entregado')),
    CONSTRAINT chk_tipo_orden CHECK (tipo_orden IN ('ImpresionDocumento', 'PendonPublicitario', 'TarjetaPresentacion'))
);

CREATE TABLE impresion_documento (
    codigo VARCHAR(8) NOT NULL,
    tamano_papel VARCHAR(20) NOT NULL,
    tipo_impresion VARCHAR(20) NOT NULL,
    CONSTRAINT pk_imp_doc PRIMARY KEY (codigo),
    CONSTRAINT fk_imp_doc_orden FOREIGN KEY (codigo) REFERENCES orden_impresion(codigo) ON DELETE CASCADE,
    CONSTRAINT chk_tamano_papel CHECK (tamano_papel IN ('Carta', 'Oficio', 'Doble Carta')),
    CONSTRAINT chk_tipo_impresion CHECK (tipo_impresion IN ('Blanco y Negro', 'Color'))
);

CREATE TABLE pendon_publicitario (
    codigo VARCHAR(8) NOT NULL,
    ancho_cm INT NOT NULL,
    material_lona VARCHAR(25) NOT NULL,
    CONSTRAINT pk_pendon PRIMARY KEY (codigo),
    CONSTRAINT fk_pendon_orden FOREIGN KEY (codigo) REFERENCES orden_impresion(codigo) ON DELETE CASCADE,
    CONSTRAINT chk_ancho_cm CHECK (ancho_cm BETWEEN 50 AND 300),
    CONSTRAINT chk_material_lona CHECK (material_lona IN ('PVC Mate', 'PVC Brillante', 'Tela Mesh'))
);

CREATE TABLE tarjeta_presentacion (
    codigo VARCHAR(8) NOT NULL,
    tipo_acabado VARCHAR(25) NOT NULL,
    doble_cara BOOLEAN NOT NULL,
    CONSTRAINT pk_tarjeta PRIMARY KEY (codigo),
    CONSTRAINT fk_tarjeta_orden FOREIGN KEY (codigo) REFERENCES orden_impresion(codigo) ON DELETE CASCADE,
    CONSTRAINT chk_tipo_acabado CHECK (tipo_acabado IN ('Simple', 'Laminado Mate', 'Barniz UV'))
);

INSERT INTO cliente VALUES
('18456789-2', 'Camila Valdés Rojas', '987654321', 'Particular'),
('76543210-K', 'Constructora Andes SpA', '912345678', 'Empresa'),
('15987654-3', 'Matías Soto Muñoz', '955443322', 'Particular');

INSERT INTO orden_impresion VALUES
('ORD-0145', '18456789-2', 'ImpresionDocumento', 'Tesis de Grado empastada', 100, 'Normal', 'En producción', 36500.00),
('ORD-2890', '76543210-K', 'PendonPublicitario', 'Pendón fachada proyecto inmobiliario', 2, 'Urgente', 'En diseño', 50400.00),
('ORD-3012', '15987654-3', 'TarjetaPresentacion', 'Tarjetas corporativas estudio jurídico', 200, 'Normal', 'Recibido', 66000.00);

INSERT INTO impresion_documento VALUES ('ORD-0145', 'Doble Carta', 'Color');
INSERT INTO pendon_publicitario VALUES ('ORD-2890', 150, 'Tela Mesh');
INSERT INTO tarjeta_presentacion VALUES ('ORD-3012', 'Barniz UV', TRUE);
