# 🧸 Sistema de Gestión para Guardería - Arquitectura Hexagonal (users-menagement-desktop-hezagonal-ddd)

## 📋 Información Académica del Estudiante

| Campo | Detalle |
| :--- | :--- |
| **Estudiante** | Adriana Morales O. |
| **Identificación Académica** | 3er Semestre |
| **Institución** | Universidad de Cartagena |
| **Programa Académico** | Ingeniería de Software |
| **Asignatura** | Desarrollo de Software |
| **Tutor / Docente** | Jhon Carlos Arrieta Arrieta |

---

## 🏫 Sistema Desarrollado (Caso de Estudio: Guardería)

El proyecto es una aplicación Desktop de consola que hace CRUDL y control de acceso de usuarios, escrita en **Java**, con **arquitectura Hexagonal**, enfoque **DDD**, buenas prácticas y Clean Code. Es un ejemplo de proyecto Java con hexagonal para los alumnos de UdeC.

Este fork lo extiendo con el caso de estudio de una **Guardería Infantil (CEA Guardería)**:

- **Gestión de niños:** se agrega la entidad `Child` (tabla `nino` del CEA) con las operaciones CRUDL (crear, buscar, listar, actualizar y eliminar), siguiendo la misma arquitectura hexagonal y las mismas convenciones que la entidad `User`. Los casos de uso de `User` no se modificaron.
- **Examen final:** la aplicación ejecuta **5 consultas del CEA** contra una **base de datos remota**, **exporta** el resultado a **JSON, Excel y PDF** (patrón Strategy) y **notifica por correo** (SMTP con JavaMail) que se generó un reporte.

La persistencia usa **MySQL con JDBC puro**, sin ORM.

---

## 🛠️ Tecnologías y Requisitos

- **Lenguaje:** Java 17 o superior (probado con JDK 21)
- **Gestor de dependencias y construcción:** Apache Maven 3.9 o superior
- **Base de datos local:** MySQL 8.0.16 o superior (las restricciones `CHECK` se aplican desde esa versión)
- **Base de datos remota (reportes):** servicio compatible con MySQL (TiDB Cloud)
- **Paradigma:** Orientación a Objetos / Arquitectura Hexagonal (Ports & Adapters) con DDD
- **Persistencia:** JDBC puro con `PreparedStatement` (sin ORM)
- **Correo:** JavaMail (SMTP)
- **Pruebas:** JUnit 5 y Mockito (no requieren base de datos)
- **Cobertura:** JaCoCo (reporte en `target/site/jacoco/index.html`)

### 📦 Dependencias Principales

El proyecto gestiona sus dependencias con Maven (`pom.xml`, versión del proyecto `1.4`) e incluye:

- **Lombok (`1.18.36`):** reducción de código repetitivo.
- **MySQL Connector/J (`9.3.0`):** conexión JDBC a MySQL.
- **JavaMail (`1.6.2`):** envío de correos por SMTP.
- **BCrypt (`0.10.2`):** hashing de contraseñas.
- **Jakarta Validation + Hibernate Validator + Expressly:** validaciones en entorno standalone.
- **Gson (`2.11.0`), Apache POI (`5.4.1`) y OpenPDF (`2.0.3`):** exportación a JSON, Excel y PDF.
- **SLF4J Simple (`2.0.16`) y Log4j (`2.26.1`, redirigido a SLF4J):** registros.
- **JUnit 5 (`5.11.4`) y Mockito (`5.15.2`):** pruebas unitarias.
- **JaCoCo (`0.8.11`):** cobertura de código.

---

## 🎯 Casos de Uso Integrados al Fork

### Gestión de niños (`Child`)

- Crear, buscar, listar, actualizar y eliminar niños.
- Los datos viven en MySQL (tabla `nino`).

### Examen final: consultas, reportes y notificaciones

- Ejecutar 5 consultas del CEA contra la base remota.
- Exportar el resultado a JSON, Excel o PDF.
- Notificar por correo que se generó un reporte.
- Todo se usa desde el menú de consola, opciones **12 a 16**.

---

