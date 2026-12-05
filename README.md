# Sistema Punto de Venta (POS) — Tienda de Videojuegos

Aplicación de escritorio desarrollada en **Java 17** con interfaz gráfica **Java Swing**, arquitectura **Modelo-Vista-Controlador (MVC)** y persistencia relacional en **MySQL 8.0** contenedorizado con **Docker**. Proyecto final de la asignatura *Construcción de Software* (FMAT - UADY).

---

## Arquitectura y Estructura del Proyecto

```text
tiendavideojuegos/
├── docker-compose.yml       # Orquestación del contenedor MySQL 8.0 (puerto 13306)
├── init.sql                 # Script de creación de BD, tablas, trigger y datos semilla
├── pom.xml                  # Gestión de dependencias Maven (mysql-connector-j, JUnit 5)
└── src/
    ├── main/java/
    │   ├── Main.java        # Punto de entrada de la interfaz gráfica Swing
    │   ├── Model/           # Entidades POJO (Usuario, Producto, Factura, DetallesFactura)
    │   ├── Database/        # Patrón Singleton (Connection) y capa CRUD (Actions)
    │   ├── Controller/      # Lógica de negocio (Autentificacion, Inventario, Venta)
    │   └── View/            # Vistas Swing (LoginView, POSView, AdminView)
    └── test/java/
        └── Controller/      # Pruebas unitarias automatizadas (VentaControllerTest)
```

- `docker-compose.yml`: Orquestación del contenedor MySQL 8.0 en el puerto `13306`.
- `init.sql`: Script de creación de la base de datos `tienda_videojuegos`, tablas, trigger `descontar_stock_venta` y datos iniciales.
- `pom.xml`: Gestión de dependencias Maven (`mysql-connector-j` y `junit-jupiter`).
- `src/main/java/Main.java`: Punto de entrada de la interfaz gráfica Swing.
- `src/main/java/Model/`: Entidades POJO (`Usuario`, `Producto`, `Factura`, `DetallesFactura`).
- `src/main/java/Database/`: Patrón Singleton (`Connection`) y capa de persistencia CRUD (`Actions`).
- `src/main/java/Controller/`: Lógica de negocio y validaciones (`AutentificacionController`, `InventarioController`, `VentaController`).
- `src/main/java/View/`: Interfaces gráficas Swing (`LoginView`, `POSView`, `AdminView`).
- `src/test/java/Controller/`: Suite de pruebas unitarias automatizadas con JUnit 5 (`VentaControllerTest`).

---

## Requisitos Previos

* **Java Development Kit (JDK) 17** o superior.
* **Apache Maven 3.8+** (o el Maven integrado de IntelliJ IDEA / VS Code).
* **Docker Desktop** (o Docker Engine + Docker Compose) activo.

---

## Configuración e Instrucciones de Ejecución

### 1. Levantar la Base de Datos con Docker
En la raíz del repositorio, ejecuta en terminal:

    docker compose up -d

El archivo `init.sql` se ejecuta automáticamente al iniciar el contenedor por primera vez, creando las 4 tablas (`usuario`, `producto`, `factura`, `detalles_factura`), el disparador de inventario y los registros semilla.

### 2. Compilar y Ejecutar Pruebas Unitarias (JUnit 5)
Para verificar las pruebas automatizadas del módulo de ventas:

    mvn test

### 3. Ejecutar la Aplicación
Inicia la aplicación desde tu IDE ejecutando `src/main/java/Main.java`, o desde terminal con Maven:

    mvn compile exec:java -Dexec.mainClass="Main"

---

## Credenciales de Prueba

| Rol | Usuario | Contraseña | Permisos |
| :--- | :--- | :--- | :--- |
| **Administrador** | `admin` | `admin123` | CRUD completo de inventario, consulta de reportes y acceso a Caja POS. |
| **Cajero** | `cajero` | `cajero123` | Consulta de catálogo, carrito de ventas, cobro y emisión de ticket. |

---

## Variables de Entorno de Conexión (Opcional)

Por defecto, `Database/Connection.java` se conecta a `localhost:13306` con usuario `root` y contraseña `root123`. Si deseas apuntar a otro servidor MySQL, define estas variables antes de ejecutar:

* `DB_HOST` (por defecto: `localhost`)
* `DB_PORT` (por defecto: `13306`)
* `DB_NAME` (por defecto: `tienda_videojuegos`)
* `DB_USER` (por defecto: `root`)
* `DB_PASS` (por defecto: `root123`)