package ms.reto.producto.repositorio;

import ms.reto.producto.repositorio.model.Producto;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepositorio extends ReactiveCrudRepository<Producto, Long> {

}
