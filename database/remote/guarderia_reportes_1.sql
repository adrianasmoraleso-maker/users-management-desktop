-- =====================================================================
-- DDL de la base remota de reportes (CEA 17 - Guardería)
-- Motor: MySQL 8 / TiDB Cloud (compatible con MySQL). Sin triggers.
--
-- Contiene SOLO las tablas que usan las 5 consultas implementadas en la
-- aplicación de consola (CEA 2, 9, 11, 12 y 39) y las tablas padre que
-- exigen sus claves foráneas. Es un subconjunto del DER / modelo relacional
-- completo del CEA: los nombres, tipos y restricciones son idénticos.
--
-- Orden de ejecución: 01_ddl (este archivo) -> 02_dml.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS guarderia_reportes
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE guarderia_reportes;

CREATE TABLE guarderia (
  id_guarderia int NOT NULL,
  telefono_contacto varchar(20) NOT NULL,
  PRIMARY KEY (id_guarderia)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE persona (
  ci varchar(20) NOT NULL,
  primer_nombre varchar(50) NOT NULL,
  segundo_nombre varchar(50) DEFAULT NULL,
  primer_apellido varchar(50) NOT NULL,
  segundo_apellido varchar(50) DEFAULT NULL,
  direccion varchar(150) NOT NULL,
  PRIMARY KEY (ci)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE responsable_pago (
  ci varchar(20) NOT NULL,
  cuenta_bancaria_cifrada varbinary(255) NOT NULL,
  PRIMARY KEY (ci),
  KEY idx_responsable_pago_ci (ci),
  CONSTRAINT fk_responsable_pago_persona FOREIGN KEY (ci) REFERENCES persona (ci) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE nino (
  matricula varchar(20) NOT NULL,
  primer_nombre varchar(50) NOT NULL,
  segundo_nombre varchar(50) DEFAULT NULL,
  primer_apellido varchar(50) NOT NULL,
  segundo_apellido varchar(50) DEFAULT NULL,
  fecha_nacimiento date NOT NULL,
  fecha_ingreso date NOT NULL,
  fecha_baja date DEFAULT NULL,
  direccion varchar(150) DEFAULT NULL,
  ci_responsable varchar(20) NOT NULL,
  relacion_responsable varchar(10) NOT NULL,
  PRIMARY KEY (matricula),
  KEY idx_nino_ci_responsable (ci_responsable),
  CONSTRAINT fk_nino_responsable FOREIGN KEY (ci_responsable) REFERENCES responsable_pago (ci) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT nino_chk_1 CHECK (relacion_responsable IN ('FAMILIAR','CONOCIDO')),
  CONSTRAINT nino_chk_2 CHECK (fecha_nacimiento < fecha_ingreso),
  CONSTRAINT nino_chk_3 CHECK (fecha_baja >= fecha_ingreso)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE categoria_ingrediente (
  id_categoria smallint NOT NULL,
  nombre varchar(40) NOT NULL,
  PRIMARY KEY (id_categoria),
  UNIQUE KEY nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ingrediente (
  nombre varchar(60) NOT NULL,
  id_categoria smallint NOT NULL,
  PRIMARY KEY (nombre),
  KEY idx_ingrediente_id_categoria (id_categoria),
  CONSTRAINT fk_ingrediente_categoria FOREIGN KEY (id_categoria) REFERENCES categoria_ingrediente (id_categoria) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE nino_alergia (
  matricula varchar(20) NOT NULL,
  ingrediente varchar(60) NOT NULL,
  PRIMARY KEY (matricula,ingrediente),
  KEY idx_nino_alergia_matricula (matricula),
  KEY idx_nino_alergia_ingrediente (ingrediente),
  CONSTRAINT fk_nino_alergia_ingrediente FOREIGN KEY (ingrediente) REFERENCES ingrediente (nombre) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_nino_alergia_nino FOREIGN KEY (matricula) REFERENCES nino (matricula) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE asistencia (
  matricula varchar(20) NOT NULL,
  fecha date NOT NULL,
  hora_llegada time NOT NULL,
  PRIMARY KEY (matricula,fecha),
  KEY idx_asistencia_matricula (matricula),
  CONSTRAINT fk_asistencia_nino FOREIGN KEY (matricula) REFERENCES nino (matricula) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE menu (
  numero_menu int NOT NULL AUTO_INCREMENT,
  descripcion varchar(200) NOT NULL,
  PRIMARY KEY (numero_menu)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE menu_ofrecido (
  numero_menu int NOT NULL,
  fecha date NOT NULL,
  PRIMARY KEY (numero_menu,fecha),
  KEY idx_menu_ofrecido_numero_menu (numero_menu),
  CONSTRAINT fk_menu_ofrecido_menu FOREIGN KEY (numero_menu) REFERENCES menu (numero_menu) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE consumo_menu (
  matricula varchar(20) NOT NULL,
  fecha date NOT NULL,
  numero_menu int NOT NULL,
  PRIMARY KEY (matricula,fecha),
  KEY idx_consumo_menu_matricula_fecha (matricula,fecha),
  KEY idx_consumo_menu_menu_fecha (numero_menu,fecha),
  CONSTRAINT fk_consumo_asistencia FOREIGN KEY (matricula, fecha) REFERENCES asistencia (matricula, fecha) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_consumo_menu_ofrecido FOREIGN KEY (numero_menu, fecha) REFERENCES menu_ofrecido (numero_menu, fecha) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE tarifa_vigencia (
  id_tarifa int NOT NULL AUTO_INCREMENT,
  id_guarderia int NOT NULL,
  costo_fijo_mensual decimal(12,2) NOT NULL,
  tarifa_diaria_comida decimal(12,2) NOT NULL,
  vigente_desde date NOT NULL,
  PRIMARY KEY (id_tarifa),
  UNIQUE KEY id_guarderia (id_guarderia,vigente_desde),
  KEY idx_tarifa_vigencia_id_guarderia (id_guarderia),
  CONSTRAINT fk_tarifa_guarderia FOREIGN KEY (id_guarderia) REFERENCES guarderia (id_guarderia) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
