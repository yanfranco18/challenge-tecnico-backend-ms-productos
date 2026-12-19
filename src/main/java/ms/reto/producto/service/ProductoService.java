package ms.reto.producto.service;

import ms.reto.producto.controller.dto.ProductoRequest;
import ms.reto.producto.controller.dto.ProductoResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductoService {
    Mono<ProductoResponse> save(ProductoRequest request);
    Mono<ProductoResponse> findById(Long id);
    Flux<ProductoResponse> findAll(String descripcion);
    Mono<ProductoResponse> update(Long id, ProductoRequest request);
    Mono<Void> deleteById(Long id);
}