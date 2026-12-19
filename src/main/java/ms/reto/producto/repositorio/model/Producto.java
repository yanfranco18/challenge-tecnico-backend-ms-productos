package ms.reto.producto.repositorio.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("producto")
public class Producto {
    @Id
    private Long productoId;
    private String descripcion;
    private Integer cantidad;
    private Double precio;
    private LocalDateTime fechaIngreso;
}