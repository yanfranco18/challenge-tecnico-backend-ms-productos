package ms.reto.producto.service.impl;

import ms.reto.producto.controller.dto.ProductoRequest;
import ms.reto.producto.controller.dto.ProductoResponse;
import ms.reto.producto.excepciones.ProductoNotFoundException;
import ms.reto.producto.mapper.ProductoMapper;
import ms.reto.producto.mock.ProductoMock;
import ms.reto.producto.repositorio.ProductoRepositorio;
import ms.reto.producto.repositorio.model.Producto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductoServiceImpl - Pruebas Unitarias de Lógica de Negocio")
class ProductoServiceImplTest {

    @Mock
    private ProductoRepositorio productoRepositorio;

    @Mock
    private ProductoMapper productoMapper;

    @InjectMocks
    private ProductoServiceImpl productoService;

    @Nested
    @DisplayName("Guardar Producto (save)")
    class SaveProductoTests {

        @Test
        @DisplayName("Debe guardar un producto exitosamente en orden reactivo")
        void debeGuardarProductoExitosamente() {
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            Producto productoParaGuardar = ProductoMock.crearProductoSinId();
            Producto productoGuardado = ProductoMock.crearProductoValido();
            ProductoResponse expectedResponse = ProductoMock.crearProductoResponseValido();

            when(productoMapper.toEntity(request)).thenReturn(productoParaGuardar);
            when(productoRepositorio.save(productoParaGuardar)).thenReturn(Mono.just(productoGuardado));
            when(productoMapper.toResponse(productoGuardado)).thenReturn(expectedResponse);

            Mono<ProductoResponse> resultado = productoService.save(request);

            verify(productoRepositorio, never()).save(any());

            StepVerifier.create(resultado)
                    .expectNext(expectedResponse)
                    .verifyComplete();

            InOrder inOrder = inOrder(productoMapper, productoRepositorio);
            inOrder.verify(productoMapper).toEntity(request);
            inOrder.verify(productoRepositorio).save(productoParaGuardar);
            inOrder.verify(productoMapper).toResponse(productoGuardado);
        }

        @Test
        @DisplayName("Debe asignar fechaIngreso actual cuando viene nula")
        void debeAsignarFechaIngresoPorDefectoCuandoEsNula() {
            ProductoRequest requestSinFecha = new ProductoRequest("Mouse", 5, 25.50, null);
            Producto entidadSinFecha = Producto.builder()
                    .descripcion("Mouse")
                    .cantidad(5)
                    .precio(25.50)
                    .fechaIngreso(null)
                    .build();
            ProductoResponse response = new ProductoResponse(
                    2L, "Mouse", 5, 25.50, LocalDateTime.now());

            when(productoMapper.toEntity(requestSinFecha)).thenReturn(entidadSinFecha);
            when(productoRepositorio.save(any(Producto.class))).thenAnswer(invocation -> {
                Producto p = invocation.getArgument(0);
                p.setProductoId(2L);
                return Mono.just(p);
            });
            when(productoMapper.toResponse(any(Producto.class))).thenReturn(response);

            StepVerifier.create(productoService.save(requestSinFecha))
                    .expectNext(response)
                    .verifyComplete();

            ArgumentCaptor<Producto> captor = ArgumentCaptor.forClass(Producto.class);
            verify(productoRepositorio).save(captor.capture());
            assertThat(captor.getValue().getFechaIngreso()).isNotNull();
        }

        @Test
        @DisplayName("Debe propagar error del repositorio")
        void debePropagarErrorDelRepositorio() {
            ProductoRequest request = ProductoMock.crearProductoRequestValido();
            Producto producto = ProductoMock.crearProductoSinId();

            when(productoMapper.toEntity(request)).thenReturn(producto);
            when(productoRepositorio.save(producto)).thenReturn(Mono.error(new RuntimeException("Error de BD")));

            StepVerifier.create(productoService.save(request))
                    .expectErrorMatches(error -> error instanceof RuntimeException
                            && error.getMessage().equals("Error de BD"))
                    .verify();
        }
    }

    @Nested
    @DisplayName("Buscar Producto por ID (findById)")
    class FindByIdTests {

        @Test
        @DisplayName("Debe encontrar un producto existente")
        void debeEncontrarProductoExistente() {
            Long id = ProductoMock.getIdValido();
            Producto producto = ProductoMock.crearProductoValido();
            ProductoResponse expectedResponse = ProductoMock.crearProductoResponseValido();

            when(productoRepositorio.findById(id)).thenReturn(Mono.just(producto));
            when(productoMapper.toResponse(producto)).thenReturn(expectedResponse);

            StepVerifier.create(productoService.findById(id))
                    .expectNext(expectedResponse)
                    .verifyComplete();

            verify(productoRepositorio, times(1)).findById(id);
            verify(productoMapper, times(1)).toResponse(producto);
            verifyNoMoreInteractions(productoRepositorio, productoMapper);
        }

