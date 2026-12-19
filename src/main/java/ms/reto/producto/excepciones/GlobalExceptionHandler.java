package ms.reto.producto.excepciones;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Manejo de Producto No Encontrado
    @ExceptionHandler(ProductoNotFoundException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleProductoNotFound(ProductoNotFoundException ex) {
        log.error("Producto no encontrado: {}", ex.getMessage());
        return buildResponse(ex.getMessage(), "PRODUCTO_NOT_FOUND", HttpStatus.NOT_FOUND, null);
    }

    // 2. Manejo de Validaciones (@Valid) usando Streams
    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleValidationErrors(WebExchangeBindException ex) {
        log.error("Error de validación en la petición de productos");

        List<String> detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .sorted()
                .toList();

        return buildResponse("Datos de entrada inválidos", "VALIDATION_ERROR", HttpStatus.BAD_REQUEST, detalles);
    }

    // 3. Manejo de parámetros o cuerpo JSON mal formado
    @ExceptionHandler(ServerWebInputException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleInvalidInput(ServerWebInputException ex) {
        log.error("Error en el formato de entrada: {}", ex.getReason());
        return buildResponse("Formato de entrada inválido", "INVALID_INPUT", HttpStatus.BAD_REQUEST, null);
    }

    // 4. Manejo de Errores de Negocio
    @ExceptionHandler(RuntimeException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleRuntime(RuntimeException ex) {
        log.error("Error de regla de negocio: {}", ex.getMessage());
        return buildResponse(ex.getMessage(), "BUSINESS_ERROR", HttpStatus.BAD_REQUEST, null);
    }

    // 5. Error Genérico
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ErrorResponse>> handleGenericError(Exception ex) {
        log.error("Error no controlado: ", ex);
        return buildResponse("Error interno del servidor", "INTERNAL_SERVER_ERROR", HttpStatus.INTERNAL_SERVER_ERROR, null);
    }

    private Mono<ResponseEntity<ErrorResponse>> buildResponse(
            String mensaje, String codigo, HttpStatus status, List<String> detalles) {
        return Mono.just(ResponseEntity.status(status)
                .body(new ErrorResponse(
                        mensaje,
                        codigo,
                        LocalDateTime.now(),
                        detalles
                )));
    }
}