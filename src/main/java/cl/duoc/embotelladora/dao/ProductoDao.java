package cl.duoc.embotelladora.dao;
//el * por que importa todas las clases en una sola linia en vez de 4
import cl.duoc.embotelladora.model.*;
import cl.duoc.embotelladora.util.OracleConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// DAO(Objeto de acceso a datos) es una clase para hablar con la base de datos(guardar,leer,actualizar y eliminar(CRUD)).
public class ProductoDao {

    // Inserta cualquier subclase de Producto en la tabla PRODUCTO.
    public void insertar(Producto p) throws SQLException {
        String sql = """
            INSERT INTO PRODUCTO (
                CODIGO, NOMBRE, PRECIO_UNITARIO, STOCK, VOLUMEN_ML, TIPO_CATEGORIA,
                NIVEL_GASIFICACION, SABOR, PORCENTAJE_FRUTA, CONTIENE_CONSERVANTES, TIPO_AGUA, ORIGEN
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        // try-with-resources: abre la conexión y el PreparedStatement, y los cierra solos al terminar.
        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // atributos comunes de la clase padre Producto
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setDouble(3, p.getPrecioUnitario());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getVolumenMl());
            ps.setString(6, p.getTipoCategoria());

            // inicializamos las columnas específicas en NULL por defecto
            ps.setNull(7, Types.DOUBLE);   // NIVEL_GASIFICACION
            ps.setNull(8, Types.VARCHAR);  // SABOR
            ps.setNull(9, Types.DOUBLE);   // PORCENTAJE_FRUTA
            ps.setNull(10, Types.INTEGER); // CONTIENE_CONSERVANTES (1 = sí, 0 = no)
            ps.setNull(11, Types.VARCHAR); // TIPO_AGUA
            ps.setNull(12, Types.VARCHAR); // ORIGEN

            // segun la subclase real (instanceof), llenamos solo sus columnas propias
            if (p instanceof BebidaCarbonatada bc) {
                ps.setDouble(7, bc.getNivelGasificacion());
                ps.setString(8, bc.getSabor());
            } else if (p instanceof BebidaNatural bn) {
                ps.setDouble(9, bn.getPorcentajeFruta());
                ps.setInt(10, bn.isContieneConservantes() ? 1 : 0);
            } else if (p instanceof AguaEmbotellada ae) {
                ps.setString(11, ae.getTipoAgua());
                ps.setString(12, ae.getOrigen());
            }

            ps.executeUpdate();
        }
    }

    // Actualiza nombre, precio, stock, volumen y atributos específicos de un producto existente.
    public void actualizar(Producto p) throws SQLException {
        String sql = """
            UPDATE PRODUCTO SET
                NOMBRE = ?, PRECIO_UNITARIO = ?, STOCK = ?, VOLUMEN_ML = ?,
                NIVEL_GASIFICACION = ?, SABOR = ?, PORCENTAJE_FRUTA = ?,
                CONTIENE_CONSERVANTES = ?, TIPO_AGUA = ?, ORIGEN = ?
            WHERE CODIGO = ?
        """;

        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPrecioUnitario());
            ps.setInt(3, p.getStock());
            ps.setInt(4, p.getVolumenMl());

            ps.setNull(5, Types.DOUBLE);
            ps.setNull(6, Types.VARCHAR);
            ps.setNull(7, Types.DOUBLE);
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);

            if (p instanceof BebidaCarbonatada bc) {
                ps.setDouble(5, bc.getNivelGasificacion());
                ps.setString(6, bc.getSabor());
            } else if (p instanceof BebidaNatural bn) {
                ps.setDouble(7, bn.getPorcentajeFruta());
                ps.setInt(8, bn.isContieneConservantes() ? 1 : 0);
            } else if (p instanceof AguaEmbotellada ae) {
                ps.setString(9, ae.getTipoAgua());
                ps.setString(10, ae.getOrigen());
            }

            ps.setString(11, p.getCodigo());
            ps.executeUpdate();
        }
    }

    // Actualiza únicamente el stock de un producto (muy útil para ingresos y descuentos).
    public void actualizarStock(String codigo, int nuevoStock) throws SQLException {
        String sql = "UPDATE PRODUCTO SET STOCK = ? WHERE CODIGO = ?";
        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nuevoStock);
            ps.setString(2, codigo);
            ps.executeUpdate();
        }
    }

    // Elimina un producto por su código.
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM PRODUCTO WHERE CODIGO = ?";
        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    // Busca un producto específico por código. Retorna null si no existe.
    public Producto buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT * FROM PRODUCTO WHERE CODIGO = ?";
        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs);
                }
            }
        }
        return null;
    }

    // Retorna todos los productos ordenados por código.
    public List<Producto> listarTodos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM PRODUCTO ORDER BY CODIGO";
        try (Connection conn = OracleConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        }
        return lista;
    }

    //Herramienta interna que toma los datos de la tabla de Oracle y arma el objeto de bebida que corresponde.
    private Producto mapearProducto(ResultSet rs) throws SQLException {
        String codigo = rs.getString("CODIGO");
        String nombre = rs.getString("NOMBRE");
        double precio = rs.getDouble("PRECIO_UNITARIO");
        int stock = rs.getInt("STOCK");
        int volumen = rs.getInt("VOLUMEN_ML");
        String categoria = rs.getString("TIPO_CATEGORIA");

        return switch (categoria.toUpperCase()) {
            case "CARBONATADA" -> new BebidaCarbonatada(
                    codigo, nombre, precio, stock, volumen,
                    rs.getDouble("NIVEL_GASIFICACION"),
                    rs.getString("SABOR")
            );
            case "NATURAL" -> new BebidaNatural(
                    codigo, nombre, precio, stock, volumen,
                    rs.getDouble("PORCENTAJE_FRUTA"),
                    rs.getInt("CONTIENE_CONSERVANTES") == 1
            );
            case "AGUA" -> new AguaEmbotellada(
                    codigo, nombre, precio, stock, volumen,
                    rs.getString("TIPO_AGUA"),
                    rs.getString("ORIGEN")
            );
            default -> throw new SQLException("Categoria de producto desconocida: " + categoria);
        };
    }
}

