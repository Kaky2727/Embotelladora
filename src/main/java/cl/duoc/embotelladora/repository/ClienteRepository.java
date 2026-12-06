package cl.duoc.embotelladora.repository;

import cl.duoc.embotelladora.dao.ClienteDao;
import cl.duoc.embotelladora.model.Cliente;

import java.sql.SQLException;
import java.util.List;

// Capa Repository para Cliente: puente entre ClienteService y ClienteDao.
public class ClienteRepository {

    private final ClienteDao clienteDao;

    public ClienteRepository() {
        this.clienteDao = new ClienteDao();
    }

    public void guardar(Cliente cliente) throws SQLException {
        clienteDao.insertar(cliente);
    }

    public void actualizar(Cliente cliente) throws SQLException {
        clienteDao.actualizar(cliente);
    }

    public void eliminar(String rut) throws SQLException {
        clienteDao.eliminar(rut);
    }

    public Cliente buscarPorRut(String rut) throws SQLException {
        return clienteDao.buscarPorRut(rut);
    }

    public List<Cliente> listarTodos() throws SQLException {
        return clienteDao.listarTodos();
    }

    public boolean existePorRut(String rut) throws SQLException {
        return clienteDao.buscarPorRut(rut) != null;
    }
}