## ⚙️ Ejecución del Proyecto

### 1. Preparar la base de datos

El script oficial es `database/guarderia_app.sql`. Crea la base `guarderia_app` con las tablas que usa la aplicación (`users`, `persona`, `responsable_pago` y `nino`) y datos semilla.

```
# Windows (símbolo del sistema o PowerShell)
cmd /c "mysql -u root -p < database\guarderia_app.sql"

# Linux / macOS
mysql -u root -p < database/guarderia_app.sql
```

También se incluye `database/backup_guarderia_app.sql`, una copia de seguridad (`mysqldump`) de la misma base, que se restaura con el mismo comando.

Después crea un usuario de MySQL para la aplicación:

```sql
CREATE USER 'guarderia_app'@'localhost' IDENTIFIED BY 'tu_contraseña';
GRANT SELECT, INSERT, UPDATE, DELETE ON guarderia_app.* TO 'guarderia_app'@'localhost';
```

Datos semilla: usuario `admin@example.com` (contraseña `Admin1234!`) y dos responsables de pago con cédula `1001` y `1002`.

> `src/main/resources/schema.sql` es el script original del repositorio base (crea `crud_usuarios`) y se conserva sin cambios. Para ejecutar este proyecto se usa `database/guarderia_app.sql`.

### 2. Configurar la aplicación

Editar `src/main/resources/application.properties` **solo en su equipo** con los datos de su MySQL:

```
db.host=localhost
db.port=3306
db.name=guarderia_app
db.username=guarderia_app
db.password=tu_contraseña
```

No se subieron ninguna de las credenciales al repositorio. La sección `smtp.*` solo la usan los casos de uso de `User` (correos al crear o actualizar un usuario). Si no se configuran con un SMTP válido, esas operaciones se guardan en la base, pero muestran un mensaje de error de envío de correo. No afecta a `Child`.

### 3. Ejecutar

Ejecute  la clase `com.jcaa.usersmanagement.Main` desde el IDE. El menú ofrece:

| Opción | Operación |
| :--- | :--- |
| 1 a 6 | Usuarios: listar, buscar, crear, actualizar, eliminar y login |
| 7 | Listar niños |
| 8 | Buscar niño por matrícula |
| 9 | Crear niño |
| 10 | Actualizar niño |
| 11 | Eliminar niño |
| 12 a 16 | Consultas y reportes del CEA (ver sección del examen final) |
| 0 | Salir |

### 4. Pruebas

```
mvn test      # ejecuta las pruebas unitarias
mvn verify    # además genera el reporte de cobertura en target/site/jacoco/index.html
```

Las pruebas usan JUnit 5 y Mockito, y no requieren base de datos.

---

## 🏗️ Arquitectura Hexagonal de `Child`

### Estructura del Proyecto

```text
domain/
├── 📁 model/          ChildModel                      (agregado; valida sus invariantes)
├── 📁 valueobject/    ChildId, ChildFullName, ChildAddress, GuardianId
├── 📁 enums/          GuardianRelationship            (FAMILIAR, CONOCIDO)
├── 📁 event/          ChildCreated / ChildUpdated / ChildDeleted DomainEvent
└── 📁 exception/      Invalid*Exception, ChildNotFoundException, ChildAlreadyExistsException
application/
├── 📁 port/in/        CreateChildUseCase, GetChildByIdUseCase, GetAllChildrenUseCase,
│                      UpdateChildUseCase, DeleteChildUseCase           (puertos de entrada)
├── 📁 port/out/       SaveChildPort, UpdateChildPort, GetChildByIdPort,
│                      GetAllChildrenPort, DeleteChildPort              (puertos de salida)
└── 📁 service/        *ChildService (implementan los casos de uso), dto/command, dto/query, mapper
infrastructure/
├── 📁 adapter/persistence/   ChildRepositoryMySQL (adaptador JDBC), dto, entity, mapper
├── 📁 entrypoint/desktop/    ChildController, handlers de la CLI, DTO y mappers
└── 📁 config/                DependencyContainer (ensamblaje manual de dependencias)
```

