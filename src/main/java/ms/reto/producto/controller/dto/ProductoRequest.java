package ms.reto.producto.controller.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record ProductoRequest(
        @NotBlank(message = "La descripción no puede estar vacía")
        String descripcion,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 0, message = "La cantidad debe ser mayor o igual a 0")
        Integer cantidad,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
        Double precio,

        LocalDateTime fechaIngreso
) {}
