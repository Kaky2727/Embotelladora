package cl.duoc.embotelladora.service;

import cl.duoc.embotelladora.exception.ProductoDuplicadoException;
import cl.duoc.embotelladora.exception.ProductoNoEncontradoException;
import cl.duoc.embotelladora.exception.StockInsuficienteException;
import cl.duoc.embotelladora.model.GestionInventario;
import cl.duoc.embotelladora.model.Gestionable;
import cl.duoc.embotelladora.model.Producto;
import cl.duoc.embotelladora.repository.ProductoRepository;

import java.sql.SQLException;
import java.util.List;

public class ProductoService implements GestionInventario, Gestionable<Producto, String> {

    private final ProductoRepository repository = new ProductoRepository();

    @Override
    public void registrar(Producto producto) throws Exception {
        if (repository.existePorCodigo(producto.getCodigo())) {
            throw new ProductoDuplicadoException("Ya existe un producto con el codigo: " + producto.getCodigo());
        }
        repository.guardar(producto);
    }

    @Override
    public void actualizar(Producto producto) throws Exception {
        if (!repository.existePorCodigo(producto.getCodigo())) {
            throw new ProductoNoEncontradoException("No existe el producto con codigo: " + producto.getCodigo());
        }
        repository.actualizar(producto);
    }

    @Override
    public void eliminar(String codigo) throws Exception {
        if (!repository.existePorCodigo(codigo)) {
            throw new ProductoNoEncontradoException("No existe el producto con codigo: " + codigo);
        }
        repository.eliminar(codigo);
    }

    @Override
    public void agregarStock(String codigo, int cantidad) throws ProductoNoEncontradoException {
        try {
            Producto p = repository.buscarPorCodigo(codigo);
            if (p == null) {
                throw new ProductoNoEncontradoException("Producto no encontrado: " + codigo);
            }
            p.agregarStock(cantidad);
            repository.actualizarStock(codigo, p.getStock());
        } catch (SQLException e) {
            throw new RuntimeException("Error de BD al agregar stock: " + e.getMessage(), e);
        }
    }

    @Override
    public void descontarStock(String codigo, int cantidad) throws ProductoNoEncontradoException, StockInsuficienteException {
        try {
            Producto p = repository.buscarPorCodigo(codigo);
            if (p == null) {
                throw new ProductoNoEncontradoException("Producto no encontrado: " + codigo);
            }
            p.descontarStock(cantidad);
            repository.actualizarStock(codigo, p.getStock());
        } catch (SQLException e) {
            throw new RuntimeException("Error de BD al descontar stock: " + e.getMessage(), e);
        }
    }

    @Override
    public int consultarStock(String codigo) throws ProductoNoEncontradoException {
        try {
            Producto p = repository.buscarPorCodigo(codigo);
            if (p == null) {
                throw new ProductoNoEncontradoException("Producto no encontrado: " + codigo);
            }
            return p.getStock();
        } catch (SQLException e) {
            throw new RuntimeException("Error de BD al consultar stock: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Producto> listarProductos() {
        try {
            return repository.listarTodos();
        } catch (SQLException e) {
            throw new RuntimeException("Error de BD al listar productos: " + e.getMessage(), e);
        }
    }
}


/*Implementa las dos interfaces (GestionInventario y Gestionable), valida duplicados y conecta con Oracle vía ProductoRepository*/