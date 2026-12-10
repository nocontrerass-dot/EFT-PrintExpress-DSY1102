package cl.duoc.printexpress.persistence;

import cl.duoc.printexpress.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrdenDAOImpl implements IOrdenDAO {

    @Override
    public List<OrdenImpresion> listarTodas() throws SQLException {
        List<OrdenImpresion> lista = new ArrayList<>();
        String sql = "SELECT o.*, c.nombre_completo, c.telefono, c.tipo_cliente, " +
                     "d.tamano_papel, d.tipo_impresion, " +
                     "p.ancho_cm, p.material_lona, " +
                     "t.tipo_acabado, t.doble_cara " +
                     "FROM orden_impresion o " +
                     "INNER JOIN cliente c ON o.rut_cliente = c.rut " +
                     "LEFT JOIN impresion_documento d ON o.codigo = d.codigo " +
                     "LEFT JOIN pendon_publicitario p ON o.codigo = p.codigo " +
                     "LEFT JOIN tarjeta_presentacion t ON o.codigo = t.codigo " +
                     "ORDER BY o.codigo ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                try {
                    lista.add(mapearOrden(rs));
                } catch (ValidacionNegocioException e) {
                    System.err.println("Registro inconsistente omitido: " + e.getMessage());
                }
            }
        }
        return lista;
    }

    @Override
    public Optional<OrdenImpresion> buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT o.*, c.nombre_completo, c.telefono, c.tipo_cliente, " +
                     "d.tamano_papel, d.tipo_impresion, p.ancho_cm, p.material_lona, " +
                     "t.tipo_acabado, t.doble_cara " +
                     "FROM orden_impresion o " +
                     "INNER JOIN cliente c ON o.rut_cliente = c.rut " +
                     "LEFT JOIN impresion_documento d ON o.codigo = d.codigo " +
                     "LEFT JOIN pendon_publicitario p ON o.codigo = p.codigo " +
                     "LEFT JOIN tarjeta_presentacion t ON o.codigo = t.codigo " +
                     "WHERE o.codigo = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearOrden(rs));
                }
            } catch (ValidacionNegocioException e) {
                throw new SQLException("Error de integridad al mapear orden: " + e.getMessage(), e);
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean insertar(OrdenImpresion orden) throws SQLException {
        String sqlCliente = "INSERT INTO cliente (rut, nombre_completo, telefono, tipo_cliente) VALUES (?, ?, ?, ?) " +
                            "ON DUPLICATE KEY UPDATE nombre_completo = VALUES(nombre_completo), telefono = VALUES(telefono), tipo_cliente = VALUES(tipo_cliente)";
        String sqlOrden = "INSERT INTO orden_impresion (codigo, rut_cliente, tipo_orden, descripcion, cantidad_ejemplares, urgencia, estado, precio_total) " +
                          "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psCli = conn.prepareStatement(sqlCliente)) {
                Cliente c = orden.getCliente();
                psCli.setString(1, c.getRut());
                psCli.setString(2, c.getNombreCompleto());
                psCli.setString(3, c.getTelefono());
                psCli.setString(4, c.getTipoCliente());
                psCli.executeUpdate();
            }

            int filasOrden;
            try (PreparedStatement psOrd = conn.prepareStatement(sqlOrden)) {
                psOrd.setString(1, orden.getCodigo());
                psOrd.setString(2, orden.getCliente().getRut());
                psOrd.setString(3, orden.getTipoOrden());
                psOrd.setString(4, orden.getDescripcion());
                psOrd.setInt(5, orden.getCantidadEjemplares());
                psOrd.setString(6, orden.getUrgencia());
                psOrd.setString(7, orden.getEstado());
                psOrd.setDouble(8, orden.calcularPrecioTotal());
                filasOrden = psOrd.executeUpdate();
            }

            int filasSubtipo = insertarSubtipo(conn, orden);
            if (filasOrden > 0 && filasSubtipo > 0) {
                conn.commit();
                return true;
            }
            conn.rollback();
            return false;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                DatabaseConnection.closeConnection(conn);
            }
        }
    }

    private int insertarSubtipo(Connection conn, OrdenImpresion orden) throws SQLException {
        if (orden instanceof ImpresionDocumento doc) {
            String sql = "INSERT INTO impresion_documento (codigo, tamano_papel, tipo_impresion) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, doc.getCodigo());
                ps.setString(2, doc.getTamanoPapel());
                ps.setString(3, doc.getTipoImpresion());
                return ps.executeUpdate();
            }
        } else if (orden instanceof PendonPublicitario pen) {
            String sql = "INSERT INTO pendon_publicitario (codigo, ancho_cm, material_lona) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, pen.getCodigo());
                ps.setInt(2, pen.getAnchoCm());
                ps.setString(3, pen.getMaterialLona());
                return ps.executeUpdate();
            }
        } else if (orden instanceof TarjetaPresentacion tar) {
            String sql = "INSERT INTO tarjeta_presentacion (codigo, tipo_acabado, doble_cara) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, tar.getCodigo());
                ps.setString(2, tar.getTipoAcabado());
                ps.setBoolean(3, tar.isDobleCara());
                return ps.executeUpdate();
            }
        }
        return 0;
    }

    @Override
    public boolean actualizar(OrdenImpresion orden) throws SQLException {
        String sqlCliente = "UPDATE cliente SET nombre_completo = ?, telefono = ?, tipo_cliente = ? WHERE rut = ?";
        String sqlOrden = "UPDATE orden_impresion SET descripcion = ?, cantidad_ejemplares = ?, urgencia = ?, estado = ?, precio_total = ? WHERE codigo = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psCli = conn.prepareStatement(sqlCliente)) {
                Cliente c = orden.getCliente();
                psCli.setString(1, c.getNombreCompleto());
                psCli.setString(2, c.getTelefono());
                psCli.setString(3, c.getTipoCliente());
                psCli.setString(4, c.getRut());
                psCli.executeUpdate();
            }

            int filasOrden;
            try (PreparedStatement psOrd = conn.prepareStatement(sqlOrden)) {
                psOrd.setString(1, orden.getDescripcion());
                psOrd.setInt(2, orden.getCantidadEjemplares());
                psOrd.setString(3, orden.getUrgencia());
                psOrd.setString(4, orden.getEstado());
                psOrd.setDouble(5, orden.calcularPrecioTotal());
                psOrd.setString(6, orden.getCodigo());
                filasOrden = psOrd.executeUpdate();
            }

            int filasSub = actualizarSubtipo(conn, orden);
            if (filasOrden > 0 && filasSub > 0) {
                conn.commit();
                return true;
            }
            conn.rollback();
            return false;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                DatabaseConnection.closeConnection(conn);
            }
        }
    }

    private int actualizarSubtipo(Connection conn, OrdenImpresion orden) throws SQLException {
        if (orden instanceof ImpresionDocumento doc) {
            String sql = "UPDATE impresion_documento SET tamano_papel = ?, tipo_impresion = ? WHERE codigo = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, doc.getTamanoPapel());
                ps.setString(2, doc.getTipoImpresion());
                ps.setString(3, doc.getCodigo());
                return ps.executeUpdate();
            }
        } else if (orden instanceof PendonPublicitario pen) {
            String sql = "UPDATE pendon_publicitario SET ancho_cm = ?, material_lona = ? WHERE codigo = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, pen.getAnchoCm());
                ps.setString(2, pen.getMaterialLona());
                ps.setString(3, pen.getCodigo());
                return ps.executeUpdate();
            }
        } else if (orden instanceof TarjetaPresentacion tar) {
            String sql = "UPDATE tarjeta_presentacion SET tipo_acabado = ?, doble_cara = ? WHERE codigo = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, tar.getTipoAcabado());
                ps.setBoolean(2, tar.isDobleCara());
                ps.setString(3, tar.getCodigo());
                return ps.executeUpdate();
            }
        }
        return 0;
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM orden_impresion WHERE codigo = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Cliente> buscarClientePorRut(String rut) throws SQLException {
        String sql = "SELECT * FROM cliente WHERE rut = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Cliente(
                        rs.getString("rut"), rs.getString("nombre_completo"),
                        rs.getString("telefono"), rs.getString("tipo_cliente")
                    ));
                }
            } catch (ValidacionNegocioException e) {
                throw new SQLException(e.getMessage(), e);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Cliente> listarClientes() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT * FROM cliente ORDER BY nombre_completo ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                try {
                    clientes.add(new Cliente(
                        rs.getString("rut"), rs.getString("nombre_completo"),
                        rs.getString("telefono"), rs.getString("tipo_cliente")
                    ));
                } catch (ValidacionNegocioException ignored) {}
            }
        }
        return clientes;
    }

    private OrdenImpresion mapearOrden(ResultSet rs) throws SQLException, ValidacionNegocioException {
        Cliente cliente = new Cliente(
            rs.getString("rut_cliente"),
            rs.getString("nombre_completo"),
            rs.getString("telefono"),
            rs.getString("tipo_cliente")
        );
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_orden");
        String desc = rs.getString("descripcion");
        int cant = rs.getInt("cantidad_ejemplares");
        String urg = rs.getString("urgencia");
        String est = rs.getString("estado");

        return switch (tipo) {
            case "ImpresionDocumento" -> new ImpresionDocumento(
                codigo, desc, cant, urg, est, cliente,
                rs.getString("tamano_papel"), rs.getString("tipo_impresion")
            );
            case "PendonPublicitario" -> new PendonPublicitario(
                codigo, desc, cant, urg, est, cliente,
                rs.getInt("ancho_cm"), rs.getString("material_lona")
            );
            case "TarjetaPresentacion" -> new TarjetaPresentacion(
                codigo, desc, cant, urg, est, cliente,
                rs.getString("tipo_acabado"), rs.getBoolean("doble_cara")
            );
            default -> throw new ValidacionNegocioException("Tipo de orden desconocido en BD: " + tipo);
        };
    }
}
