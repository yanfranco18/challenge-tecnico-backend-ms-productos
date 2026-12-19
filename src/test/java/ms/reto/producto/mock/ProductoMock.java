package ms.reto.producto.mock;

import ms.reto.producto.controller.dto.ProductoRequest;
import ms.reto.producto.controller.dto.ProductoResponse;
import ms.reto.producto.repositorio.model.Producto;

import java.time.LocalDateTime;

/**
 * Clase Mock para proporcionar datos de prueba consistentes.
 * Sigue el enfoque DDD (Domain-Driven Design) para la creación de datos de prueba.
 */
public class ProductoMock {

    private static final Long ID_VALIDO = 1L;
    private static final String DESCRIPCION = "Laptop Dell XPS 13";
    private static final Integer CANTIDAD = 10;
    private static final Double PRECIO = 1299.99;
    private static final LocalDateTime FECHA_INGRESO = LocalDateTime.of(2024, 1, 15, 10, 30, 0);

    private static final Long ID_INEXISTENTE = 999L;
    private static final String DESCRIPCION_VACIA = "";
    private static final Integer CANTIDAD_NEGATIVA = -5;
    private static final Double PRECIO_INVALIDO = 0.00;

    /**
     * Crea un Producto válido con datos de prueba por defecto.
     *
     * @return Producto con datos válidos
     */
    public static Producto crearProductoValido() {
        return Producto.builder()
                .productoId(ID_VALIDO)
                .descripcion(DESCRIPCION)
                .cantidad(CANTIDAD)
                .precio(PRECIO)
                .fechaIngreso(FECHA_INGRESO)
                .build();
    }

    /**
     * Crea un Producto sin ID (simula nuevo producto a guardar).
     *
     * @return Producto sin ID
     */
    public static Producto crearProductoSinId() {
        return Producto.builder()
                .descripcion(DESCRIPCION)
                .cantidad(CANTIDAD)
                .precio(PRECIO)
                .fechaIngreso(FECHA_INGRESO)
                .build();
    }

    /**
     * Crea un ProductoRequest válido.
     *
     * @return ProductoRequest con datos válidos
     */
    public static ProductoRequest crearProductoRequestValido() {
        return new ProductoRequest(
                DESCRIPCION,
                CANTIDAD,
                PRECIO,
                FECHA_INGRESO
        );
    }

    /**
     * Crea un ProductoRequest con descripción vacía.
     *
     * @return ProductoRequest con descripción inválida
     */
    public static ProductoRequest crearProductoRequestDescripcionVacia() {
        return new ProductoRequest(
                DESCRIPCION_VACIA,
                CANTIDAD,
                PRECIO,
                FECHA_INGRESO
        );
    }

    /**
     * Crea un ProductoRequest con cantidad negativa.
     *
     * @return ProductoRequest con cantidad inválida
     */
    public static ProductoRequest crearProductoRequestCantidadNegativa() {
        return new ProductoRequest(
                DESCRIPCION,
                CANTIDAD_NEGATIVA,
                PRECIO,
                FECHA_INGRESO
        );
    }

    /**
     * Crea un ProductoRequest con precio inválido.
     *
     * @return ProductoRequest con precio inválido
     */
    public static ProductoRequest crearProductoRequestPrecioInvalido() {
        return new ProductoRequest(
                DESCRIPCION,
                CANTIDAD,
                PRECIO_INVALIDO,
                FECHA_INGRESO
        );
    }

    /**
     * Crea un ProductoResponse válido.
     *
     * @return ProductoResponse con datos válidos
     */
    public static ProductoResponse crearProductoResponseValido() {
        return new ProductoResponse(
                ID_VALIDO,
                DESCRIPCION,
                CANTIDAD,
                PRECIO,
                FECHA_INGRESO
        );
    }

    /**
     * Crea un ProductoResponse con datos personalizados.
     *
     * @param id ID del producto
     * @param descripcion Descripción del producto
     * @param cantidad Cantidad en stock
     * @param precio Precio unitario
     * @param fechaIngreso Fecha de ingreso
     * @return ProductoResponse personalizado
     */
    public static ProductoResponse crearProductoResponsePersonalizado(
            Long id, String descripcion, Integer cantidad, Double precio, LocalDateTime fechaIngreso) {
        return new ProductoResponse(id, descripcion, cantidad, precio, fechaIngreso);
    }

    /**
     * Obtiene el ID válido usado en las pruebas.
     *
     * @return ID válido
     */
    public static Long getIdValido() {
        return ID_VALIDO;
    }

    /**
     * Obtiene el ID inexistente usado en las pruebas.
     *
     * @return ID inexistente
     */
    public static Long getIdInexistente() {
        return ID_INEXISTENTE;
    }

    /**
     * Obtiene la descripción válida usada en las pruebas.
     *
     * @return Descripción válida
     */
    public static String getDescripcion() {
        return DESCRIPCION;
    }

    /**
     * Obtiene la cantidad válida usada en las pruebas.
     *
     * @return Cantidad válida
     */
    public static Integer getCantidad() {
        return CANTIDAD;
    }

    /**
     * Obtiene el precio válido usado en las pruebas.
     *
     * @return Precio válido
     */
    public static Double getPrecio() {
        return PRECIO;
    }

    /**
     * Obtiene la fecha de ingreso usada en las pruebas.
     *
     * @return Fecha de ingreso
     */
    public static LocalDateTime getFechaIngreso() {
        return FECHA_INGRESO;
    }
}