### Flujo de una operación (por ejemplo, crear un niño)

```text
CLI (CreateChildHandler)
  → ChildController
    → CreateChildUseCase          (puerto de entrada)
      → CreateChildService        (aplicación)
        → SaveChildPort           (puerto de salida)
          → ChildRepositoryMySQL  (adaptador JDBC)
            → MySQL
```

Las dependencias apuntan siempre hacia adentro: `infrastructure` depende de `application`, y `application` depende de `domain`. El dominio no depende de ningún framework ni de JDBC.

---

## 🏛️ Detalle de las Capas

### Dominio (`domain`)
Contiene el agregado `ChildModel`, los Value Objects (`ChildId`, `ChildFullName`, `ChildAddress`, `GuardianId`), el enum `GuardianRelationship`, los eventos de dominio y las excepciones que protegen las invariantes del sistema.

### Aplicación (`application`)
Contiene los puertos de entrada (casos de uso), los puertos de salida y los servicios `*ChildService` que implementan los casos de uso, junto con sus DTOs (`command`, `query`) y mappers.

### Infraestructura (`infrastructure`)
Contiene el adaptador de persistencia `ChildRepositoryMySQL` (JDBC), los entrypoints de escritorio (`ChildController`, handlers de la CLI, DTO y mappers) y la configuración, donde `DependencyContainer` ensambla las dependencias de forma manual.

---

## 📏 Reglas de Negocio

- La matrícula (`ChildId`) identifica al niño y no puede repetirse.
- La fecha de nacimiento debe ser estrictamente anterior a la fecha de ingreso.
- La fecha de baja es opcional y, si existe, debe ser igual o posterior a la fecha de ingreso.
- La relación con el responsable solo puede ser `FAMILIAR` o `CONOCIDO`.
- El responsable debe existir previamente en `responsable_pago`.
- Segundo nombre, segundo apellido y dirección son opcionales (se guardan como `NULL`).

---

## 💡 Decisiones de Diseño

- `ChildModel` valida sus invariantes en un constructor explícito, de modo que ninguna ruta (crear, actualizar o reconstruir desde la base) pueda producir un niño inválido.
- Las fechas viajan como texto `yyyy-MM-dd` en los DTO y se convierten a `LocalDate` en los mappers.
- Los eventos de dominio de `Child` están definidos y probados, pero ningún servicio los publica (igual que ocurre con los de `User`).
- Las dependencias se ensamblan de forma manual en `DependencyContainer`.
- No se usa ORM: la persistencia es JDBC puro.

---

## 🌿 Flujo de Trabajo en Git

Ramas cortas por caso de uso o capa (`feat/create-child-usecase`, `feat/child-persistence-adapter`...), Pull Requests hacia `main` de este fork con un máximo de 10 archivos, y mensajes de commit con Conventional Commits (`feat:`, `test:`, `docs:`, `chore:`).

---

# 📝 Examen Final: Consultas, Reportes y Notificaciones (CEA Guardería)

La aplicación de consola ahora ejecuta **5 consultas del CEA** contra una **base de datos remota**, **exporta** el resultado a **JSON, Excel y PDF** (patrón Strategy) y **notifica por correo** (SMTP con JavaMail) que se generó un reporte. Todo se usa desde el menú de consola, opciones **12 a 16**. No se usa ORM: las consultas son SQL con JDBC y `PreparedStatement`.

## 🔍 Consultas Implementadas

