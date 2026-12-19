package ms.reto.producto.excepciones;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(
        String mensaje,
        String codigo,
        LocalDateTime timestamp,
        List<String> detalles
) {}