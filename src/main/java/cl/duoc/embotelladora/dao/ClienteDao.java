package cl.duoc.embotelladora.dao;

import cl.duoc.embotelladora.model.Cliente;
import cl.duoc.embotelladora.util.OracleConnectionManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDao {

    public void insertar(Cliente c) throws SQLException {
        String sql = "INSERT INTO CLIENTE (RUT, NOMBRE, DIRECCION, TELEFONO) VALUES (?, ?, ?, ?)";
        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getRut());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getDireccion());
            ps.setString(4, c.getTelefono());
            ps.executeUpdate();
        }
    }

    public void actualizar(Cliente c) throws SQLException {
        String sql = "UPDATE CLIENTE SET NOMBRE = ?, DIRECCION = ?, TELEFONO = ? WHERE RUT = ?";
        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDireccion());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getRut());
            ps.executeUpdate();
        }
    }

    public void eliminar(String rut) throws SQLException {
        String sql = "DELETE FROM CLIENTE WHERE RUT = ?";
        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            ps.executeUpdate();
        }
    }

    public Cliente buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT RUT, NOMBRE, DIRECCION, TELEFONO FROM CLIENTE WHERE RUT = ?";
        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("RUT"),
                            rs.getString("NOMBRE"),
                            rs.getString("DIRECCION"),
                            rs.getString("TELEFONO")
                    );
                }
            }
        }
        return null;
    }

    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT RUT, NOMBRE, DIRECCION, TELEFONO FROM CLIENTE ORDER BY NOMBRE";
        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("RUT"),
                        rs.getString("NOMBRE"),
                        rs.getString("DIRECCION"),
                        rs.getString("TELEFONO")
                ));
            }
        }
        return lista;
    }
}


/*Solo maneja una tabla(CLIENTE)sin herencia, es mas directa*/

