package cl.duoc.embotelladora.dao;

import cl.duoc.embotelladora.exception.DespachoInvalidoException;
import cl.duoc.embotelladora.model.*;
import cl.duoc.embotelladora.util.OracleConnectionManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// encargado de las tablas DESPACHO y DETALLE_DESPACHO e.
public class DespachoDao {

    // Reutilizamos los otros DAOs para reconstruir el Cliente y los Productos al leer desde la BD.
    private final ClienteDao clienteDAO = new ClienteDao();
    private final ProductoDao productoDAO = new ProductoDao();

    // Guarda un despacho nuevo junto con todos sus detalles dentro de UNA sola transacción.
    public void insertar(Despacho despacho) throws SQLException {
        String sqlDespacho = """
            INSERT INTO DESPACHO (NUMERO_DESPACHO, FECHA, RUT_CLIENTE, ESTADO, TOTAL)
            VALUES (?, ?, ?, ?, ?)
        """;
        String sqlDetalle = """
            INSERT INTO DETALLE_DESPACHO (NUMERO_DESPACHO, CODIGO_PRODUCTO, CANTIDAD, PRECIO_UNITARIO)
            VALUES (?, ?, ?, ?)
        """;

        Connection conn = null;
        try {
            conn = OracleConnectionManager.getConnection();
            // Desactivamos el guardado automático para controlar la transacción
            conn.setAutoCommit(false);

            // Insertar la cabecera en la tabla DESPACHO
            try (PreparedStatement psDesp = conn.prepareStatement(sqlDespacho)) {
                psDesp.setString(1, despacho.getNumeroDespacho());
                psDesp.setDate(2, Date.valueOf(despacho.getFecha()));
                psDesp.setString(3, despacho.getCliente().getRut());
                psDesp.setString(4, despacho.getEstado().name());
                psDesp.setDouble(5, despacho.calcularTotal());
                psDesp.executeUpdate();
            }

            // Insertar cada línea en DETALLE_DESPACHO conservando el precio histórico
            try (PreparedStatement psDet = conn.prepareStatement(sqlDetalle)) {
                for (DetalleDespacho det : despacho.getDetalles()) {
                    psDet.setString(1, despacho.getNumeroDespacho());
                    psDet.setString(2, det.getProducto().getCodigo());
                    psDet.setInt(3, det.getCantidad());
                    psDet.setDouble(4, det.getPrecioUnitario());
                    psDet.executeUpdate();
                }
            }

            // confirmo los cambios en Oracle.
            conn.commit();
        } catch (SQLException e) {
            // si ocurre algún error, cancela todos los cambios hechos para que nada quede guardado a medias.
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                OracleConnectionManager.closeConnection(conn);
            }
        }
    }

    // Confirma un despacho en Oracle y descuenta el stock de todos sus productos en una sola transacción.
    public void confirmarYDescontarStock(Despacho despacho) throws SQLException {
        String sqlEstado = "UPDATE DESPACHO SET ESTADO = ? WHERE NUMERO_DESPACHO = ?";
        String sqlStock = "UPDATE PRODUCTO SET STOCK = ? WHERE CODIGO = ?";

        Connection conn = null;
        try {
            conn = OracleConnectionManager.getConnection();
            conn.setAutoCommit(false);

            // actualizar estado del despacho a CONFIRMADO
            try (PreparedStatement psEstado = conn.prepareStatement(sqlEstado)) {
                psEstado.setString(1, EstadoDespacho.CONFIRMADO.name());
                psEstado.setString(2, despacho.getNumeroDespacho());
                psEstado.executeUpdate();
            }

            // actualizar el nuevo stock de cada producto en la tabla PRODUCTO
            try (PreparedStatement psStock = conn.prepareStatement(sqlStock)) {
                for (DetalleDespacho det : despacho.getDetalles()) {
                    psStock.setInt(1, det.getProducto().getStock());
                    psStock.setString(2, det.getProducto().getCodigo());
                    psStock.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                OracleConnectionManager.closeConnection(conn);
            }
        }
    }

    // cambia el estado de un despacho (por ejemplo, a CANCELADO).
    public void actualizarEstado(String numeroDespacho, EstadoDespacho nuevoEstado) throws SQLException {
        String sql = "UPDATE DESPACHO SET ESTADO = ? WHERE NUMERO_DESPACHO = ?";
        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado.name());
            ps.setString(2, numeroDespacho);
            ps.executeUpdate();
        }
    }

    // Busca un despacho específico por su número, incluyendo su cliente y sus detalles.
    public Despacho buscarPorNumero(String numeroDespacho) throws SQLException {
        String sql = "SELECT NUMERO_DESPACHO, FECHA, RUT_CLIENTE, ESTADO FROM DESPACHO WHERE NUMERO_DESPACHO = ?";
        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numeroDespacho);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearDespacho(rs);
                }
            }
        }
        return null;
    }

    // Lista todos los despachos registrados, ordenados del más reciente al más antiguo.
    public List<Despacho> listarTodos() throws SQLException {
        List<Despacho> lista = new ArrayList<>();
        String sql = "SELECT NUMERO_DESPACHO, FECHA, RUT_CLIENTE, ESTADO FROM DESPACHO ORDER BY FECHA DESC, NUMERO_DESPACHO DESC";
        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearDespacho(rs));
            }
        }
        return lista;
    }

    // Reconstruye un objeto Despacho completo a partir de una fila de la tabla DESPACHO.
    private Despacho mapearDespacho(ResultSet rs) throws SQLException {
        String numero = rs.getString("NUMERO_DESPACHO");
        Date fechaSql = rs.getDate("FECHA");
        String rutCliente = rs.getString("RUT_CLIENTE");
        String estadoStr = rs.getString("ESTADO");

        Cliente cliente = clienteDAO.buscarPorRut(rutCliente);
        Despacho despacho = new Despacho(numero, fechaSql.toLocalDate(), cliente);
        despacho.setEstado(EstadoDespacho.valueOf(estadoStr.toUpperCase()));

        // Cargamos los productos que pertenecen a este despacho
        cargarDetalles(despacho);
        return despacho;
    }

    // Lee las filas de DETALLE_DESPACHO y las agrega al objeto Despacho con su precio histórico.
    private void cargarDetalles(Despacho despacho) throws SQLException {
        String sql = "SELECT CODIGO_PRODUCTO, CANTIDAD, PRECIO_UNITARIO FROM DETALLE_DESPACHO WHERE NUMERO_DESPACHO = ?";
        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, despacho.getNumeroDespacho());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Producto prod = productoDAO.buscarPorCodigo(rs.getString("CODIGO_PRODUCTO"));
                    int cantidad = rs.getInt("CANTIDAD");
                    double precioHistorico = rs.getDouble("PRECIO_UNITARIO");

                    // Usamos el constructor histórico para respetar el precio que tenía al momento del despacho
                    DetalleDespacho detalle = new DetalleDespacho(prod, cantidad, precioHistorico);
                    try {
                        despacho.agregarDetalle(detalle);
                    } catch (DespachoInvalidoException e) {
                        throw new SQLException("Error al cargar detalle del despacho: " + e.getMessage(), e);
                    }
                }
            }
        }
    }
}

