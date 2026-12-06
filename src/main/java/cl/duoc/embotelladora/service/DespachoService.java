package cl.duoc.embotelladora.service;

import cl.duoc.embotelladora.exception.DespachoInvalidoException;
import cl.duoc.embotelladora.exception.StockInsuficienteException;
import cl.duoc.embotelladora.model.Despacho;
import cl.duoc.embotelladora.repository.DespachoRepository;

import java.sql.SQLException;
import java.util.List;

public class DespachoService {

    private final DespachoRepository repository = new DespachoRepository();

    public void registrarDespacho(Despacho despacho) throws DespachoInvalidoException, SQLException {
        if (despacho.getCliente() == null) {
            throw new DespachoInvalidoException("Debe seleccionar un cliente.");
        }
        if (despacho.getDetalles().isEmpty()) {
            throw new DespachoInvalidoException("El despacho debe tener al menos un producto.");
        }
        repository.guardar(despacho);
    }

    // Valida stock de TODOS los productos y luego ejecuta la transacción en Oracle.
    public void confirmarDespacho(String numeroDespacho)
            throws DespachoInvalidoException, StockInsuficienteException, SQLException {
        Despacho despacho = repository.buscarPorNumero(numeroDespacho);
        if (despacho == null) {
            throw new DespachoInvalidoException("No se encontro el despacho: " + numeroDespacho);
        }
        despacho.confirmarDespacho();
        repository.confirmarYDescontarStock(despacho);
    }

    public void cancelarDespacho(String numeroDespacho) throws DespachoInvalidoException, SQLException {
        Despacho despacho = repository.buscarPorNumero(numeroDespacho);
        if (despacho == null) {
            throw new DespachoInvalidoException("No se encontro el despacho: " + numeroDespacho);
        }
        despacho.cancelarDespacho();
        repository.actualizarEstado(numeroDespacho, despacho.getEstado());
    }

    public List<Despacho> listarTodos() throws SQLException {
        return repository.listarTodos();
    }
}

// Se encarga de crear, confirmar y cancelar los despachos, revisando antes que haya stock suficiente para descontarlo sin errores.