| Opción | CEA | Consulta | Filtros | Tablas | Resultado esperado con los datos de prueba |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 12 | 2 | Detalles de un niño | matrícula | `nino` | `N001` → Mateo Pérez Gómez, nació 2023-03-15, ingresó 2026-02-01, sin fecha de baja |
| 13 | 9 | Días que un niño comió en un mes (agregación `COUNT DISTINCT`) | matrícula, mes `yyyy-MM` | `nino`, `consumo_menu` | `N001`, `2026-11` → 2 días |
| 14 | 11 | Costo mensual total: costo fijo + días comidos × tarifa diaria | matrícula, mes | `nino`, `consumo_menu`, `tarifa_vigencia` | `N001`, `2026-11` → 504000.00 + 2 × 13650.00 = **531300.00** |
| 15 | 12 | Niños con alergias (cruce + `COUNT` y `GROUP_CONCAT`) | ninguno | `nino`, `nino_alergia` | 4 niños: N001 Maní, N002 Huevo de gallina, N003 Leche, N004 Almendra |
| 16 | 39 | Niños con alergia a una categoría de ingredientes (cruce de 4 tablas) | categoría (por defecto `Lácteos`) | `nino`, `nino_alergia`, `ingrediente`, `categoria_ingrediente` | `Lácteos` → N003 Samuel Torres Beltrán (Leche); `Frutos secos y semillas` → N001 (Maní) y N004 (Almendra) |

Cumple lo pedido: filtros parametrizados (opciones 12, 13, 14 y 16), cruces entre tablas (14, 15 y 16) y agregaciones útiles para el caso (13, 14 y 15).

## ▶️ Cómo se Usa

1. Ejecutar la aplicación y elegir una opción entre **12 y 16**.
2. Escribir los filtros que pida (matrícula, mes `yyyy-MM`, categoría).
3. Se imprime la tabla. Luego se ofrece **exportar** (1 JSON, 2 Excel, 3 PDF, 0 no exportar).
4. Si la exportación fue exitosa, se pregunta si se desea **enviar la notificación por correo**.

La exportación y la notificación muestran **cada una su estado** (`[OK]` / `[FAILED]`). Si el correo falla, el archivo exportado se conserva. Los archivos quedan en la carpeta `reports/` (configurable con `report.export.dir`) con nombres como `cea_12_children_with_registered_allergies_20261201_101500.pdf`.

El correo incluye **solo** el nombre de la consulta, la fecha, el formato y la cantidad de registros; nunca contraseñas ni datos del reporte.

## 🔐 Configuración (Credenciales Fuera del Repositorio)

`src/main/resources/application.properties` solo contiene **valores de ejemplo**. Las credenciales reales van en un archivo local que **Git ignora**:

1. Copiar `application-local.properties.example` a `application-local.properties` (junto al `pom.xml`).
2. Completar los valores. Lo definido ahí sobrescribe a `application.properties`.
3. Alternativa: variables de entorno. Cada clave se convierte a mayúsculas con guiones bajos (`report.db.password` → `REPORT_DB_PASSWORD`, `smtp.password` → `SMTP_PASSWORD`).

Parámetros necesarios para ejecutar el proyecto:

| Clave | Para qué sirve | Ejemplo |
| :--- | :--- | :--- |
| `db.*` | MySQL local del CRUD de usuarios y niños (se mantiene como antes) | `localhost:3306` |
| `report.db.host` / `report.db.port` | Servidor remoto de los reportes | `gateway01.<región>.prod.aws.tidbcloud.com` / `4000` |
| `report.db.name` | Base remota | `guarderia_reportes` |
| `report.db.username` / `report.db.password` | Usuario de la base remota | (no se muestran aqui en el repositorio) |
| `report.db.ssl.mode` | TLS (los servicios gestionados lo exigen) | `VERIFY_IDENTITY` |
| `smtp.host` / `smtp.port` | Servidor SMTP usado por JavaMail | `587` (puerto) |
| `smtp.username` / `smtp.password` | Usuario y contraseña (o llave) SMTP | (no se muestran aqui en el repositorio) |
| `smtp.from.address` / `smtp.from.name` | Remitente del correo | |
| `report.notification.to` | Cuenta de prueba que recibe la notificación | |
| `report.export.dir` | Carpeta de los archivos exportados | `reports` |

> Las credenciales de la base remota y del SMTP **no están en el repositorio**: se entregan por separado (o se configuran en `application-local.properties`).

## 🗄️ Base de Datos Remota (Migración)

La base remota es un servicio compatible con MySQL (TiDB Cloud). Los scripts están en `database/remote/` y se ejecutan en este orden:

