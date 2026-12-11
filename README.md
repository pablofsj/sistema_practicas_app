# Sistema de Prácticas · Colegio Técnico Profesional

Aplicación web para gestionar el registro de prácticas profesionales de estudiantes egresados de
enseñanza media. Estudiantes y profesores trabajan sobre la misma información con permisos distintos:
los estudiantes administran sus propias prácticas y los profesores supervisan, crean, actualizan y
eliminan registros de cualquier estudiante, además de gestionar empresas y revisar la auditoría.

La interfaz sigue un estilo **Bento Grid corporativo-educacional**, con tarjetas de distintos tamaños,
paleta azul/verde, navegación lateral y diseño responsive.

---

## Tabla de contenidos

1. [Funcionalidades](#funcionalidades)
2. [Stack tecnológico](#stack-tecnológico)
3. [Patrón de diseño y arquitectura](#patrón-de-diseño-y-arquitectura)
4. [Análisis y elección de sistemas de bases de datos](#análisis-y-elección-de-sistemas-de-bases-de-datos)
5. [Configuración de conexiones](#configuración-de-conexiones)
6. [Modelo de datos](#modelo-de-datos)
7. [Seguridad y roles](#seguridad-y-roles)
8. [Validaciones y auditoría](#validaciones-y-auditoría)
9. [Componentes y controladores](#componentes-y-controladores)
10. [Rutas de la aplicación](#rutas-de-la-aplicación)
11. [Requisitos](#requisitos)
12. [Pasos de ejecución](#pasos-de-ejecución)
13. [Pruebas automatizadas](#pruebas-automatizadas)
14. [Estructura de directorios](#estructura-de-directorios)
15. [Capturas de pantalla](#capturas-de-pantalla)
16. [Cumplimiento de la rúbrica](#cumplimiento-de-la-rúbrica)
17. [Notas para producción](#notas-para-producción)

---

## Funcionalidades

### Perfil estudiante

- **Crear** una práctica propia indicando empresa, profesor supervisor, jefe directo, fechas,
  actividades y horas.
- **Leer** únicamente sus propias prácticas, con búsqueda por empresa/supervisor y filtro por estado.
- **Actualizar** sus registros mientras sean suyos.
- **Eliminar** sus propios registros, dejando constancia en la auditoría.
- Ver el avance del período, días restantes y horas acumuladas en el panel.

### Perfil profesor

- **Crear** prácticas a nombre de cualquier estudiante.
- **Leer** todos los registros, con búsqueda por estudiante, empresa o profesor y filtro por estado.
- **Actualizar** cualquier práctica: fechas, empresa, supervisor, jefe directo, estado, horas y
  actividades.
- **Eliminar** cualquier registro.
- **Gestionar empresas**: crear, consultar, actualizar, activar/desactivar y eliminar solo si no
  tienen prácticas asociadas.
- **Auditoría**: revisar la bitácora detallada de cambios (MongoDB) y el historial relacional de
  revisiones (Hibernate Envers) de cada práctica.

### Transversal

- Inicio de sesión con Spring Security y contraseñas BCrypt.
- Control de acceso por rol y verificación de propiedad del registro en la capa de servicio.
- Validación de formularios en servidor con Jakarta Bean Validation y reglas de negocio.
- Mensajes flash, páginas de error 403/404/400 y confirmación antes de eliminar.
- Panel con métricas, distribución por estado, próximos términos y actividad reciente.
- Datos de demostración precargados solo cuando la base está vacía.

---

## Stack tecnológico

| Capa | Tecnología |
| --- | --- |
| Lenguaje | Java 21 |
| Backend | Spring Boot 3.5.6, Spring MVC, Spring Data JPA |
| Base de datos relacional | PostgreSQL 18 |
| Base de datos no relacional | MongoDB 8 (bitácora de auditoría) |
| Persistencia y auditoría | Hibernate ORM, Hibernate Envers, JPA Auditing |
| Seguridad | Spring Security 6, BCrypt, CSRF, sesiones HTTP |
| Vistas | Thymeleaf 3.1, HTML5, CSS3 y JavaScript |
| Build y pruebas | Maven Wrapper, JUnit 5, AssertJ, MockMvc, H2 para tests |
| Herramientas de UI | CSS Grid, variables CSS, SVG inline, JavaScript nativo |

No se usan frameworks de frontend ni CDN externos: los estilos, iconos y scripts viven dentro del
proyecto, por lo que la aplicación funciona sin conexión a Internet.

---

## Patrón de diseño y arquitectura

El proyecto usa **MVC en capas** con los patrones **Repository**, **DTO** y **Service Layer**:

```
Navegador → Spring Security → Controller → Service (@Transactional) → Repository → PostgreSQL
                                   │
                                   ├── DTO validado con Bean Validation
                                   ├── Auditoría en MongoDB (después del commit)
                                   └── Vista Thymeleaf
```

| Capa | Responsabilidad | Ejemplos |
| --- | --- | --- |
| `controller` | Recibe HTTP, valida el formulario, prepara el modelo y redirige. | `PracticaController`, `EmpresaController` |
| `service` | Reglas de negocio, permisos por rol, transacciones y auditoría. | `PracticaService`, `EmpresaService` |
| `repository` | Acceso a datos con Spring Data JPA / MongoDB. | `PracticaRepository`, `EventoAuditoriaRepository` |
| `model` | Entidades JPA y documentos Mongo. | `Persona`, `Estudiante`, `Practica` |
| `dto` | Formularios validados y proyecciones. | `PracticaForm`, `EmpresaForm` |
| `config` | Seguridad, auditoría JPA, datos demo y listener de Envers. | `SecurityConfig`, `DataInitializer` |
| `templates` / `static` | Vistas Thymeleaf, CSS y JavaScript. | `inicio.html`, `estilos.css` |

**Justificación breve:** separar controlador, servicio y repositorio permite que las reglas de
negocio y los permisos se prueben sin navegador, evita duplicar validaciones en las plantillas y
facilita cambiar la interfaz sin tocar el dominio. Las operaciones de escritura están delimitadas con
`@Transactional`; las lecturas usan `@Transactional(readOnly = true)`. Los formularios usan DTO para
no exponer entidades directamente y las vistas siguen el patrón Post/Redirect/Get.

---

## Análisis y elección de sistemas de bases de datos

El sistema necesita dos tipos de información:

1. **Datos transaccionales y relacionales**: personas con herencia, prácticas, empresas, relaciones
   muchos-a-uno y restricciones de integridad. Requieren ACID, claves foráneas y consultas por joins.
2. **Bitácora de auditoría**: eventos de solo anexado, con estructura variable (lista de cambios por
   evento), alto volumen de escritura y consultas por entidad/fecha. Un documento flexible encaja
   mejor que una tabla rígida.

### Comparativa de SGBD

| SGBD | Modelo | Licencia / costo | ACID | Integración Spring | JSON / documentos | Fortalezas | Limitaciones | Uso en el proyecto |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| **PostgreSQL** | Relacional-objeto | Open source (PostgreSQL) | Sí, completo | Excelente (`spring-boot-starter-data-jpa`) | JSONB nativo | Integridad fuerte, MVCC, índices avanzados, joins, herencia, extensiones, gran rendimiento en concurrencia | Configuración inicial algo mayor que SQLite | **Elegido** para datos transaccionales |
| MySQL | Relacional | Open source (GPL) / comercial | Sí | Excelente | JSON | Muy popular, sencillo de operar, buen rendimiento en lecturas | Menos funciones avanzadas y extensiones que PostgreSQL; menor riqueza en tipos/consultas | Descartado |
| MariaDB | Relacional | Open source (GPL) | Sí | Excelente | JSON | Compatible con MySQL, comunidad activa | Ecosistema y funciones avanzadas más limitadas que PostgreSQL | Descartado |
| SQL Server | Relacional | Comercial | Sí | Muy buena | JSON | Herramientas empresariales, buen soporte | Costo de licencia y dependencia de Windows/SQL Server | Descartado |
| Oracle Database | Relacional-objeto | Comercial | Sí | Buena | JSON | Robustez y escalabilidad empresarial | Costo elevado y complejidad operativa | Descartado |
| SQLite | Relacional embebido | Dominio público | Sí (monousuario) | Buena | JSON1 | Cero configuración, ideal para prototipos | Concurrencia limitada y sin servidor centralizado | Descartado para producción |
| **MongoDB** | Documental (NoSQL) | Open source (SSPL) / Atlas | Consistencia configurable | Excelente (`spring-boot-starter-data-mongodb`) | Documentos BSON | Esquema flexible, escritura rápida, documentos anidados, TTL e índices | No es ideal para joins ni transacciones relacionales complejas | **Elegido** solo para la bitácora de auditoría |
| Redis | Clave-valor | Open source (BSD) | Parcial | Excelente | Estructuras clave-valor | Latencia muy baja, caché y sesiones | No es un almacén documental ni de reportes; persistencia secundaria | Descartado |

### Decisión

- **PostgreSQL** es el motor principal porque el dominio es relacional, requiere integridad
  referencial, herencia de personas, joins para reportes y transacciones seguras. Además ya está
  instalado en el entorno de desarrollo y Spring Data JPA lo soporta de forma nativa. Su soporte de
  índices, MVCC y `JSONB` permite crecer sin cambiar de motor.
- **MongoDB** se usa únicamente para la bitácora de auditoría: cada evento puede tener una lista
  variable de cambios, se escribe después del commit y se consulta por entidad/fecha. Así se
  demuestra una conexión a un sistema **no relacional** sin comprometer la consistencia de los datos
  transaccionales.

---

## Configuración de conexiones

Las conexiones se declaran en `src/main/resources/application.properties` y todas las credenciales
pueden sobreescribirse con variables de entorno.

### PostgreSQL (relacional)

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/practicas}
spring.datasource.username=${DB_USER:practicas}
spring.datasource.password=${DB_PASSWORD:practicas}
spring.datasource.driver-class-name=org.postgresql.Driver

spring.datasource.hikari.pool-name=PracticasHikari
spring.datasource.hikari.maximum-pool-size=${DB_POOL_MAX:12}
spring.datasource.hikari.minimum-idle=${DB_POOL_MIN:3}
spring.datasource.hikari.connection-timeout=10000
spring.datasource.hikari.idle-timeout=300000
spring.datasource.hikari.max-lifetime=1200000
spring.datasource.hikari.leak-detection-threshold=20000
spring.datasource.hikari.connection-test-query=SELECT 1
```

Parámetros de rendimiento y seguridad aplicados:

- Pool **HikariCP** acotado (`maximum-pool-size`, `minimum-idle`, `max-lifetime`) para no saturar
  PostgreSQL y detectar fugas de conexión.
- `spring.jpa.open-in-view=false` evita mantener sesiones abiertas durante la renderización.
- `batch_size`, `order_inserts` y `order_updates` reducen viajes a la base en cargas masivas.
- Credenciales fuera del código mediante `DB_USER`, `DB_PASSWORD` y `DB_URL`.
- En producción se recomienda añadir `?sslmode=require` a la URL, usar un gestor de secretos,
  limitar los privilegios del usuario y activar backups.

### MongoDB (no relacional)

```properties
spring.data.mongodb.uri=${MONGO_URI:mongodb://practicas:practicas@localhost:27017/practicas?authSource=admin&maxPoolSize=20&minPoolSize=2&serverSelectionTimeoutMS=3000&connectTimeoutMS=3000&socketTimeoutMS=5000}
spring.data.mongodb.auto-index-creation=false
app.auditoria.mongodb.habilitada=${AUDITORIA_MONGO:true}
```

Parámetros aplicados:

- Autenticación con usuario dedicado y `authSource=admin`.
- Pool acotado (`maxPoolSize`, `minPoolSize`) y tiempos de espera para no bloquear la aplicación si
  MongoDB no responde.
- Índice compuesto `entidad + entidadId + fecha` creado al iniciar si MongoDB está disponible; si no,
  la aplicación arranca igual y la bitácora queda vacía.
- La escritura de auditoría ocurre **después del commit** de la transacción relacional y captura
  fallos sin afectar la operación principal. Si `AUDITORIA_MONGO=false`, la app sigue funcionando sin
  bitácora.

---

## Modelo de datos

### Herencia JPA

`Persona` es una entidad abstracta con herencia **JOINED**:

```
persona
├── estudiante  (persona_id → persona.id)
└── profesor    (persona_id → persona.id)
```

Ventajas: los datos comunes (RUT, nombre, correo, teléfono, contraseña, rol) viven una sola vez; las
columnas propias de cada perfil quedan en su tabla y no hay columnas nulas; el repositorio
`PersonaRepository` puede consultar a ambos perfiles de forma polimórfica.

### Diagrama entidad-relación

```mermaid
erDiagram
    PERSONA ||--o| ESTUDIANTE : "hereda"
    PERSONA ||--o| PROFESOR : "hereda"
    ESTUDIANTE ||--o{ PRACTICA : "realiza"
    PROFESOR ||--o{ PRACTICA : "supervisa"
    EMPRESA ||--o{ PRACTICA : "acoge"

    PERSONA {
        bigint id PK
        varchar rut UK
        varchar nombre_completo
        varchar email UK
        varchar telefono
        varchar password_hash
        varchar rol
        boolean activo
        timestamp creado_en
        timestamp actualizado_en
        varchar creado_por
        varchar actualizado_por
    }
    ESTUDIANTE {
        bigint persona_id PK,FK
        varchar carrera
        int anio_egreso
        varchar jornada
    }
    PROFESOR {
        bigint persona_id PK,FK
        varchar departamento
        varchar especialidad
        varchar oficina
        varchar anexo
    }
    EMPRESA {
        bigint id PK
        varchar nombre UK
        varchar rut UK
        varchar direccion
        varchar telefono
        varchar email
        varchar rubro
        varchar ciudad
        boolean activa
    }
    PRACTICA {
        bigint id PK
        bigint estudiante_id FK
        bigint profesor_id FK
        bigint empresa_id FK
        varchar jefe_nombre
        varchar jefe_cargo
        varchar jefe_email
        varchar jefe_telefono
        date fecha_inicio
        date fecha_termino
        varchar descripcion_actividades
        int horas_totales
        varchar estado
        varchar observaciones
    }
```

`JefeDirecto` es un objeto **embebido** dentro de `Practica` (`@Embeddable`): no necesita identidad
propia y sus columnas se guardan en la misma tabla.

### Tablas de auditoría relacional (Envers)

| Tabla | Contenido |
| --- | --- |
| `revision_info` | `id`, `timestamp`, `usuario` de cada revisión |
| `practica_aud` | Snapshot de `Practica` por revisión, con `rev` y `revtype` |
| `empresa_aud` | Snapshot de `Empresa` por revisión |

### Colección no relacional

| Colección | Documento |
| --- | --- |
| `eventos_auditoria` | `fecha`, `usuario`, `rol`, `accion`, `entidad`, `entidadId`, `resumen`, `ip`, `cambios[]{campo, antes, despues}` |

Índices y restricciones principales:

- `persona.rut`, `persona.email`, `empresa.nombre`, `empresa.rut` únicos.
- Índices por `estudiante_id`, `profesor_id`, `empresa_id` y `estado` en `practica`.
- Índice compuesto en MongoDB por `entidad`, `entidadId` y `fecha` descendente.
- Relaciones `@ManyToOne` en modo `LAZY` con `@EntityGraph` en las consultas que alimentan vistas,
  para evitar el problema N+1 y mantener `open-in-view=false`.

---

## Seguridad y roles

- **Spring Security** con formulario de login propio (`/login`) y logout por POST.
- Contraseñas almacenadas con **BCrypt**.
- Roles `ROLE_ESTUDIANTE` y `ROLE_PROFESOR`.
- Protección **CSRF** activa en todos los formularios (Thymeleaf inserta el token en `th:action`).
- Sesiones con `HttpOnly`, `SameSite=Lax`, expiración de 30 minutos y rotación de ID al iniciar sesión.
- Las rutas `/empresas/**` y `/auditoria/**` están restringidas al rol profesor.
- Además de la seguridad de URL, el servicio verifica la **propiedad del registro**: un estudiante no
  puede leer, editar ni eliminar la práctica de otro, incluso si conoce el ID.
- Los errores de acceso se traducen a una página 403 sin exponer detalles internos.

### Usuarios de demostración

| Perfil | Correo | Contraseña |
| --- | --- | --- |
| Profesor | `profesor@colegio.cl` | `Profe1234` |
| Estudiante | `estudiante@colegio.cl` | `Estudiante1234` |

Los datos demo incluyen otros profesores y estudiantes con la misma contraseña de su perfil, además de
5 empresas y 8 prácticas en distintos estados.

---

## Validaciones y auditoría

### Validaciones

- **Jakarta Bean Validation** en DTO: campos obligatorios, correo válido, longitudes máximas, horas
  entre 1 y 2000.
- **Reglas de negocio** en `PracticaService`: fecha de término igual o posterior al inicio, empresa y
  supervisor activos, estudiante válido y descripción no vacía.
- **Restricciones de base de datos**: claves únicas, claves foráneas y columnas `NOT NULL`.
- Mensajes de error visibles junto a cada campo y en el resumen del formulario.
- Confirmación en el navegador antes de eliminar; el servidor vuelve a validar la operación.

### Auditoría en tres niveles

1. **JPA Auditing**: `creadoEn`, `actualizadoEn`, `creadoPor` y `actualizadoPor` en personas,
   empresas y prácticas.
2. **Hibernate Envers**: historial relacional de cada revisión de `Practica` y `Empresa`, con una
   entidad de revisión personalizada (`RevisionEntidad`) que guarda el usuario autenticado.
   Visible en el detalle de cada práctica para profesores.
3. **MongoDB**: bitácora detallada de eventos con acción, usuario, rol, IP, resumen y lista de
   cambios campo/antes/después. Incluye creaciones, actualizaciones y eliminaciones de prácticas y
   empresas. Se escribe después del commit mediante `TransactionSynchronization.afterCommit`, por lo
   que una transacción fallida no deja eventos falsos. Si MongoDB no está disponible, la operación
   principal continúa y el fallo se registra en el log.

Esto permite responder “quién cambió qué, cuándo y desde dónde” sin mezclar la bitácora operativa con
las tablas transaccionales.

---

## Componentes y controladores

| Componente | Responsabilidad |
| --- | --- |
| `SistemaPracticasApplication` | Punto de entrada y `@EnableJpaAuditing`. |
| `SecurityConfig` | Reglas de autorización, login, logout, BCrypt y CSRF. |
| `UsuarioService` | Carga la persona autenticada como `UserDetails`. |
| `InicioController` | Panel con métricas y actividad según el rol. |
| `PracticaController` | CRUD completo de prácticas y detalle con auditoría. |
| `EmpresaController` | CRUD de empresas (solo profesor). |
| `AuditoriaController` | Listado paginado de eventos de MongoDB. |
| `LoginController` | Login y página de acceso denegado. |
| `GlobalExceptionHandler` | Páginas 400/403/404 sin filtrar trazas. |
| `PracticaService` | Reglas, permisos, transacciones, resumen y comparación de cambios. |
| `EmpresaService` | CRUD de empresas, unicidad y protección de historial. |
| `AuditoriaService` | Construcción y escritura de eventos después del commit. |
| `HistorialService` | Lectura de revisiones Envers para la línea de tiempo. |
| `PracticaForm` / `EmpresaForm` | DTO con validación declarativa. |
| `Persona`, `Estudiante`, `Profesor` | Herencia JOINED de personas. |
| `Practica`, `Empresa`, `JefeDirecto` | Núcleo del dominio y objeto embebido. |
| `EventoAuditoria`, `CambioAuditoria` | Documentos de la bitácora Mongo. |
| `DataInitializer` | Carga idempotente de datos demo. |
| `Formato` | Formato de fechas, horas e iniciales para Thymeleaf. |

---

## Rutas de la aplicación

| Método | Ruta | Rol | Descripción |
| --- | --- | --- | --- |
| GET | `/login` | Público | Inicio de sesión |
| POST | `/login` | Público | Autenticación |
| POST | `/logout` | Autenticado | Cierre de sesión |
| GET | `/` | Autenticado | Panel principal según rol |
| GET | `/practicas` | Autenticado | Listado; el estudiante solo ve las propias |
| GET | `/practicas/nueva` | Autenticado | Formulario de creación |
| POST | `/practicas` | Autenticado | Crea la práctica |
| GET | `/practicas/{id}` | Autenticado / dueño | Detalle, avance y auditoría |
| GET | `/practicas/{id}/editar` | Autenticado / dueño | Formulario de edición |
| POST | `/practicas/{id}` | Autenticado / dueño | Actualiza la práctica |
| POST | `/practicas/{id}/eliminar` | Autenticado / dueño | Elimina la práctica |
| GET | `/empresas` | Profesor | Listado de empresas |
| GET | `/empresas/nueva` | Profesor | Formulario de empresa |
| POST | `/empresas` | Profesor | Crea empresa |
| GET | `/empresas/{id}/editar` | Profesor | Edita empresa |
| POST | `/empresas/{id}` | Profesor | Actualiza empresa |
| POST | `/empresas/{id}/eliminar` | Profesor | Elimina empresa sin prácticas |
| GET | `/auditoria` | Profesor | Bitácora paginada de MongoDB |
| GET | `/acceso-denegado` | Público | Página 403 |

---

## Requisitos

- **JDK 21**.
- **PostgreSQL 14 o superior** (probado con PostgreSQL 18).
- **MongoDB 6 o superior** (probado con MongoDB 8, con autenticación).
- No es necesario instalar Maven: el proyecto incluye **Maven Wrapper**.
- Puerto **8080** libre (configurable con `PORT`).

---

## Pasos de ejecución

### 1. Crear la base PostgreSQL

```bash
sudo -u postgres psql <<'SQL'
CREATE USER practicas WITH PASSWORD 'practicas';
CREATE DATABASE practicas OWNER practicas;
GRANT ALL PRIVILEGES ON DATABASE practicas TO practicas;
SQL
```

Si se usa otro puerto, host o credenciales, se sobreescriben con variables de entorno.

### 2. Crear el usuario de MongoDB

Con una instancia MongoDB sin autenticación todavía:

```bash
mongosh
```

```javascript
use admin
db.createUser({
  user: "practicas",
  pwd: "practicas",
  roles: [{ role: "readWrite", db: "practicas" }]
})
```

Luego iniciar MongoDB con autenticación:

```bash
mongod --auth --dbpath /ruta/a/tus/datos --bind_ip 127.0.0.1 --port 27017
```

Si se prefiere no usar MongoDB, definir `AUDITORIA_MONGO=false`; la app funciona y muestra la
bitácora vacía.

### 3. Configurar variables de entorno (opcional)

```bash
export DB_URL='jdbc:postgresql://localhost:5432/practicas'
export DB_USER='practicas'
export DB_PASSWORD='practicas'
export MONGO_URI='mongodb://practicas:practicas@localhost:27017/practicas?authSource=admin'
export AUDITORIA_MONGO='true'
```

En PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/practicas"
$env:DB_USER="practicas"
$env:DB_PASSWORD="practicas"
$env:MONGO_URI="mongodb://practicas:practicas@localhost:27017/practicas?authSource=admin"
```

### 4. Ejecutar la aplicación

**Linux / macOS**

```bash
git clone https://github.com/pablofsj/sistema_practicas_app.git
cd sistema_practicas_app
./mvnw spring-boot:run
```

**Windows**

```bat
git clone https://github.com/pablofsj/sistema_practicas_app.git
cd sistema_practicas_app
.\mvnw.cmd spring-boot:run
```

Abrir <http://localhost:8080> e ingresar con una de las cuentas de demostración.

Si el equipo no tiene `java` en el `PATH`, definir `JAVA_HOME` apuntando al JDK 21 antes de ejecutar:

```bash
export JAVA_HOME=/ruta/al/jdk-21
```

### 5. Empaquetar y ejecutar el JAR

```bash
./mvnw clean package
java -jar target/sistema_practicas_app-1.0.0.jar
```

### 6. Reiniciar los datos de demostración

La carga demo solo se ejecuta si `persona` está vacía. Para reiniciar:

```bash
# Detener la aplicación y luego, en PostgreSQL:
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;

# Opcional: limpiar la bitácora
mongosh "mongodb://practicas:practicas@localhost:27017/practicas?authSource=admin" \
  --eval 'db.eventos_auditoria.deleteMany({})'
```

Al volver a iniciar la aplicación se recrean las tablas y los datos de ejemplo.

---

## Pruebas automatizadas

```bash
./mvnw test
```

| Prueba | Qué verifica |
| --- | --- |
| `PracticaServiceTest` | Aislamiento por estudiante, CRUD del profesor, fechas inválidas, protección contra reasignación de dueño y resumen por rol. |
| `SeguridadWebTest` | Redirección al login sin sesión, login con credenciales demo, 403 de estudiante en `/empresas` y acceso 200 del profesor. |

Las pruebas usan H2 en memoria y deshabilitan la escritura en MongoDB, por lo que no necesitan
PostgreSQL ni MongoDB. Resultado esperado: **9 pruebas, 0 fallos**.

---

## Estructura de directorios

```
sistema_practicas_app/
├── pom.xml
├── mvnw / mvnw.cmd / .mvn/
├── README.md
├── AGENTS.md                      # contexto local, no versionado
├── docs/screenshots/              # capturas del README
└── src/
    ├── main/
    │   ├── java/com/colegio/practicas/
    │   │   ├── SistemaPracticasApplication.java
    │   │   ├── config/            # seguridad, auditoría JPA, Envers, datos demo
    │   │   ├── controller/        # panel, prácticas, empresas, auditoría, login
    │   │   ├── dto/               # formularios validados y proyecciones
    │   │   ├── model/             # entidades JPA, enums y documentos Mongo
    │   │   ├── repository/        # Spring Data JPA y Mongo
    │   │   ├── service/           # reglas de negocio, auditoría e historial
    │   │   └── util/              # formato para Thymeleaf
    │   └── resources/
    │       ├── application.properties
    │       ├── static/css/estilos.css
    │       ├── static/js/app.js
    │       ├── static/img/favicon.svg
    │       └── templates/         # login, panel, prácticas, empresas, auditoría, errores
    └── test/
        ├── java/.../service/PracticaServiceTest.java
        ├── java/.../web/SeguridadWebTest.java
        └── resources/application-test.properties
```

---

## Capturas de pantalla

### 1. Inicio de sesión

Acceso con correo institucional, credenciales de demostración y presentación del sistema.

![Pantalla de inicio de sesión](docs/screenshots/01-login.png)

### 2. Panel del profesor

Métricas globales, distribución por estado, actividad reciente, próximos términos, empresas aliadas
y últimos eventos de auditoría.

![Panel del profesor](docs/screenshots/02-panel-profesor.png)

### 3. Listado de prácticas (profesor)

Todos los registros con búsqueda por estudiante, empresa o supervisor, filtro por estado y acciones de
ver, editar y eliminar.

![Listado de prácticas del profesor](docs/screenshots/03-practicas-profesor.png)

### 4. Detalle de una práctica

Datos del estudiante, empresa, jefe directo y profesor supervisor; avance del período; bitácora
detallada en MongoDB e historial relacional de Envers.

![Detalle de práctica con auditoría](docs/screenshots/04-detalle-practica.png)

### 5. Formulario de práctica

Formulario en dos columnas con validación, selección de empresa, supervisor, jefe directo, fechas,
horas y estado.

![Formulario de práctica](docs/screenshots/05-formulario-practica.png)

### 6. Gestión de empresas

Empresas con sus datos de contacto, estado activo/inactivo, cantidad de prácticas asociadas y acciones
de edición o eliminación protegida.

![Gestión de empresas](docs/screenshots/06-empresas.png)

### 7. Auditoría general

Bitácora paginada de eventos con usuario, rol, acción, entidad, IP, resumen y cambios campo/antes/
después.

![Auditoría general](docs/screenshots/07-auditoria.png)

### 8. Panel del estudiante

Vista acotada a las prácticas del estudiante autenticado, con su avance, horas y datos personales.

![Panel del estudiante](docs/screenshots/08-panel-estudiante.png)

### 9. “Mis prácticas” (estudiante)

El estudiante solo ve sus propios registros y puede consultarlos, editarlos o eliminarlos.

![Mis prácticas](docs/screenshots/09-mis-practicas.png)

---

## Cumplimiento de la rúbrica

Nivel de desempeño buscado: **Sobresaliente** en todos los indicadores.

| Indicador | Puntaje | Cómo se cumple |
| --- | --- | --- |
| CRUD perfil estudiantes | 15 | El estudiante crea, lee, actualiza y elimina sus propias prácticas. El listado se filtra por `estudiante_id` y el servicio rechaza el acceso a registros ajenos. |
| CRUD perfil profesores | 15 | El profesor crea prácticas para cualquier estudiante y lee, actualiza y elimina todos los registros. Además administra empresas. |
| Estructura y organización del código + transacciones Spring | 15 | Arquitectura en capas, DTO, servicios con `@Transactional` y `readOnly`, repositorios, manejo global de errores, comentarios Javadoc y pruebas. |
| Análisis de SGBD | 12 | Comparativa de 8 sistemas con criterios de licencia, ACID, integración, JSON, fortalezas y limitaciones; elección justificada de PostgreSQL + MongoDB. |
| Conexión a bases relacionales y no relacionales con archivos de propiedades | 12 | PostgreSQL con HikariCP y MongoDB con autenticación, pool, timeouts e índices, configurables por `application.properties` y variables de entorno. |
| Modelo de datos eficiente con entidades, relaciones y herencia | 13 | Herencia JOINED `Persona → Estudiante/Profesor`, relaciones `@ManyToOne`, objeto embebido `JefeDirecto`, índices, `LAZY` + `@EntityGraph` y auditoría JPA. |
| Validaciones y auditoría | 12 | Bean Validation, reglas de negocio, restricciones de BD, JPA Auditing, Hibernate Envers y bitácora Mongo con cambios detallados y escritura después del commit. |
| Calidad del informe y documentación | 6 | README completo con stack, patrón, SGBD, modelo, configuración, rutas, ejecución, pruebas, estructura, capturas y este mapeo; código con Javadoc y comentarios de decisiones. |

---

## Notas para producción

- `spring.jpa.hibernate.ddl-auto=update` se usa para simplificar la entrega académica. En producción
  conviene migrar a **Flyway** o **Liquibase** y desactivar la actualización automática del esquema.
- Los datos demo se cargan solo si la tabla `persona` está vacía. En producción se debe desactivar
  `DataInitializer`.
- Cambiar las contraseñas de demostración, usar HTTPS, `sslmode=require` en PostgreSQL y TLS en
  MongoDB, y gestionar secretos con un vault o variables seguras.
- Añadir un `TTL index` en `eventos_auditoria` si se quiere retener la bitácora por un tiempo
  limitado, y backups programados para PostgreSQL y MongoDB.
- Para más detalles de mantenimiento, revisar `AGENTS.md` (contexto local para agentes).
