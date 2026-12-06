package cl.duoc.embotelladora.repository;

import cl.duoc.embotelladora.dao.ProductoDao;
import cl.duoc.embotelladora.model.Producto;

import java.sql.SQLException;
import java.util.List;

// Capa Repository: encapsula el acceso a datos de Producto delegando el SQL al DAO.
public class ProductoRepository {

    private final ProductoDao productoDao;

    public ProductoRepository() {
        this.productoDao = new ProductoDao();
    }

    public void guardar(Producto producto) throws SQLException {
        productoDao.insertar(producto);
    }

    public void actualizar(Producto producto) throws SQLException {
        productoDao.actualizar(producto);
    }

    public void actualizarStock(String codigo, int nuevoStock) throws SQLException {
        productoDao.actualizarStock(codigo, nuevoStock);
    }

    public void eliminar(String codigo) throws SQLException {
        productoDao.eliminar(codigo);
    }

    public Producto buscarPorCodigo(String codigo) throws SQLException {
        return productoDao.buscarPorCodigo(codigo);
    }

    public List<Producto> listarTodos() throws SQLException {
        return productoDao.listarTodos();
    }

    // Metodo de apoyo para verificar si el codigo ya existe en Oracle
    // Revisa rápido en la base de datos si ese código de bebida ya está registrado.
    public boolean existePorCodigo(String codigo) throws SQLException {
        return productoDao.buscarPorCodigo(codigo) != null;
    }
}
