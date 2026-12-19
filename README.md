# Microservicio de Productos (`ms-productos`)

Microservicio reactivo para la gestión de productos desarrollado con **Java 17**, **Spring Boot 3.2.3**, **Spring WebFlux** y **Spring Data R2DBC** sobre **H2 Database** en memoria.

---

## 🛠️ Stack Tecnológico

| Tecnología | Propósito |
|---|---|
| Java 17 | Records, Lambdas, Streams y `Optional` |
| Spring Boot 3.2.3 | Framework base |
| Spring WebFlux | API REST reactiva no bloqueante (`Mono` / `Flux`) |
| Spring Data R2DBC | Persistencia reactiva |
| H2 Database (`r2dbc-h2`) | Base de datos en memoria inicializada con `schema.sql` |
| MapStruct & Lombok | Mapeo entre DTOs y entidad, reducción de boilerplate |
| Jakarta Validation | Validación declarativa de entrada |
| JUnit 5, Mockito, `StepVerifier`, `WebTestClient` | Pruebas unitarias y de capa web |
| JaCoCo (`0.8.12`) | Reporte y verificación de cobertura (mínimo 70% en `service.impl`) |
| Docker & Docker Compose | Empaquetado y despliegue con un solo comando |

---

## 🏗️ Estructura del Proyecto

```text
reto-ms-productos/
├── src/main/java/ms/reto/producto/
│   ├── ProductoApplication.java
│   ├── controller/
│   │   ├── ProductoController.java
│   │   └── dto/
│   │       ├── ProductoRequest.java        # Record con validaciones
│   │       └── ProductoResponse.java       # Record de respuesta
│   ├── service/
│   │   ├── ProductoService.java
│   │   └── impl/ProductoServiceImpl.java   # Lógica reactiva y funcional
│   ├── repositorio/
│   │   ├── ProductoRepositorio.java        # ReactiveCrudRepository
│   │   └── model/Producto.java
│   ├── mapper/ProductoMapper.java
│   └── excepciones/
│       ├── GlobalExceptionHandler.java     # @RestControllerAdvice
│       ├── ErrorResponse.java              # Record de error estandarizado
│       └── ProductoNotFoundException.java
├── src/main/resources/
│   ├── application.yaml
│   └── schema.sql                          # Creación automática de tabla
├── src/test/java/ms/reto/producto/
│   ├── ProductoApplicationTests.java
│   ├── controller/ProductoControllerTest.java   # WebTestClient (@WebFluxTest)
│   ├── service/impl/ProductoServiceImplTest.java # JUnit 5 + Mockito + StepVerifier
│   └── mock/ProductoMock.java
├── Dockerfile
├── .dockerignore
├── docker-compose.yml
├── ms-producto.postman_collection.json
└── pom.xml
```

---

## 🐳 Compilar y Ejecutar con Docker

### Con Docker Compose (recomendado)

Levanta toda la solución con un solo comando:

```bash
docker compose up --build
```

Para ejecutarlo en segundo plano:

```bash
docker compose up --build -d
```

Para detener y eliminar el contenedor:

```bash
docker compose down
```

### Con Docker directamente

```bash
docker build -t ms-productos:1.0.0 .
docker run --rm -p 8080:8080 ms-productos:1.0.0
```

La API quedará disponible en `http://localhost:8080`.

---

## 💻 Ejecución Local (sin Docker)

Requisitos: Java 17+ y Maven 3.9+ (o usar el Maven Wrapper `./mvnw` / `mvnw.cmd`).

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

---

## 🧪 Pruebas y Cobertura (JaCoCo)

Ejecutar pruebas unitarias, generar el reporte HTML/XML de JaCoCo y validar el umbral mínimo del **70%** en la capa de servicios (`ms.reto.producto.service.impl`):

```bash
# Windows
mvnw.cmd clean verify

# Linux / macOS
./mvnw clean verify
```

Si solo deseas ejecutar los tests y generar el reporte:

```bash
mvn test
```

El reporte visual se genera en:

```text
target/site/jacoco/index.html
```

---

## 📡 Endpoints de la API

Base URL: `http://localhost:8080/api/productos`

| Método | Ruta | Flujo Reactivo | Código Éxito | Descripción |
|---|---|---|---|---|
| `POST` | `/api/productos` | `Mono<ProductoResponse>` | `201 Created` | Crea un nuevo producto |
| `GET` | `/api/productos` | `Flux<ProductoResponse>` | `200 OK` | Lista productos (filtro opcional `?descripcion=`) |
| `GET` | `/api/productos/{id}` | `Mono<ProductoResponse>` | `200 OK` | Obtiene un producto por ID |
| `PUT` | `/api/productos/{id}` | `Mono<ProductoResponse>` | `200 OK` | Actualiza un producto existente |
| `DELETE` | `/api/productos/{id}` | `Mono<Void>` | `204 No Content` | Elimina un producto por ID |

### Validaciones de `ProductoRequest`

| Campo | Regla |
|---|---|
| `descripcion` | Obligatoria, no vacía (`@NotBlank`) |
| `cantidad` | Obligatoria, mayor o igual a `0` (`@NotNull`, `@Min(0)`) |
| `precio` | Obligatorio, mayor o igual a `0.01` (`@NotNull`, `@DecimalMin("0.01")`) |
| `fechaIngreso` | Opcional (en creación toma la fecha actual; en actualización conserva la existente si se omite) |

---

## 📝 Ejemplos de Consumo (`cURL`)

### 1. Crear producto (`POST`)

```bash
curl -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -d '{
    "descripcion": "Laptop Dell XPS 13",
    "cantidad": 10,
    "precio": 1299.99,
    "fechaIngreso": "2026-02-20T10:00:00"
  }'
```

### 2. Listar todos los productos (`GET`)

```bash
curl http://localhost:8080/api/productos
```

### 3. Listar productos filtrando por descripción (`GET`)

```bash
curl "http://localhost:8080/api/productos?descripcion=laptop"
```

### 4. Obtener producto por ID (`GET`)

```bash
curl http://localhost:8080/api/productos/1
```

### 5. Actualizar producto (`PUT`)

```bash
curl -X PUT http://localhost:8080/api/productos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "descripcion": "Laptop Dell XPS 15",
    "cantidad": 8,
    "precio": 1599.99,
    "fechaIngreso": "2026-02-20T10:00:00"
  }'
```

### 6. Eliminar producto (`DELETE`)

```bash
curl -X DELETE http://localhost:8080/api/productos/1
```

### Colección de Postman

Puedes importar el archivo [`ms-producto.postman_collection.json`](ms-producto.postman_collection.json) en Postman, que incluye los 5 endpoints CRUD, el filtrado por descripción y casos de error (`404` y `400`).

---

## ⚠️ Respuesta de Error Estandarizada

Todas las excepciones son manejadas de forma centralizada por `GlobalExceptionHandler`:

```json
{
  "mensaje": "Datos de entrada inválidos",
  "codigo": "VALIDATION_ERROR",
  "timestamp": "2026-02-20T10:05:00",
  "detalles": [
    "cantidad: La cantidad debe ser mayor o igual a 0",
    "descripcion: La descripción no puede estar vacía",
    "precio: El precio debe ser mayor a 0"
  ]
}
```

Códigos de error posibles:
- `404 Not Found` → `PRODUCTO_NOT_FOUND`
- `400 Bad Request` → `VALIDATION_ERROR`, `INVALID_INPUT`, `BUSINESS_ERROR`
- `500 Internal Server Error` → `INTERNAL_SERVER_ERROR`
