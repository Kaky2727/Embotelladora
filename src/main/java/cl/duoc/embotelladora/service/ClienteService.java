package cl.duoc.embotelladora.service;

import cl.duoc.embotelladora.model.Cliente;
import cl.duoc.embotelladora.model.Gestionable;
import cl.duoc.embotelladora.repository.ClienteRepository;

import java.sql.SQLException;
import java.util.List;

public class ClienteService implements Gestionable<Cliente, String> {

    private final ClienteRepository repository = new ClienteRepository();

    @Override
    public void registrar(Cliente cliente) throws Exception {
        if (cliente.getRut() == null || cliente.getRut().isBlank()) {
            throw new IllegalArgumentException("El RUT es obligatorio.");
        }
        if (repository.existePorRut(cliente.getRut())) {
            throw new IllegalArgumentException("Ya existe un cliente con RUT: " + cliente.getRut());
        }
        repository.guardar(cliente);
    }

    @Override
    public void actualizar(Cliente cliente) throws Exception {
        if (!repository.existePorRut(cliente.getRut())) {
            throw new IllegalArgumentException("No existe un cliente con RUT: " + cliente.getRut());
        }
        repository.actualizar(cliente);
    }

    @Override
    public void eliminar(String rut) throws Exception {
        repository.eliminar(rut);
    }

    public List<Cliente> listarTodos() throws SQLException {
        return repository.listarTodos();
    }
}

// Se encarga de revisar los datos de los clientes (como que el RUT no esté repetido o vacío) antes de guardarlos o mostrarlos en pantalla.