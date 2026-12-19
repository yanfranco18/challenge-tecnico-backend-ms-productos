package ms.reto.producto.controller.dto;

import java.time.LocalDateTime;

public record ProductoResponse(
        Long productoId,
        String descripcion,
        Integer cantidad,
        Double precio,
        LocalDateTime fechaIngreso
) {}