        @Test
        @DisplayName("Debe lanzar ProductoNotFoundException cuando no existe")
        void debeLanzarExcepcionCuandoNoExiste() {
            Long idInexistente = ProductoMock.getIdInexistente();

            when(productoRepositorio.findById(idInexistente)).thenReturn(Mono.empty());

            StepVerifier.create(productoService.findById(idInexistente))
                    .expectErrorMatches(error -> error instanceof ProductoNotFoundException
                            && error.getMessage().contains("Producto no encontrado con ID: " + idInexistente))
                    .verify();

            verify(productoMapper, never()).toResponse(any());
        }

        @Test
        @DisplayName("Debe propagar error del repositorio")
        void debePropagarErrorDelRepositorio() {
            Long id = ProductoMock.getIdValido();

            when(productoRepositorio.findById(id)).thenReturn(Mono.error(new RuntimeException("Error de conexión")));

            StepVerifier.create(productoService.findById(id))
                    .expectError(RuntimeException.class)
                    .verify();
        }
    }

    @Nested
    @DisplayName("Listar Productos (findAll)")
    class FindAllTests {

        @Test
        @DisplayName("Debe listar todos los productos sin filtro")
        void debeListarTodosSinFiltro() {
            Producto p1 = ProductoMock.crearProductoValido();
            Producto p2 = Producto.builder()
                    .productoId(2L)
                    .descripcion("Monitor Samsung")
                    .cantidad(5)
                    .precio(300.0)
                    .fechaIngreso(ProductoMock.getFechaIngreso())
                    .build();
            ProductoResponse r1 = ProductoMock.crearProductoResponseValido();
            ProductoResponse r2 = ProductoMock.crearProductoResponsePersonalizado(
                    2L, "Monitor Samsung", 5, 300.0, ProductoMock.getFechaIngreso());

            when(productoRepositorio.findAll()).thenReturn(Flux.just(p1, p2));
            when(productoMapper.toResponse(p1)).thenReturn(r1);
            when(productoMapper.toResponse(p2)).thenReturn(r2);

            StepVerifier.create(productoService.findAll(null))
                    .expectNext(r1, r2)
                    .verifyComplete();
        }

        @Test
        @DisplayName("Debe ignorar filtro en blanco y retornar todos los productos")
        void debeIgnorarFiltroEnBlanco() {
            Producto p1 = ProductoMock.crearProductoValido();
            ProductoResponse r1 = ProductoMock.crearProductoResponseValido();

            when(productoRepositorio.findAll()).thenReturn(Flux.just(p1));
            when(productoMapper.toResponse(p1)).thenReturn(r1);

            StepVerifier.create(productoService.findAll("   "))
                    .expectNext(r1)
                    .verifyComplete();
        }

        @Test
        @DisplayName("Debe filtrar por descripción ignorando mayúsculas/minúsculas y nulos")
        void debeFiltrarPorDescripcionCaseInsensitive() {
            Producto p1 = ProductoMock.crearProductoValido();
            Producto p2 = Producto.builder()
                    .productoId(2L)
                    .descripcion("Monitor Samsung")
                    .cantidad(5)
                    .precio(300.0)
                    .fechaIngreso(ProductoMock.getFechaIngreso())
                    .build();
            Producto p3 = Producto.builder()
                    .productoId(3L)
                    .descripcion(null)
                    .cantidad(1)
                    .precio(10.0)
                    .fechaIngreso(ProductoMock.getFechaIngreso())
                    .build();
            ProductoResponse r1 = ProductoMock.crearProductoResponseValido();

            when(productoRepositorio.findAll()).thenReturn(Flux.just(p1, p2, p3));
            when(productoMapper.toResponse(p1)).thenReturn(r1);

            StepVerifier.create(productoService.findAll("  dell  "))
                    .expectNext(r1)
                    .verifyComplete();

            verify(productoMapper, never()).toResponse(p2);
            verify(productoMapper, never()).toResponse(p3);
        }

