# 🍕 UTPizza

![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Supabase-4169E1?logo=postgresql&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-Wrapper-02303A?logo=gradle&logoColor=white)

Aplicación web para la gestión de una pizzería que vende pizzas artesanales, bebidas y complementos, con atención en
salón y servicio de delivery.

## 📑 Contenido

- [Funcionalidades](#-funcionalidades)
- [Tecnologías](#️-tecnologías)
- [Requisitos](#-requisitos)
- [Instalación y configuración](#-instalación-y-configuración)
- [Ejecución](#️-ejecución)
- [Pruebas](#-pruebas)
- [Estructura del proyecto](#-estructura-del-proyecto)
- [Solución de problemas](#-solución-de-problemas)
- [Seguridad](#-seguridad)

## ✨ Funcionalidades

| Rol                      | Qué puede hacer                                                                                      |
|--------------------------|------------------------------------------------------------------------------------------------------|
| **Administrador**        | Gestionar productos, categorías, repartidores y zonas de delivery; consultar indicadores y reportes. |
| **Telefonista / cajero** | Registrar y cancelar pedidos, buscar clientes, despachar y hacer seguimiento de entregas.            |
| **Cocina**               | Consultar pedidos y actualizar su preparación.                                                       |
| **Repartidor**           | Consultar pedidos asignados, iniciar el reparto y confirmar entregas.                                |

## 🛠️ Tecnologías

| Capa          | Tecnología                                     |
|---------------|------------------------------------------------|
| Lenguaje      | Java 25                                        |
| Backend       | Spring Boot 4.1.2, Spring MVC, Spring Data JPA |
| Frontend      | Thymeleaf, HTML, CSS y JavaScript              |
| Base de datos | PostgreSQL en Supabase (controlador JDBC)      |
| Herramientas  | Gradle Wrapper, Lombok                         |

## 📋 Requisitos

- **JDK 25**.
- Un **proyecto de Supabase** con PostgreSQL accesible desde el entorno donde se ejecutará la aplicación.
- Una base de datos con el **esquema compatible** con las entidades de `src/main/java/pe/denisyeyson/utpizza/model`.

> [!IMPORTANT]
> El proyecto usa `spring.jpa.hibernate.ddl-auto: validate`: Hibernate valida el esquema, pero **no crea las tablas**.
El repositorio no incluye scripts SQL ni migraciones, así que el esquema debe existir antes de iniciar la aplicación.

## 🚀 Instalación y configuración

### 1. Obtener el proyecto

Clona o descarga el repositorio y abre una terminal en su carpeta raíz.

### 2. Preparar la base de datos

Crea o usa un proyecto de Supabase que ya tenga el esquema requerido y obtén sus datos de conexión PostgreSQL.

### 3. Configurar las variables de entorno

| Variable      | Descripción                    | Ejemplo                                  |
|---------------|--------------------------------|------------------------------------------|
| `DB_URL`      | URL JDBC de PostgreSQL         | `jdbc:postgresql://HOST:PUERTO/postgres` |
| `DB_USER`     | Usuario de la conexión         | `USUARIO`                                |
| `DB_PASSWORD` | Contraseña de la base de datos | `CONTRASEÑA`                             |

**Windows (PowerShell)**, para la sesión actual:

```powershell
$env:DB_URL = 'jdbc:postgresql://HOST:PUERTO/postgres'
$env:DB_USER = 'USUARIO'
$env:DB_PASSWORD = 'CONTRASEÑA'
```

**Linux / macOS**, para la sesión actual:

```bash
export DB_URL='jdbc:postgresql://HOST:PUERTO/postgres'
export DB_USER='USUARIO'
export DB_PASSWORD='CONTRASEÑA'
```

> [!NOTE]
> Usa el host, puerto y usuario del método de conexión elegido en Supabase (directo o *pooler*) y configura SSL según
sus requisitos. La aplicación establece `prepareThreshold: 0` para ser compatible con el *pool* de transacciones.

> [!CAUTION]
> No publiques tus credenciales ni las guardes en el repositorio.

## ▶️ Ejecución

Desde la raíz del proyecto, con las variables y la base de datos configuradas:

**Windows**

```powershell
.\gradlew.bat bootRun
```

**Linux / macOS**

```bash
./gradlew bootRun
```

Luego abre [http://localhost:8090](http://localhost:8090) y selecciona un rol en la pantalla inicial. Para el rol de
repartidor, también debes elegir un repartidor registrado.

## 🧪 Pruebas

**Windows**

```powershell
.\gradlew.bat test
```

**Linux / macOS**

```bash
./gradlew test
```

Las pruebas que cargan el contexto completo de la aplicación pueden requerir las variables de conexión y una base de
datos con un esquema válido.

## 📂 Estructura del proyecto

```text
src/main/
├── java/pe/denisyeyson/utpizza/
│   ├── controller/       # Controladores web por rol
│   ├── model/            # Entidades, enumeraciones y DTO
│   ├── repository/       # Acceso a datos con Spring Data JPA
│   └── service/          # Lógica de negocio
└── resources/
    ├── templates/        # Vistas Thymeleaf
    ├── static/           # Recursos CSS y JavaScript
    └── application.yaml  # Configuración de la aplicación y la base de datos
```

## 🔧 Solución de problemas

| Problema                                | Qué revisar                                                                        |
|-----------------------------------------|------------------------------------------------------------------------------------|
| Error de validación del esquema         | Que las tablas y columnas coincidan con las entidades de `model`.                  |
| No se puede conectar a la base de datos | Las variables `DB_URL`, `DB_USER` y `DB_PASSWORD`, el método de conexión y el SSL. |
| Las variables no se reconocen           | Que ejecutes la aplicación en la misma terminal donde las definiste.               |
| No aparece ningún repartidor            | Que exista al menos un repartidor registrado.                                      |

## 🔒 Seguridad

> [!WARNING]
> El acceso actual se basa en seleccionar un rol que se guarda en la sesión, **sin usuario ni contraseña**. No es un
mecanismo de autenticación seguro para producción.
 