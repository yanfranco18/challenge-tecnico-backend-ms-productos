# Challenge Técnico: Backend Java Developer

## 1. Objetivo

Desarrollar un microservicio reactivo con un dominio acotado (ej.
Gestión de Productos o Clientes), aplicando programación funcional y
reactiva de extremo a extremo.

## 2. Stack Tecnológico (Obligatorio)

-   Java 17+ (Uso de Records y APIs funcionales).
-   Spring Boot 3.x.
-   Spring WebFlux (Programación Reactiva).
-   Spring Data R2DBC (Persistencia no bloqueante).
-   H2 Database (Driver R2DBC).
-   JUnit 5 & Mockito.
-   Docker & Docker Compose.

## 3. Requerimientos Técnicos

### A. Desarrollo y Reactividad

-   Implementar un CRUD básico (mínimo 4 endpoints) con flujos `Mono` y
    `Flux`.
-   Manejo de errores reactivo estandarizado (ej: `onErrorResume` o
    `@ControllerAdvice`).
-   Uso estricto de Programación Funcional: Lambdas, Streams y Optional
    (donde aplique).

### B. Persistencia

-   Configuración de R2DBC.
-   Incluir archivo `schema.sql` para la creación automática de tablas
    al iniciar la aplicación.

### C. Calidad y Pruebas

-   **Pruebas Unitarias:** Cobertura de la lógica de negocio (Service) y
    controladores (`WebTestClient`).
-   **Code Coverage:** Configurar JaCoCo. Se requiere un mínimo del 70%
    de cobertura en la capa de servicios.

### D. Infraestructura

-   **Dockerfile:** El microservicio debe poder construirse como imagen.
-   **Docker Compose:** Archivo `docker-compose.yml` para levantar la
    solución completa con un solo comando.

## 4. Entregables

1.  **Código Fuente:** Repositorio limpio, siguiendo principios SOLID.
2.  **Documentación (`README.md`):**
    -   Instrucciones para compilar y ejecutar mediante Docker.
    -   Instrucciones para ejecutar los tests y generar el reporte de
        cobertura.
    -   Ejemplos de consumo de los endpoints (cURL o colección de
        Postman).
