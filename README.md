# Sistema de Préstamo de Herramientas

> TP Integrador Final — Programación 2
> Aplicación web para la gestión de clientes, catálogo de herramientas, stock y préstamos de una empresa de alquiler de herramientas.

**Alumno:** Apellido, Nombre · **Docente:** … · **Institución:** … · **Año:** 2026

---

## 1. Descripción del proyecto

Una empresa dedicada al alquiler de herramientas (taladros, amoladoras, rotomartillos, escaleras, etc.) administraba sus clientes, su stock y sus préstamos de forma manual. Esta aplicación centraliza esa operación: permite mantener el catálogo de herramientas, registrar clientes, controlar el stock disponible en todo momento y registrar préstamos con una o varias herramientas, calculando el importe automáticamente y restituyendo el stock al registrar la devolución.

El sistema contempla dos roles:

- **Empleado**: opera clientes, herramientas, préstamos y devoluciones.
- **Administrador**: además administra empleados y roles, y consulta estadísticas e históricos.

---

## 2. Tecnologías utilizadas

| Tecnología | Uso en el proyecto |
|---|---|
| Java 21 | Lenguaje base |
| Spring Boot 3.x | Configuración y arranque de la aplicación |
| Spring MVC | Capa web (controladores y resolución de vistas) |
| Thymeleaf | Motor de plantillas del lado del servidor |
| Spring Data JPA + Hibernate | Persistencia y mapeo objeto-relacional |
| Bean Validation | Validación de formularios y entidades |
| MySQL 8 / MariaDB | Base de datos relacional |
| Maven | Gestión de dependencias y build |
| Bootstrap 5 | Estilos y diseño responsive |
| Git + GitHub | Control de versiones |

---

## 3. Requisitos para ejecutar el sistema

- JDK 21 (o 17)
- MySQL 8.x o MariaDB 10.6+
- Maven 3.9+ (o usar el wrapper `./mvnw` incluido)
- Git (opcional, para clonar el repositorio)

---

## 4. Configuración de MySQL / MariaDB

1. Crear la base y cargar los datos de prueba:

```bash
mysql -u root -p < database.sql
```

El script crea la base `prestamos_herramientas`, todas las tablas con sus claves y restricciones, la vista `v_stock` y datos de ejemplo.

2. Crear un usuario para la aplicación (recomendado, no usar `root`):

```sql
CREATE USER 'prestamos_app'@'localhost' IDENTIFIED BY 'TU_CLAVE';
GRANT ALL PRIVILEGES ON prestamos_herramientas.* TO 'prestamos_app'@'localhost';
FLUSH PRIVILEGES;
```

---

## 5. Configuración de la aplicación

Copiar el archivo de ejemplo y completar los datos de conexión:

```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

Las credenciales se leen de variables de entorno (no se versionan):

| Variable | Ejemplo |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/prestamos_herramientas?useSSL=false&serverTimezone=America/Argentina/Buenos_Aires&allowPublicKeyRetrieval=true` |
| `DB_USER` | `prestamos_app` |
| `DB_PASSWORD` | `tu_clave` |

En Linux/macOS:

```bash
export DB_URL="jdbc:mysql://localhost:3306/prestamos_herramientas?useSSL=false&serverTimezone=America/Argentina/Buenos_Aires&allowPublicKeyRetrieval=true"
export DB_USER=prestamos_app
export DB_PASSWORD=tu_clave
```

En Windows (PowerShell):

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/prestamos_herramientas?useSSL=false&serverTimezone=America/Argentina/Buenos_Aires&allowPublicKeyRetrieval=true"
$env:DB_USER="prestamos_app"
$env:DB_PASSWORD="tu_clave"
```

En IntelliJ IDEA: *Run → Edit Configurations → Environment variables*.

---

## 6. Cómo ejecutar el proyecto

```bash
# 1. clonar
git clone https://github.com/TU-USUARIO/tp-final-prestamo-herramientas.git
cd tp-final-prestamo-herramientas

# 2. cargar la base (ver seccion 4)

# 3. configurar variables de entorno (ver seccion 5)

# 4. ejecutar
./mvnw spring-boot:run
```

La aplicación queda disponible en <http://localhost:8080>.

Para generar el ejecutable:

```bash
./mvnw clean package
java -jar target/prestamos-0.0.1-SNAPSHOT.jar
```

---

## 7. Usuario de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | Administrador |
| `empleado` | `empleado123` | Empleado |

> Los usuarios de ejemplo del `database.sql` usan `{noop}` para facilitar la puesta en marcha en desarrollo. En un entorno real las contraseñas deben almacenarse con BCrypt.

---

## 8. Principales funcionalidades

- **Clientes**: alta, baja lógica, modificación, consulta, listado y búsqueda por nombre, CUIT o email.
- **Herramientas**: CRUD completo, categorías, marca, modelo, precio por día y estado.
- **Stock**: total, prestado y disponible por herramienta, con alertas de stock mínimo.
- **Préstamos**: alta con una o varias herramientas, cálculo automático del importe, control de stock, fecha prevista de devolución y estados.
- **Devoluciones**: registro de fecha real, restitución de stock y cierre del préstamo.
- **Dashboard**: contadores de clientes, herramientas, préstamos activos y vencidos.

---

## 9. Estructura del proyecto

```
src/main/java/com/empresa/prestamos/
├── config/       Configuración (seguridad, inicialización de datos)
├── controller/   Controladores MVC
├── dto/          Objetos de formulario y de vista
├── exception/    Excepciones de negocio y manejador global
├── model/        Entidades JPA y enums
├── repository/   Interfaces Spring Data JPA
└── service/      Interfaces e implementaciones con las reglas de negocio
```

---

## 10. Modelo de datos

Principales relaciones:

- `Categoria 1 — N Herramienta`
- `Cliente 1 — N Prestamo`
- `Empleado 1 — N Prestamo`
- `Prestamo 1 — N DetallePrestamo` (composición)
- `Herramienta 1 — N DetallePrestamo`

El stock disponible se calcula como `cantidadTotal − unidades en préstamos activos`, evitando almacenar un valor que pueda desincronizarse.

---

## 11. Documentación

El análisis, los diagramas UML y DER, la arquitectura, las decisiones de diseño y los fragmentos de código se encuentran en el documento PDF entregado junto con este repositorio.

---

## 12. Integrantes

- Apellido, Nombre — legajo — GitHub: [@usuario](https://github.com/usuario)
