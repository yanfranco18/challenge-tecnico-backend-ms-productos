package ms.reto.producto.controller;

import ms.reto.producto.controller.dto.ProductoRequest;
import ms.reto.producto.controller.dto.ProductoResponse;
import ms.reto.producto.excepciones.ErrorResponse;
import ms.reto.producto.excepciones.GlobalExceptionHandler;
import ms.reto.producto.excepciones.ProductoNotFoundException;
import ms.reto.producto.mock.ProductoMock;
import ms.reto.producto.service.ProductoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

@WebFluxTest(ProductoController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("ProductoController - Pruebas con WebTestClient")
class ProductoControllerTest {

    private static final String BASE_URL = "/api/productos";

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ProductoService productoService;

    @Nested
    @DisplayName("POST /api/productos - Crear Producto")
    class CrearProductoTests {

        @Test
        @DisplayName("Debe crear un producto y retornar 201 Created")
        void debeCrearProductoExitosamente() {
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            ProductoResponse expectedResponse = ProductoMock.crearProductoResponseValido();

            when(productoService.save(any(ProductoRequest.class)))
                    .thenReturn(Mono.just(expectedResponse));

            webTestClient.post()
                    .uri(BASE_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isCreated()
                    .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                    .expectBody(ProductoResponse.class)
                    .value(response -> {
                        assertThat(response.productoId()).isEqualTo(ProductoMock.getIdValido());
                        assertThat(response.descripcion()).isEqualTo(ProductoMock.getDescripcion());
                        assertThat(response.cantidad()).isEqualTo(ProductoMock.getCantidad());
                        assertThat(response.precio()).isEqualTo(ProductoMock.getPrecio());
                        assertThat(response.fechaIngreso()).isEqualTo(ProductoMock.getFechaIngreso());
                    });

            verify(productoService, times(1)).save(eq(request));
        }

        @Test
        @DisplayName("Debe retornar 400 Bad Request cuando los datos son inválidos")
        void debeRetornarBadRequestCuandoDatosInvalidos() {
            ProductoRequest requestInvalido = new ProductoRequest("", -5, 0.0, null);

            webTestClient.post()
                    .uri(BASE_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestInvalido)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody(ErrorResponse.class)
                    .value(error -> {
                        assertThat(error.codigo()).isEqualTo("VALIDATION_ERROR");
                        assertThat(error.mensaje()).isEqualTo("Datos de entrada inválidos");
                        assertThat(error.detalles()).hasSize(3);
                        assertThat(error.timestamp()).isNotNull();
                    });

            verifyNoInteractions(productoService);
        }

        @Test
        @DisplayName("Debe retornar 400 Bad Request cuando cantidad o precio son nulos")
        void debeRetornarBadRequestCuandoCamposObligatoriosSonNulos() {
            ProductoRequest requestConNulos = new ProductoRequest("Teclado", null, null, null);

            webTestClient.post()
                    .uri(BASE_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestConNulos)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody(ErrorResponse.class)
                    .value(error -> {
                        assertThat(error.codigo()).isEqualTo("VALIDATION_ERROR");
                        assertThat(error.detalles()).hasSize(2);
                    });

            verifyNoInteractions(productoService);
        }

        @Test
        @DisplayName("Debe retornar 400 Bad Request cuando el JSON está mal formado")
        void debeRetornarBadRequestCuandoJsonMalFormado() {
            webTestClient.post()
                    .uri(BASE_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue("{ json invalido }")
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody(ErrorResponse.class)
                    .value(error -> assertThat(error.codigo()).isEqualTo("INVALID_INPUT"));

            verifyNoInteractions(productoService);
        }
    }

    @Nested
    @DisplayName("GET /api/productos - Listar Productos")
    class ListarProductosTests {

        @Test
        @DisplayName("Debe listar todos los productos y retornar 200 OK")
        void debeListarTodosLosProductos() {
            ProductoResponse producto1 = ProductoMock.crearProductoResponseValido();
            ProductoResponse producto2 = ProductoMock.crearProductoResponsePersonalizado(
                    2L, "Monitor Samsung 27", 5, 299.99, ProductoMock.getFechaIngreso());

            when(productoService.findAll(isNull()))
                    .thenReturn(Flux.just(producto1, producto2));

            webTestClient.get()
                    .uri(BASE_URL)
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBodyList(ProductoResponse.class)
                    .hasSize(2)
                    .contains(producto1, producto2);

            verify(productoService, times(1)).findAll(isNull());
        }

        @Test
        @DisplayName("Debe filtrar productos por descripción")
        void debeFiltrarProductosPorDescripcion() {
            ProductoResponse producto = ProductoMock.crearProductoResponseValido();

            when(productoService.findAll("Laptop"))
                    .thenReturn(Flux.just(producto));

            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder.path(BASE_URL)
                            .queryParam("descripcion", "Laptop")
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBodyList(ProductoResponse.class)
                    .hasSize(1)
                    .contains(producto);

            verify(productoService, times(1)).findAll("Laptop");
        }

        @Test
        @DisplayName("Debe retornar lista vacía cuando no hay productos")
        void debeRetornarListaVacia() {
            when(productoService.findAll(isNull()))
                    .thenReturn(Flux.empty());

            webTestClient.get()
                    .uri(BASE_URL)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBodyList(ProductoResponse.class)
                    .hasSize(0);
        }
    }

    @Nested
    @DisplayName("GET /api/productos/{id} - Obtener Producto por ID")
    class ObtenerPorIdTests {

        @Test
        @DisplayName("Debe retornar 200 OK cuando el producto existe")
        void debeObtenerProductoExistente() {
            Long id = ProductoMock.getIdValido();
            ProductoResponse expectedResponse = ProductoMock.crearProductoResponseValido();

            when(productoService.findById(id)).thenReturn(Mono.just(expectedResponse));

            webTestClient.get()
                    .uri(BASE_URL + "/{id}", id)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(ProductoResponse.class)
                    .isEqualTo(expectedResponse);

            verify(productoService, times(1)).findById(id);
        }

        @Test
        @DisplayName("Debe retornar 404 Not Found cuando el producto no existe")
        void debeRetornarNotFoundCuandoNoExiste() {
            Long id = ProductoMock.getIdInexistente();

            when(productoService.findById(id))
                    .thenReturn(Mono.error(new ProductoNotFoundException("Producto no encontrado con ID: " + id)));

            webTestClient.get()
                    .uri(BASE_URL + "/{id}", id)
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectBody(ErrorResponse.class)
                    .value(error -> {
                        assertThat(error.codigo()).isEqualTo("PRODUCTO_NOT_FOUND");
                        assertThat(error.mensaje()).contains(String.valueOf(id));
                    });
        }

        @Test
        @DisplayName("Debe retornar 400 Bad Request ante una excepción de negocio")
        void debeRetornarBadRequestAnteErrorDeNegocio() {
            Long id = ProductoMock.getIdValido();

            when(productoService.findById(id))
                    .thenReturn(Mono.error(new RuntimeException("Error de negocio")));

            webTestClient.get()
                    .uri(BASE_URL + "/{id}", id)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody(ErrorResponse.class)
                    .value(error -> {
                        assertThat(error.codigo()).isEqualTo("BUSINESS_ERROR");
                        assertThat(error.mensaje()).isEqualTo("Error de negocio");
                    });
        }
    }

    @Nested
    @DisplayName("PUT /api/productos/{id} - Actualizar Producto")
    class ActualizarProductoTests {

        @Test
        @DisplayName("Debe actualizar un producto y retornar 200 OK")
        void debeActualizarProductoExitosamente() {
            Long id = ProductoMock.getIdValido();
            ProductoRequest request = new ProductoRequest(
                    "Laptop Dell XPS 15", 8, 1599.99, ProductoMock.getFechaIngreso());
            ProductoResponse updatedResponse = ProductoMock.crearProductoResponsePersonalizado(
                    id, "Laptop Dell XPS 15", 8, 1599.99, ProductoMock.getFechaIngreso());

            when(productoService.update(eq(id), any(ProductoRequest.class)))
                    .thenReturn(Mono.just(updatedResponse));

            webTestClient.put()
                    .uri(BASE_URL + "/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(ProductoResponse.class)
                    .isEqualTo(updatedResponse);

            verify(productoService, times(1)).update(id, request);
        }

        @Test
        @DisplayName("Debe retornar 404 Not Found al actualizar un producto inexistente")
        void debeRetornarNotFoundAlActualizarInexistente() {
            Long id = ProductoMock.getIdInexistente();
            ProductoRequest request = ProductoMock.crearProductoRequestValido();

            when(productoService.update(eq(id), any(ProductoRequest.class)))
                    .thenReturn(Mono.error(new ProductoNotFoundException("Producto no encontrado con ID: " + id)));

            webTestClient.put()
                    .uri(BASE_URL + "/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectBody(ErrorResponse.class)
                    .value(error -> assertThat(error.codigo()).isEqualTo("PRODUCTO_NOT_FOUND"));
        }

        @Test
        @DisplayName("Debe retornar 400 Bad Request al actualizar con datos inválidos")
        void debeRetornarBadRequestAlActualizarConDatosInvalidos() {
            Long id = ProductoMock.getIdValido();
            ProductoRequest requestInvalido = ProductoMock.crearProductoRequestDescripcionVacia();

            webTestClient.put()
                    .uri(BASE_URL + "/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestInvalido)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody(ErrorResponse.class)
                    .value(error -> assertThat(error.codigo()).isEqualTo("VALIDATION_ERROR"));

            verifyNoInteractions(productoService);
        }
    }

    @Nested
    @DisplayName("DELETE /api/productos/{id} - Eliminar Producto")
    class EliminarProductoTests {

        @Test
        @DisplayName("Debe eliminar un producto y retornar 204 No Content")
        void debeEliminarProductoExitosamente() {
            Long id = ProductoMock.getIdValido();

            when(productoService.deleteById(id)).thenReturn(Mono.empty());

            webTestClient.delete()
                    .uri(BASE_URL + "/{id}", id)
                    .exchange()
                    .expectStatus().isNoContent()
                    .expectBody().isEmpty();

            verify(productoService, times(1)).deleteById(id);
        }

        @Test
        @DisplayName("Debe retornar 404 Not Found al eliminar un producto inexistente")
        void debeRetornarNotFoundAlEliminarInexistente() {
            Long id = ProductoMock.getIdInexistente();

            when(productoService.deleteById(id))
                    .thenReturn(Mono.error(new ProductoNotFoundException("Producto no encontrado con ID: " + id)));

            webTestClient.delete()
                    .uri(BASE_URL + "/{id}", id)
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectBody(ErrorResponse.class)
                    .value(error -> assertThat(error.codigo()).isEqualTo("PRODUCTO_NOT_FOUND"));
        }
    }
}