1. `guarderia_reporte_1.sql`: crea la base `guarderia_reportes` y las 12 tablas que usan las consultas (las 5 tablas de las consultas más las tablas padre que exigen sus claves foráneas). No incluye triggers.
2. `guarderia_reportes_2.sql`: datos de prueba **ficticios** del CEA.

Los nombres, tipos y restricciones son idénticos a los del DER y el modelo relacional del CEA; la base remota es un **subconjunto** de ese modelo (solo lo que necesitan las consultas implementadas).

- Ubicación del DER y del modelo relacional (carpeta `docs/`):
    - [DER](docs/DER_Guarderia.svg)
    - [DER Draw.io](docs/DER_Guarderia.drawio)
    - [Modelo relacional](docs/MR_Guarderia.png)

## 🏗️ Arquitectura de los Reportes

```text
Menú de consola (opciones 12-16)
  └─ XxxReportHandler ──► ReportFlow ──► ReportController
                                           ├─ RunReportUseCase     ◄ RunReportService
                                           │     └─ ReportQueryPort ◄ ReportRepositoryJdbc (JDBC + PreparedStatement)
                                           │           └─ ConnectionProvider ◄ RemoteConnectionProvider (TLS)
                                           ├─ ExportReportUseCase  ◄ ExportReportService   (contexto del Strategy)
                                           │     └─ ReportExportStrategy ◄ JsonReportExportStrategy
                                           │                             ◄ ExcelReportExportStrategy
                                           │                             ◄ PdfReportExportStrategy
                                           └─ NotifyReportUseCase  ◄ ReportNotificationService
                                                 └─ EmailSenderPort ◄ JavaMailEmailSenderAdapter (SMTP / JavaMail)
```

- **Puertos de salida:** `ReportQueryPort`, `ReportExportStrategy` y `EmailSenderPort` (ya existente).
- **Strategy:** `ReportExportStrategy` es el contrato común; hay un exportador por formato y `ExportReportService` elige el correcto según el formato.
- **Persistencia remota:** `ReportRepositoryJdbc` abre una conexión por consulta con `RemoteConnectionProvider`. Si la base remota no responde, la consola informa el fallo y vuelve al menú; el resto de la aplicación sigue funcionando.
- **Adaptador SMTP:** `JavaMailEmailSenderAdapter` + `SmtpConfig`, configurados con JavaMail.

## 🧪 Manejo de Fallos (para Probar)

- **Base remota caída:** poner una contraseña incorrecta en `report.db.password` (o un host inválido) y ejecutar cualquier opción 12-16: se muestra `[FAILED] The report could not be generated` y se regresa al menú.
- **Correo fallido:** poner una llave incorrecta en `smtp.password`: el archivo exportado se conserva y se muestra `[FAILED] E-mail notification` por separado del `[OK] Export`.

## ✅ Pruebas del Examen Final

```
mvn test
```

Las pruebas nuevas cubren el modelo (`ReportResult`), los servicios (consulta, exportación y notificación, con puertos falsos), las tres estrategias de exportación, la configuración y el flujo de la consola (base caída, exportación exitosa y correo fallido).

## 🌿 Flujo de Trabajo en Git (Examen Final)

Ramas cortas por funcionalidad y Pull Requests hacia `main` (máximo 10 archivos por PR):

| PR | Rama | Contenido |
| :--- | :--- | :--- |
| 1 | `chore/externalize-config-and-remote-db-scripts` | Configuración externa, `.gitignore` y scripts de la base remota |
| 2 | `feat/report-domain-model` | Modelo de dominio de los reportes |
| 3 | `feat/report-application-ports` | Puertos y DTOs de la capa de aplicación |
| 4 | `feat/report-application-services` | Servicios de consulta, exportación y notificación |
| 5 | `feat/report-jdbc-adapter` | Adaptador JDBC y conexión remota |
| 6 | `feat/export-strategy` | Estrategias JSON, Excel y PDF |
| 7 | `feat/report-cli-handlers` | Controlador, impresor y handlers de consola |
| 8 | `feat/report-wiring` | Opciones del menú y cableado de dependencias |
| 9 | `docs/report-readme` | Esta documentación |
