
CREATE DATABASE IF NOT EXISTS clean_express_db;
USE clean_express_db;

CREATE TABLE IF NOT EXISTS cliente (
    rut VARCHAR(12) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    direccion VARCHAR(150) NULL
);

CREATE TABLE IF NOT EXISTS orden_lavado (
    codigo_orden VARCHAR(8) PRIMARY KEY,
    rut_cliente VARCHAR(12) NOT NULL,
    fecha_ingreso DATE NOT NULL,
    peso_kg DECIMAL(4,2) NOT NULL,
    nivel_suciedad ENUM('NORMAL', 'ALTA', 'EXTREMA') NOT NULL,
    estado ENUM('RECIBIDO', 'EN_PROCESO', 'LISTO_PARA_RETIRO', 'ENTREGADO') NOT NULL DEFAULT 'RECIBIDO',
    tipo_servicio ENUM('COMUN', 'SECO', 'VOLUMEN') NOT NULL,
    costo_total INT NOT NULL,

    -- Lavado Común
    tipo_secado ENUM('SECADORA_A_CALOR', 'SECADO_AL_AIRE') NULL,
    incluye_doblado BOOLEAN NULL,

    -- Lavado en Seco
    tipo_prenda ENUM('TRAJE', 'VESTIDO_DE_FIESTA', 'ABRIGO', 'SEDA_LANA') NULL,
    cantidad_piezas INT NULL,

    -- Lavado de Volumen
    tipo_articulo ENUM('PLUMON', 'COBERTOR', 'CORTINAS', 'ALFOMBRA_PEQUENA') NULL,
    tamano ENUM('UNA_PLAZA', 'DOS_PLAZAS', 'KING') NULL,

    FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
);

INSERT INTO cliente (rut, nombre_completo, telefono, direccion) VALUES
('11111111-1', 'Camila Soto Muñoz', '987654321', 'Av. Colón 1450, Hualpén'),
('12345678-5', 'Matías Rojas Silva', '912345678', 'Los Carrera 890, Concepción'),
('15678901-1', 'Valentina Pérez Morales', '956781234', 'Aníbal Pinto 432, Talcahuano'),
('18234567-9', 'Sebastián Díaz Contreras', '943218765', 'O''Higgins 1120, Concepción'),
('9876543-3',  'María José Fernández', '976543210', NULL);

INSERT INTO orden_lavado (
    codigo_orden, rut_cliente, fecha_ingreso, peso_kg, nivel_suciedad, estado,
    tipo_servicio, costo_total, tipo_secado, incluye_doblado,
    tipo_prenda, cantidad_piezas, tipo_articulo, tamano
) VALUES
('ORD-0001', '11111111-1', '2026-12-10', 6.00, 'NORMAL', 'ENTREGADO', 'COMUN', 13500, 'SECADORA_A_CALOR', TRUE, NULL, NULL, NULL, NULL),
('ORD-0002', '12345678-5', '2026-12-12', 3.50, 'NORMAL', 'LISTO_PARA_RETIRO', 'SECO', 12000, NULL, NULL, 'TRAJE', 2, NULL, NULL),
('ORD-0003', '15678901-1', '2026-12-13', 4.80, 'ALTA', 'EN_PROCESO', 'VOLUMEN', 12000, NULL, NULL, NULL, NULL, 'PLUMON', 'KING'),
('ORD-0004', '18234567-9', '2026-12-14', 10.00, 'ALTA', 'RECIBIDO', 'COMUN', 23000, 'SECADO_AL_AIRE', FALSE, NULL, NULL, NULL, NULL),
('ORD-0005', '9876543-3',  '2026-12-15', 1.80, 'EXTREMA', 'RECIBIDO', 'SECO', 11700, NULL, NULL, 'VESTIDO_DE_FIESTA', 1, NULL, NULL),
('ORD-0006', '11111111-1', '2026-12-15', 7.50, 'NORMAL', 'RECIBIDO', 'VOLUMEN', 12000, NULL, NULL, NULL, NULL, 'ALFOMBRA_PEQUENA', 'DOS_PLAZAS');


