# UTPizza

Aplicación web para la gestión de una pizzería que vende pizzas artesanales, bebidas y complementos, con atención en
salón y servicio de delivery.

## Funcionalidades

- **Administrador:** gestión de productos, categorías, repartidores y zonas de delivery; consulta de indicadores y
  reportes.
- **Telefonista / cajero:** registro y cancelación de pedidos, búsqueda de clientes, despacho y seguimiento de entregas.
- **Cocina:** consulta de pedidos y actualización de su preparación.
- **Repartidor:** consulta de pedidos asignados, inicio del reparto y confirmación de entregas.

## Tecnologías

- Java 25 y Gradle Wrapper.
- Spring Boot 4.1.2, Spring MVC, Spring Data JPA.
- Thymeleaf, HTML, CSS y JavaScript.
- PostgreSQL alojado en Supabase, mediante el controlador JDBC de PostgreSQL.
- Lombok.

## Requisitos

- JDK 25.
- Un proyecto de Supabase con PostgreSQL accesible desde el entorno donde se ejecutará la aplicación.
- Una base de datos con el esquema compatible con las entidades de `src/main/java/pe/denisyeyson/utpizza/model`.

El proyecto utiliza `spring.jpa.hibernate.ddl-auto: validate`: Hibernate valida el esquema, pero no crea las tablas. El
repositorio no incluye scripts SQL ni migraciones, por lo que es necesario disponer del esquema correspondiente antes de
iniciar la aplicación.

## Configuración de Supabase

Obtén los datos de conexión PostgreSQL desde Supabase y configura estas variables de entorno:

| Variable      | Descripción                                                                   |
|---------------|-------------------------------------------------------------------------------|
| `DB_URL`      | URL JDBC de PostgreSQL, por ejemplo `jdbc:postgresql://HOST:PUERTO/postgres`. |
| `DB_USER`     | Usuario de la conexión PostgreSQL.                                            |
| `DB_PASSWORD` | Contraseña de la base de datos.                                               |

Usa el host, puerto y usuario correspondientes al método de conexión elegido en Supabase (directo o pooler), y configura
SSL según sus requisitos. La aplicación establece `prepareThreshold: 0` para compatibilidad con el pool de
transacciones. No publiques credenciales ni las guardes en el repositorio.

Ejemplo en PowerShell para la sesión actual:

```powershell
$env:DB_URL = 'jdbc:postgresql://HOST:PUERTO/postgres'
$env:DB_USER = 'USUARIO'
$env:DB_PASSWORD = 'CONTRASEÑA'
```

## Ejecución

Desde la raíz del proyecto, después de configurar las variables y la base de datos:

```powershell
.\gradlew.bat bootRun
```

En Linux o macOS:

```bash
./gradlew bootRun
```

Abre [http://localhost:8090](http://localhost:8090). En la pantalla inicial selecciona un rol; para repartidor también
debes seleccionar un repartidor registrado.

> **Seguridad:** el acceso actual se basa en la selección de un rol guardado en la sesión, sin autenticación mediante
> usuario y contraseña. No debe considerarse un mecanismo seguro de autenticación para producción.

## Pruebas

Para ejecutar las pruebas con Gradle Wrapper:

```powershell
.\gradlew.bat test
```

En Linux o macOS usa `./gradlew test`. Las pruebas que cargan el contexto completo de la aplicación pueden requerir las
variables de conexión y una base de datos con el esquema válido.

## Estructura

- `src/main/java/pe/denisyeyson/utpizza/controller`: controladores web por rol.
- `src/main/java/pe/denisyeyson/utpizza/model`: entidades, enumeraciones y DTO.
- `src/main/java/pe/denisyeyson/utpizza/repository`: acceso a datos con Spring Data JPA.
- `src/main/java/pe/denisyeyson/utpizza/service`: lógica de negocio.
- `src/main/resources/templates`: vistas Thymeleaf.
- `src/main/resources/static`: recursos CSS y JavaScript.
- `src/main/resources/application.yaml`: configuración de la aplicación y la conexión a la base de datos.