        @Test
        @DisplayName("Debe retornar Flux vacío cuando no hay coincidencias")
        void debeRetornarFluxVacio() {
            when(productoRepositorio.findAll()).thenReturn(Flux.empty());

            StepVerifier.create(productoService.findAll("inexistente"))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("Actualizar Producto (update)")
    class UpdateProductoTests {

        @Test
        @DisplayName("Debe actualizar un producto existente con nuevos datos")
        void debeActualizarProductoExitosamente() {
            Long id = ProductoMock.getIdValido();
            Producto existente = ProductoMock.crearProductoValido();
            LocalDateTime nuevaFecha = LocalDateTime.of(2026, 5, 1, 12, 0, 0);
            ProductoRequest request = new ProductoRequest("Laptop Dell XPS 15", 8, 1599.99, nuevaFecha);
            ProductoResponse expectedResponse = ProductoMock.crearProductoResponsePersonalizado(
                    id, "Laptop Dell XPS 15", 8, 1599.99, nuevaFecha);

            when(productoRepositorio.findById(id)).thenReturn(Mono.just(existente));
            when(productoRepositorio.save(any(Producto.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
            when(productoMapper.toResponse(any(Producto.class))).thenReturn(expectedResponse);

            StepVerifier.create(productoService.update(id, request))
                    .expectNext(expectedResponse)
                    .verifyComplete();

            ArgumentCaptor<Producto> captor = ArgumentCaptor.forClass(Producto.class);
            verify(productoRepositorio).save(captor.capture());
            Producto actualizado = captor.getValue();
            assertThat(actualizado.getProductoId()).isEqualTo(id);
            assertThat(actualizado.getDescripcion()).isEqualTo("Laptop Dell XPS 15");
            assertThat(actualizado.getCantidad()).isEqualTo(8);
            assertThat(actualizado.getPrecio()).isEqualTo(1599.99);
            assertThat(actualizado.getFechaIngreso()).isEqualTo(nuevaFecha);
        }

        @Test
        @DisplayName("Debe conservar fechaIngreso existente cuando el request la envía nula")
        void debeConservarFechaIngresoExistenteCuandoEsNula() {
            Long id = ProductoMock.getIdValido();
            Producto existente = ProductoMock.crearProductoValido();
            ProductoRequest request = new ProductoRequest("Laptop Renovada", 12, 1100.0, null);
            ProductoResponse expectedResponse = ProductoMock.crearProductoResponsePersonalizado(
                    id, "Laptop Renovada", 12, 1100.0, existente.getFechaIngreso());

            when(productoRepositorio.findById(id)).thenReturn(Mono.just(existente));
            when(productoRepositorio.save(any(Producto.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
            when(productoMapper.toResponse(any(Producto.class))).thenReturn(expectedResponse);

            StepVerifier.create(productoService.update(id, request))
                    .expectNext(expectedResponse)
                    .verifyComplete();

            ArgumentCaptor<Producto> captor = ArgumentCaptor.forClass(Producto.class);
            verify(productoRepositorio).save(captor.capture());
            assertThat(captor.getValue().getFechaIngreso()).isEqualTo(existente.getFechaIngreso());
        }

        @Test
        @DisplayName("Debe lanzar ProductoNotFoundException si el producto a actualizar no existe")
        void debeLanzarExcepcionSiNoExisteAlActualizar() {
            Long id = ProductoMock.getIdInexistente();
            ProductoRequest request = ProductoMock.crearProductoRequestValido();

            when(productoRepositorio.findById(id)).thenReturn(Mono.empty());

            StepVerifier.create(productoService.update(id, request))
                    .expectError(ProductoNotFoundException.class)
                    .verify();

            verify(productoRepositorio, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Eliminar Producto (deleteById)")
    class DeleteByIdTests {

        @Test
        @DisplayName("Debe eliminar un producto existente")
        void debeEliminarProductoExistente() {
            Long id = ProductoMock.getIdValido();
            Producto existente = ProductoMock.crearProductoValido();

            when(productoRepositorio.findById(id)).thenReturn(Mono.just(existente));
            when(productoRepositorio.delete(existente)).thenReturn(Mono.empty());

            StepVerifier.create(productoService.deleteById(id))
                    .verifyComplete();

            verify(productoRepositorio).findById(id);
            verify(productoRepositorio).delete(existente);
        }

        @Test
        @DisplayName("Debe lanzar ProductoNotFoundException si el producto a eliminar no existe")
        void debeLanzarExcepcionSiNoExisteAlEliminar() {
            Long id = ProductoMock.getIdInexistente();

            when(productoRepositorio.findById(id)).thenReturn(Mono.empty());

            StepVerifier.create(productoService.deleteById(id))
                    .expectError(ProductoNotFoundException.class)
                    .verify();

            verify(productoRepositorio, never()).delete(any());
        }
    }
}
