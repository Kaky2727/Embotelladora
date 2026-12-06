package cl.duoc.embotelladora.repository;

import cl.duoc.embotelladora.dao.DespachoDao;
import cl.duoc.embotelladora.model.Despacho;
import cl.duoc.embotelladora.model.EstadoDespacho;

import java.sql.SQLException;
import java.util.List;

// Capa Repository para Despacho: expone las operaciones transaccionales de DespachoDao.
public class DespachoRepository {

    private final DespachoDao despachoDao;

    public DespachoRepository() {
        this.despachoDao = new DespachoDao();
    }

    public void guardar(Despacho despacho) throws SQLException {
        despachoDao.insertar(despacho);
    }

    // Ejecuta la transacción que marca el despacho como CONFIRMADO y descuenta el stock en Oracle.
    public void confirmarYDescontarStock(Despacho despacho) throws SQLException {
        despachoDao.confirmarYDescontarStock(despacho);
    }

    public void actualizarEstado(String numeroDespacho, EstadoDespacho nuevoEstado) throws SQLException {
        despachoDao.actualizarEstado(numeroDespacho, nuevoEstado);
    }

    public Despacho buscarPorNumero(String numeroDespacho) throws SQLException {
        return despachoDao.buscarPorNumero(numeroDespacho);
    }

    public List<Despacho> listarTodos() throws SQLException {
        return despachoDao.listarTodos();
    }
}
