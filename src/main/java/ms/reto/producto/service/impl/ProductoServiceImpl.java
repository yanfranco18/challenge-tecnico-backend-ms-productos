package ms.reto.producto.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ms.reto.producto.controller.dto.ProductoRequest;
import ms.reto.producto.controller.dto.ProductoResponse;
import ms.reto.producto.excepciones.ProductoNotFoundException;
import ms.reto.producto.mapper.ProductoMapper;
import ms.reto.producto.repositorio.ProductoRepositorio;
import ms.reto.producto.repositorio.model.Producto;
import ms.reto.producto.service.ProductoService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepositorio productoRepositorio;
    private final ProductoMapper productoMapper;

    @Override
    public Mono<ProductoResponse> save(ProductoRequest request) {
        return Mono.just(request)
                .map(productoMapper::toEntity)
                .map(this::asignarFechaIngresoPorDefecto)
                .flatMap(productoRepositorio::save)
                .map(productoMapper::toResponse)
                .doOnSuccess(p -> log.info("Producto creado con ID: {}", p.productoId()));
    }

    @Override
    public Mono<ProductoResponse> findById(Long id) {
        return buscarEntidadPorId(id)
                .map(productoMapper::toResponse);
    }

    @Override
    public Flux<ProductoResponse> findAll(String descripcion) {
        Optional<String> filtro = Optional.ofNullable(descripcion)
                .map(String::trim)
                .filter(texto -> !texto.isEmpty())
                .map(String::toLowerCase);

        return productoRepositorio.findAll()
                .filter(producto -> coincideConFiltro(producto, filtro))
                .map(productoMapper::toResponse);
    }

    @Override
    public Mono<ProductoResponse> update(Long id, ProductoRequest request) {
        return buscarEntidadPorId(id)
                .map(existente -> actualizarEntidad(existente, request))
                .flatMap(productoRepositorio::save)
                .map(productoMapper::toResponse)
                .doOnSuccess(p -> log.info("Producto actualizado con ID: {}", p.productoId()));
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return buscarEntidadPorId(id)
                .flatMap(productoRepositorio::delete)
                .doOnSuccess(ignored -> log.info("Producto eliminado con ID: {}", id));
    }

    private Mono<Producto> buscarEntidadPorId(Long id) {
        return productoRepositorio.findById(id)
                .switchIfEmpty(Mono.error(() ->
                        new ProductoNotFoundException("Producto no encontrado con ID: " + id)));
    }

    private Producto asignarFechaIngresoPorDefecto(Producto producto) {
        producto.setFechaIngreso(
                Optional.ofNullable(producto.getFechaIngreso())
                        .orElseGet(LocalDateTime::now)
        );
        return producto;
    }

    private Producto actualizarEntidad(Producto existente, ProductoRequest request) {
        return Producto.builder()
                .productoId(existente.getProductoId())
                .descripcion(request.descripcion())
                .cantidad(request.cantidad())
                .precio(request.precio())
                .fechaIngreso(Optional.ofNullable(request.fechaIngreso())
                        .orElseGet(existente::getFechaIngreso))
                .build();
    }

    private boolean coincideConFiltro(Producto producto, Optional<String> filtro) {
        return filtro
                .map(termino -> Optional.ofNullable(producto.getDescripcion())
                        .map(String::toLowerCase)
                        .map(desc -> desc.contains(termino))
                        .orElse(false))
                .orElse(true);
    }
}
