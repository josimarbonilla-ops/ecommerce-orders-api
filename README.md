# 🚀 E-Commerce Orders Management API

Este proyecto es una **API REST robusta** desarrollada con **Spring Boot 3** para la gestión de pedidos en un entorno de comercio electrónico. Permite la administración integral de clientes, productos y el flujo de estados de órdenes de compra, persistiendo los datos en una base de datos **PostgreSQL (Supabase)**.



---

## 🛠️ Tecnologías Utilizadas

* **Backend:** Java 17, Spring Boot 3.2.x
* **Persistencia:** Spring Data JPA, Hibernate
* **Base de Datos:** PostgreSQL (Alojada en **Supabase**)
* **Documentación:** Swagger UI (OpenAPI 3.0)
* **Herramientas:** Maven, Lombok, MapStruct
* **Frontend:** React (Vite), Axios, Tailwind CSS (opcional)

---

## 🌟 Características Principales

### 1. Gestión de Pedidos (Orders)
* **Creación Dinámica:** Permite crear pedidos con múltiples líneas de productos, calculando automáticamente subtotales y totales generales.
* **Filtrado Avanzado:** Endpoint con soporte para filtrado por **Estado** (`PENDIENTE`, `ENVIADO`, etc.) y **Fecha** específica.
* **Paginación y Ordenamiento:** Implementación de `Pageable` para manejar grandes volúmenes de datos de forma eficiente.

### 2. Reglas de Negocio (Business Logic)
* **Inmutabilidad de Cancelados:** Un pedido marcado como `CANCELADO` no puede cambiar de estado ni editarse (Protección de integridad).
* **Validación de Existencia:** Verificación estricta de clientes antes de procesar cualquier transacción.

### 3. Manejo de Errores Global
* Sistema de excepciones personalizado que retorna respuestas claras (JSON) en lugar de trazas de error de Java.

---

## 📋 Requisitos Previos

* **Java JDK 17** o superior.
* **Maven** 3.8+.
* Una instancia de **PostgreSQL** (o credenciales de Supabase).

---

## ⚙️ Configuración e Instalación

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/tu-usuario/ecommerce-orders-api.git
   cd ecommerce-orders-api
   ```

2. **Configurar variables de entorno:**
   Edita el archivo `src/main/resources/application.yml` o `application.properties` con tus credenciales de base de datos:
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://your-supabase-url.com:5432/postgres
       username: your_username
       password: your_password
   ```

3. **Ejecutar la aplicación:**
   ```bash
   mvn spring-boot:run
   ```

---

## 📖 Documentación de la API (Swagger)

Una vez iniciada la aplicación, puedes interactuar con todos los endpoints y ver la documentación técnica en:
👉 `http://localhost:8080/swagger-ui.html`



---

## 🚦 Endpoints Principales

| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| **GET** | `/api/pedidos` | Lista paginada con filtros (`estado`, `fecha`) |
| **POST** | `/api/pedidos` | Crea un nuevo pedido con líneas de producto |
| **PATCH** | `/api/pedidos/{id}/estado` | Actualiza el estado de una orden |
| **GET** | `/api/clientes` | Lista todos los clientes registrados |
| **DELETE** | `/api/pedidos/{id}` | Eliminación física de un pedido |

---

## 🧬 Estructura del Código (Arquitectura)

El proyecto sigue una arquitectura de capas limpia:

* **`domain/`**: Entidades JPA que representan las tablas en la BD.
* **`controller/`**: Puntos de entrada REST y manejo de peticiones HTTP.
* **`service/`**: Capa de lógica de negocio (donde ocurren los cálculos y validaciones).
* **`repository/`**: Interfaces que heredan de `JpaRepository` para el acceso a datos.
* **`dto/`**: Objetos de transferencia de datos para evitar exponer entidades directamente.
* **`exception/`**: Configuraciones para el manejo de errores centralizado.

---

## 🤝 Contribuciones

1. Haz un Fork del proyecto.
2. Crea una rama para tu mejora (`git checkout -b feature/MejoraIncreible`).
3. Haz un commit de tus cambios (`git commit -m 'Añadir mejora'`).
4. Haz un Push a la rama (`git push origin feature/MejoraIncreible`).
5. Abre un Pull Request.
