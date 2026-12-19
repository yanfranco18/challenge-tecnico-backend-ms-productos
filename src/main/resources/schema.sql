CREATE TABLE IF NOT EXISTS producto (
    producto_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    descripcion VARCHAR(255) NOT NULL,
    cantidad INT NOT NULL,
    precio DOUBLE NOT NULL,
    fecha_ingreso TIMESTAMP NOT NULL
);

INSERT INTO producto (descripcion, cantidad, precio, fecha_ingreso) VALUES
('Laptop Lenovo ThinkPad', 10, 2500.00, CURRENT_TIMESTAMP),
('Mouse Logitech inalámbrico', 25, 85.50, CURRENT_TIMESTAMP),
('Teclado mecánico Redragon', 15, 180.00, CURRENT_TIMESTAMP),
('Monitor Samsung 24 pulgadas', 8, 750.00, CURRENT_TIMESTAMP),
('Disco SSD Kingston 1TB', 20, 320.90, CURRENT_TIMESTAMP);