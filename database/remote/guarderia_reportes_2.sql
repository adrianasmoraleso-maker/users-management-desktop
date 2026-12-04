-- =====================================================================
-- DML de la base remota de reportes: datos de prueba FICTICIOS del CEA 17.
-- Ejecutar después de guarderia_reportes_1.sql.
-- Las cuentas bancarias están cifradas con AES (clave de práctica) y son ficticias.
-- =====================================================================
USE guarderia_reportes;

-- guarderia
INSERT INTO guarderia VALUES (1,'6056645500');

-- persona
INSERT INTO persona VALUES ('1001','Marta','Lucía','Pérez','Gómez','Av. Pedro de Heredia #45-20, Cartagena'),('1002','Carlos','Andrés','Rojas','Díaz','Carrera 5 #20-10, Cartagena'),('1003','Ana','María','Torres','Beltrán','Bocagrande, Cra 2 #8-30, Cartagena'),('1004','Julián',NULL,'Herrera',NULL,'Manga, Cl 24 #20-15, Cartagena'),('1005','Sofía',NULL,'Mendoza','Ríos','Crespo, Cl 70 #1-20, Cartagena'),('1007','Hernán',NULL,'Vega','Lara','El Bosque, Tv 54 #30-12, Cartagena'),('1099','Pedro',NULL,'Castillo',NULL,'Turbaco, Cl 15 #5-60'),('2001','Diana','Marcela','Salas','Peña','Getsemaní, Cl 29 #10-15, Cartagena'),('2002','Esteban',NULL,'Mora',NULL,'Pie de la Popa, Cl 31 #18-40, Cartagena'),('2003','Camila','Andrea','Ortiz',NULL,'Bocagrande, Cra 3 #5-22, Cartagena'),('2004','Ricardo',NULL,'Paternina','Lora','Manga, Cl 25 #21-08, Cartagena'),('2005','Valentina',NULL,'Arrieta',NULL,'Crespo, Cl 68 #3-14, Cartagena'),('2006','Mauricio','José','Cabarcas',NULL,'Turbaco, Cl 12 #4-30');

-- responsable_pago
INSERT INTO responsable_pago VALUES ('1001',X'99263206c7b835ba23df1e8c1e70f55e'),('1002',X'3d3ebd6193490fd769e2e5abdcbd2d50'),('1003',X'2aa0d20f6f79db641af79bef5706336f'),('1004',X'77d718174dc874602fd4650c91795ee9'),('1007',X'6993cdd3c2c47167d5b04a845aa313cd');

-- nino
INSERT INTO nino VALUES ('N001','Mateo',NULL,'Pérez','Gómez','2023-03-15','2026-02-01',NULL,'Calle 31 #12-50, Cartagena','1001','FAMILIAR'),('N002','Valeria',NULL,'Rojas',NULL,'2022-08-20','2026-02-01',NULL,'Carrera 5 #20-10, Cartagena','1002','FAMILIAR'),('N003','Samuel',NULL,'Torres','Beltrán','2023-01-10','2026-03-01',NULL,'Bocagrande, Cra 2 #8-30, Cartagena','1003','FAMILIAR'),('N004','Isabella',NULL,'Herrera',NULL,'2022-11-05','2026-03-01',NULL,'Manga, Cl 24 #20-15, Cartagena','1004','FAMILIAR'),('N005','Thiago',NULL,'Pérez','Gómez','2021-06-30','2025-01-15','2026-06-30','Av. Pedro de Heredia #45-20, Cartagena','1001','FAMILIAR'),('N006','Camila',NULL,'Mendoza',NULL,'2023-05-12','2026-09-01',NULL,'Carrera 5 #20-10, Cartagena','1002','CONOCIDO');

-- categoria_ingrediente
INSERT INTO categoria_ingrediente VALUES (3,'Cereales'),(4,'Frutas'),(2,'Frutos secos y semillas'),(1,'Lácteos'),(5,'Proteínas'),(6,'Verduras');

-- ingrediente
INSERT INTO ingrediente VALUES ('Leche',1),('Queso',1),('Almendra',2),('Maní',2),('Arroz',3),('Harina de trigo',3),('Banano',4),('Huevo de gallina',5),('Pollo',5);

-- nino_alergia
INSERT INTO nino_alergia VALUES ('N001','Maní'),('N002','Huevo de gallina'),('N003','Leche'),('N004','Almendra');

-- asistencia
INSERT INTO asistencia VALUES ('N001','2026-11-02','07:00:00'),('N001','2026-11-03','07:55:00'),('N002','2026-11-02','07:30:00'),('N002','2026-11-03','08:00:00'),('N003','2026-11-02','07:30:00'),('N003','2026-11-03','08:15:00'),('N004','2026-11-02','07:30:00');

-- menu
INSERT INTO menu VALUES (1,'Menú del día 1: desayuno'),(2,'Menú del día 2: almuerzo'),(3,'Menú del día 3: merienda'),(4,'Menú del día 4: prueba de cascada');

-- menu_ofrecido
INSERT INTO menu_ofrecido VALUES (1,'2026-11-02'),(1,'2026-11-03'),(2,'2026-11-02'),(2,'2026-11-05'),(3,'2026-11-03');

-- consumo_menu
INSERT INTO consumo_menu VALUES ('N001','2026-11-02',1),('N002','2026-11-02',1),('N003','2026-11-02',1),('N001','2026-11-03',1),('N004','2026-11-02',2),('N002','2026-11-03',3);

-- tarifa_vigencia
INSERT INTO tarifa_vigencia VALUES (1,1,472500.00,12600.00,'2026-01-01'),(2,1,504000.00,13650.00,'2026-07-01');
