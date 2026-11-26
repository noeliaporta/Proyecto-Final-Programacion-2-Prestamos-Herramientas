# Sistema de Préstamo de Herramientas

Trabajo Práctico Integrador Final — Programación 2

- **Alumna:** Noelia Porta
- **Docente:** Matías Garcia
- **Institución:** UTN INSPT — Universidad Tecnológica Nacional, Instituto Nacional Superior del Profesorado Técnico
- **Año:** 2026

## 1. Descripción del proyecto

El proyecto consiste en una aplicación web para una empresa dedicada al alquiler y préstamo de herramientas.

El objetivo es administrar clientes y herramientas, consultar el stock, registrar préstamos con una o varias herramientas y calcular su importe. También permitirá registrar las devoluciones y actualizar la disponibilidad.

El sistema contempla dos actores: empleado y administrador. El empleado realiza las operaciones habituales, mientras que el administrador también gestiona empleados y roles, y consulta estadísticas e históricos.

### Estado actual

El proyecto está en desarrollo. Actualmente funcionan el arranque de la aplicación, la conexión con la base de datos, las entidades JPA y los repositorios. También se verificó la lectura de los datos de prueba.

Todavía falta implementar los servicios, los controladores, las pantallas web y las operaciones de clientes, herramientas, préstamos y devoluciones.

## 2. Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje de programación |
| Spring Boot | Configuración y ejecución de la aplicación |
| Spring MVC | Desarrollo de los controladores web |
| Thymeleaf | Desarrollo de las vistas HTML |
| Spring Data JPA | Acceso a la base mediante repositorios |
| Hibernate / JPA | Mapeo de las entidades y sus relaciones |
| MySQL / MariaDB | Almacenamiento de la información |
| Maven | Gestión de dependencias y compilación |
| Git y GitHub | Control de versiones |

Las pantallas y los controladores todavía están pendientes de implementación.

## 3. Requisitos para ejecutar el sistema

- JDK 21.
- Servidor MySQL o MariaDB.
- Base de datos `prestamos_herramientas`.
- Conexión a Internet para descargar las dependencias en la primera ejecución.
- Git, si se desea clonar el repositorio.

El proyecto incluye Maven Wrapper, por lo que no es necesario instalar Maven por separado.

Para las pruebas locales se utiliza XAMPP. También se puede trabajar con un servidor MySQL o MariaDB instalado de otra manera.

## 4. Configuración de MySQL / MariaDB

El archivo `database.sql` contiene la estructura de la base, sus relaciones y los datos de prueba.

> **Importante:** el script actual elimina y recrea las tablas. No debe ejecutarse sobre una base con datos que se quieran conservar. Está pendiente modificarlo para separar la instalación inicial del reinicio de pruebas.

### Importación con phpMyAdmin

1. Iniciar MySQL y Apache desde XAMPP.
2. Abrir phpMyAdmin.
3. Seleccionar la opción **Importar**.
4. Elegir `database.sql`.
5. Ejecutar la importación, teniendo en cuenta la advertencia anterior.

Apache se utiliza para acceder a phpMyAdmin. Para ejecutar la aplicación Spring Boot solo se necesita que el servidor de base de datos esté iniciado.

Si la base ya está preparada, no es necesario importar nuevamente el script.

### Base de datos en otro equipo

Para la defensa, la consigna exige ejecutar la base de datos en un equipo y la aplicación en otro.

Será necesario configurar el servidor para aceptar la conexión desde el equipo de la aplicación, otorgar los permisos correspondientes y permitir esa conexión en el firewall.

En ese caso, la dirección de conexión debe utilizar la IP del servidor de base de datos en lugar de `localhost`.

La configuración y la prueba de este entorno están pendientes.

## 5. Configuración de la aplicación

La configuración se encuentra en:

```text
src/main/resources/application.properties
```

La conexión se puede personalizar mediante las siguientes variables de entorno:

