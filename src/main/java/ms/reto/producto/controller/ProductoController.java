package ms.reto.producto.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ms.reto.producto.controller.dto.ProductoRequest;
import ms.reto.producto.controller.dto.ProductoResponse;
import ms.reto.producto.service.ProductoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ProductoResponse> crearProducto(@Valid @RequestBody ProductoRequest request) {
        return productoService.save(request);
    }

    @GetMapping
    public Flux<ProductoResponse> listarProductos(
            @RequestParam(required = false) String descripcion) {
        return productoService.findAll(descripcion);
    }

    @GetMapping("/{id}")
    public Mono<ProductoResponse> obtenerPorId(@PathVariable Long id) {
        return productoService.findById(id);
    }

    @PutMapping("/{id}")
    public Mono<ProductoResponse> actualizarProducto(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequest request) {
        return productoService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> eliminarProducto(@PathVariable Long id) {
        return productoService.deleteById(id);
    }
}