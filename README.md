# MotoFix LM

MotoFix LM es una aplicación web para la administración de un taller de motocicletas. El sistema permite llevar un control ordenado de clientes, motocicletas, servicios, repuestos, órdenes de trabajo, pagos, ventas rápidas y comprobantes.

El proyecto fue desarrollado para el curso **Desarrollo de Software III** de la Universidad de Costa Rica.

## Funciones principales

- Inicio y cierre de sesión.
- Manejo de usuarios y roles.
- Registro y administración de clientes.
- Registro de motocicletas.
- Administración de servicios del taller.
- Control de repuestos e inventario.
- Creación y seguimiento de órdenes de trabajo.
- Actualización del estado de las órdenes.
- Pago de órdenes finalizadas.
- Ventas rápidas de repuestos sin registrar un cliente.
- Generación de comprobantes.
- Reportes y filtros de órdenes.

## Roles del sistema

### Administrador

Puede administrar usuarios, clientes, motocicletas, servicios, repuestos, órdenes de trabajo, ventas, pagos y reportes.

### Mecánico

Puede consultar las órdenes de trabajo y actualizar su estado.

### Vendedor

Puede realizar las funciones del mecánico y además registrar ventas rápidas y pagos de órdenes.

## Tecnologías utilizadas

- Java 17
- Spring Boot 2.7.18
- Spring MVC
- JSP y JSTL
- JDBC con `JdbcTemplate`
- MySQL
- Maven
- HTML5
- CSS3
- JavaScript

## Requisitos

Antes de ejecutar el proyecto se debe tener instalado:

- JDK 17
- MySQL 8 o una versión compatible
- Visual Studio Code u otro IDE para Java
- Navegador web

No es obligatorio tener Maven instalado globalmente, porque el proyecto incluye Maven Wrapper.

## Estructura principal

```text
MotoFixSpringBoot/
├── database/
│   ├── schema.sql
│   └── data.sql
├── src/
│   ├── main/
│   │   ├── java/
│   │   ├── resources/
│   │   └── webapp/
│   └── test/
├── .mvn/
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Configuración de la base de datos

El proyecto utiliza una base de datos llamada:

```text
motofix_db
```

La configuración se encuentra en:

```text
src/main/resources/application.properties
```

Por defecto, la aplicación intenta conectarse con:

```properties
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:}
```

Si el usuario `root` de MySQL tiene contraseña, se puede indicar desde PowerShell antes de ejecutar el proyecto:

```powershell
$env:DB_USER="root"
$env:DB_PASSWORD="SU_CONTRASEÑA_DE_MYSQL"
```

Los archivos utilizados para crear y llenar la base de datos son:

```text
src/main/resources/database/schema.sql
src/main/resources/database/data.sql
```

También se incluyen copias para entrega manual en:

```text
database/schema.sql
database/data.sql
```

## Ejecución en Windows

1. Abrir la carpeta completa del proyecto en Visual Studio Code.
2. Verificar que MySQL esté iniciado.
3. Abrir una terminal dentro del proyecto.
4. Configurar las credenciales de MySQL cuando sea necesario.
5. Ejecutar:

```powershell
.\mvnw.cmd spring-boot:run
```

6. Abrir en el navegador:

```text
http://localhost:8080/login
```

Cuando la aplicación inicia correctamente, la terminal muestra un mensaje similar a:

```text
Started MotoFixApplication
```

## Credenciales de prueba

### Administrador

```text
Correo: admin@motofix.com
Contraseña: Admin123!
```

### Mecánico

```text
Correo: mecanico@motofix.com
Contraseña: Moto123!
```

### Vendedor

```text
Correo: vendedor@motofix.com
Contraseña: Vendor123!
```

Estas credenciales corresponden a usuarios de la aplicación y se cargan desde `data.sql`. No son usuarios de MySQL.

## Uso básico

1. Iniciar sesión con una cuenta de prueba.
2. Registrar clientes y motocicletas.
3. Crear servicios y repuestos.
4. Crear una orden de trabajo.
5. Agregar servicios y repuestos a la orden.
6. Cambiar el estado de la orden según el avance.
7. Finalizar y pagar la orden.
8. Utilizar la opción de venta rápida para vender repuestos sin crear una orden.
9. Consultar los reportes disponibles.

## Base de datos manual

Cuando se prefiera crear la base manualmente desde MySQL Workbench:

1. Ejecutar `database/schema.sql`.
2. Ejecutar `database/data.sql`.
3. Verificar que se haya creado la base `motofix_db` y sus tablas.
4. Ejecutar la aplicación.

## Problemas comunes

### Error de acceso a MySQL

```text
Access denied for user
```

Significa que el usuario o la contraseña de MySQL no coinciden. Se deben configurar correctamente `DB_USER` y `DB_PASSWORD`.

### Puerto 8080 ocupado

```text
Port 8080 is already in use
```

Significa que otra aplicación está usando el puerto. Se debe cerrar el proceso anterior o cambiar el puerto en `application.properties`.

### Maven no se reconoce

Se debe ejecutar el proyecto con el wrapper incluido:

```powershell
.\mvnw.cmd spring-boot:run
```

## Autor

**Leandro Marín**  
Curso: Desarrollo de Software III  
Universidad de Costa Rica, Sede del Sur