| Variable | Contenido |
|---|---|
| `DB_URL` | Dirección JDBC de la base de datos |
| `DB_USER` | Usuario de la base de datos |
| `DB_PASSWORD` | Contraseña del usuario |

Para el entorno local de desarrollo se utiliza la base `prestamos_herramientas`, en `localhost:3306`, con el usuario `root` y contraseña vacía.

### Ejemplo en PowerShell

Para utilizar otro usuario, debe crearse previamente en la base y contar con los permisos necesarios.

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/prestamos_herramientas?useSSL=false&serverTimezone=America/Argentina/Buenos_Aires&allowPublicKeyRetrieval=true"
$env:DB_USER="USUARIO_DE_LA_BASE"
$env:DB_PASSWORD="CONTRASEÑA_DE_LA_BASE"
```

Luego, ejecutar la aplicación desde esa misma terminal.

Si la base está en otro equipo, reemplazar `localhost` por la IP del servidor.

### Configuración en IntelliJ IDEA

Si se ejecuta desde IntelliJ, cargar las variables en:

```text
Run → Edit Configurations → Environment variables
```

Las contraseñas reales no deben guardarse en el código ni subirse al repositorio.

## 6. Cómo ejecutar el proyecto

### Clonar el repositorio

```bash
git clone https://github.com/noeliaporta/Proyecto-Final-Programacion-2-Prestamos-Herramientas.git
cd Proyecto-Final-Programacion-2-Prestamos-Herramientas
```

### Antes de ejecutar

1. Iniciar MySQL o MariaDB.
2. Comprobar que la base esté preparada.
3. Configurar los datos de conexión si son distintos de los valores locales.

### Windows — PowerShell

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
./mvnw spring-boot:run
```

También puede ejecutarse desde IntelliJ IDEA, abriendo el proyecto Maven y ejecutando la clase principal anotada con `@SpringBootApplication`.

El servidor web utiliza por defecto:

```text
http://localhost:8080
```

Por ahora no hay una pantalla de inicio implementada. Por ese motivo, el navegador puede mostrar un error 404 aunque la aplicación haya arrancado correctamente.

Si aparece un error `Connection refused`, comprobar que el servidor de base de datos esté iniciado y que la dirección y el puerto sean correctos.

## 7. Usuario de prueba

Todavía no está implementado el inicio de sesión, por lo que actualmente no hay un usuario habilitado para ingresar desde la interfaz web.

Los registros de empleados incluidos en la base son datos de prueba. Esta sección se actualizará si se incorpora autenticación.

Según el punto 14 de la consigna, el login y la diferenciación de permisos son funcionalidades opcionales.

## 8. Principales funcionalidades

Las siguientes funcionalidades forman parte del alcance del proyecto y todavía están pendientes de implementación:

- **Clientes:** alta, consulta, modificación, eliminación o baja lógica, listado y búsqueda.
- **Herramientas:** alta, consulta, modificación y baja, con categoría, marca, modelo, precio por día, stock y estado.
- **Stock:** consulta de unidades totales, prestadas y disponibles, y control de disponibilidad antes de registrar un préstamo.
- **Préstamos:** registro de un cliente y una o varias herramientas, con cantidades, fechas, días, precios y estado.
- **Cálculo del importe:** cálculo automático de cada detalle y del total del préstamo.
- **Devoluciones:** registro de la fecha real, cambio de estado y restitución de la disponibilidad.
- **Administración:** gestión de empleados y roles, y consulta de estadísticas e históricos.
- **Validaciones:** control de datos obligatorios, importes, cantidades, días y stock suficiente.
- **Manejo de errores:** mensajes claros ante datos inválidos u operaciones no permitidas.

El importe se calculará en la capa de servicios:

```text
Importe de cada detalle = cantidad × precio por día × cantidad de días

Importe total = suma de los importes de los detalles
```

La aplicación se organizará en capas: controladores, servicios, repositorios y entidades. Las reglas de negocio se implementarán en los servicios, no directamente en los controladores.

## 9. Integrantes del grupo

- **Noelia Porta** — trabajo individual.
