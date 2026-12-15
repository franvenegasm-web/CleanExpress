package cl.cleanexpress.dao;

import cl.cleanexpress.database.DatabaseConnection;
import cl.cleanexpress.model.*;
import cl.cleanexpress.model.enums.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenLavadoDAO {

    public void registrar(OrdenLavado orden) throws SQLException {

        if (contarOrdenesActivasPorCliente(orden.getCliente().getRut()) >= 5) {
            throw new IllegalStateException("El cliente ya alcanzó el máximo de 5 órdenes activas.");
        }

        String tipoServicio = obtenerTipoServicio(orden);
        int activasTipo = contarOrdenesActivasPorTipo(tipoServicio);
        int limite = switch (tipoServicio) {
            case "COMUN" -> 15;
            case "SECO" -> 8;
            case "VOLUMEN" -> 6;
            default -> 0;
        };
        if (activasTipo >= limite) {
            throw new IllegalStateException("Cupo lleno para " + tipoServicio + " (máximo " + limite + " órdenes no entregadas).");
        }

        String sql = """
            INSERT INTO orden_lavado (
                codigo_orden, rut_cliente, fecha_ingreso, peso_kg, nivel_suciedad, estado,
                tipo_servicio, costo_total, tipo_secado, incluye_doblado,
                tipo_prenda, cantidad_piezas, tipo_articulo, tamano
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, orden.getCodigo());
            stmt.setString(2, orden.getCliente().getRut());
            stmt.setDate(3, Date.valueOf(orden.getFechaIngreso()));
            stmt.setDouble(4, orden.getPesoKg());
            stmt.setString(5, orden.getNivelSuciedad().name());
            stmt.setString(6, orden.getEstado().name());
            stmt.setString(7, tipoServicio);
            stmt.setInt(8, orden.calcularCostoTotal());

            // Inicializar específicos en NULL
            stmt.setNull(9, Types.VARCHAR);
            stmt.setNull(10, Types.BOOLEAN);
            stmt.setNull(11, Types.VARCHAR);
            stmt.setNull(12, Types.INTEGER);
            stmt.setNull(13, Types.VARCHAR);
            stmt.setNull(14, Types.VARCHAR);

            if (orden instanceof LavadoComun lc) {
                stmt.setString(9, lc.getTipoSecado().name());
                stmt.setBoolean(10, lc.isIncluyeDoblado());
            } else if (orden instanceof LavadoSeco ls) {
                stmt.setString(11, ls.getTipoPrenda().name());
                stmt.setInt(12, ls.getCantidadPiezas());
            } else if (orden instanceof LavadoVolumen lv) {
                stmt.setString(13, lv.getTipoArticulo().name());
                stmt.setString(14, lv.getTamano().name());
            }

            stmt.executeUpdate();
        }
    }

    public List<OrdenLavado> listarTodas() throws SQLException {
        List<OrdenLavado> lista = new ArrayList<>();
        String sql = """
            SELECT o.*, c.nombre_completo, c.telefono, c.direccion
            FROM orden_lavado o
            JOIN cliente c ON o.rut_cliente = c.rut
            ORDER BY o.codigo_orden ASC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut_cliente"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("direccion")
                );

                String codigo = rs.getString("codigo_orden");
                var fecha = rs.getDate("fecha_ingreso").toLocalDate();
                double peso = rs.getDouble("peso_kg");
                NivelSuciedad suciedad = NivelSuciedad.valueOf(rs.getString("nivel_suciedad"));
                EstadoOrden estado = EstadoOrden.valueOf(rs.getString("estado"));
                String tipo = rs.getString("tipo_servicio");

                OrdenLavado orden = switch (tipo) {
                    case "COMUN" -> new LavadoComun(
                            codigo, fecha, peso, suciedad, cliente,
                            TipoSecado.valueOf(rs.getString("tipo_secado")),
                            rs.getBoolean("incluye_doblado")
                    );
                    case "SECO" -> new LavadoSeco(
                            codigo, fecha, peso, suciedad, cliente,
                            TipoPrenda.valueOf(rs.getString("tipo_prenda")),
                            rs.getInt("cantidad_piezas")
                    );
                    case "VOLUMEN" -> new LavadoVolumen(
                            codigo, fecha, peso, suciedad, cliente,
                            TipoArticulo.valueOf(rs.getString("tipo_articulo")),
                            Tamano.valueOf(rs.getString("tamano"))
                    );
                    default -> throw new IllegalStateException("Tipo desconocido: " + tipo);
                };

                orden.setEstado(estado);
                lista.add(orden);
            }
        }
        return lista;
    }

    public void actualizarEstado(String codigoOrden, EstadoOrden nuevoEstado) throws SQLException {
        String sql = "UPDATE orden_lavado SET estado = ? WHERE codigo_orden = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nuevoEstado.name());
            stmt.setString(2, codigoOrden);
            stmt.executeUpdate();
        }
    }

    public void actualizar(OrdenLavado orden) throws SQLException {
        String tipoServicio = obtenerTipoServicio(orden);
        String sql = """
            UPDATE orden_lavado SET
                rut_cliente = ?, fecha_ingreso = ?, peso_kg = ?, nivel_suciedad = ?,
                tipo_servicio = ?, costo_total = ?, tipo_secado = ?, incluye_doblado = ?,
                tipo_prenda = ?, cantidad_piezas = ?, tipo_articulo = ?, tamano = ?
            WHERE codigo_orden = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, orden.getCliente().getRut());
            stmt.setDate(2, Date.valueOf(orden.getFechaIngreso()));
            stmt.setDouble(3, orden.getPesoKg());
            stmt.setString(4, orden.getNivelSuciedad().name());
            stmt.setString(5, tipoServicio);
            stmt.setInt(6, orden.calcularCostoTotal());

            // Limpiar campos específicos antes de asignar los de la subclase actual
            stmt.setNull(7, Types.VARCHAR);
            stmt.setNull(8, Types.BOOLEAN);
            stmt.setNull(9, Types.VARCHAR);
            stmt.setNull(10, Types.INTEGER);
            stmt.setNull(11, Types.VARCHAR);
            stmt.setNull(12, Types.VARCHAR);

            if (orden instanceof LavadoComun lc) {
                stmt.setString(7, lc.getTipoSecado().name());
                stmt.setBoolean(8, lc.isIncluyeDoblado());
            } else if (orden instanceof LavadoSeco ls) {
                stmt.setString(9, ls.getTipoPrenda().name());
                stmt.setInt(10, ls.getCantidadPiezas());
            } else if (orden instanceof LavadoVolumen lv) {
                stmt.setString(11, lv.getTipoArticulo().name());
                stmt.setString(12, lv.getTamano().name());
            }

            stmt.setString(13, orden.getCodigo());
            stmt.executeUpdate();
        }
    }

    public void eliminar(String codigoOrden) throws SQLException {
        String sql = "DELETE FROM orden_lavado WHERE codigo_orden = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codigoOrden);
            stmt.executeUpdate();
        }
    }

    public String generarSiguienteCodigo() throws SQLException {
        String sql = "SELECT MAX(codigo_orden) FROM orden_lavado";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next() && rs.getString(1) != null) {
                String ultimo = rs.getString(1); // Ej: "ORD-0145"
                int numero = Integer.parseInt(ultimo.substring(4)) + 1;
                return String.format("ORD-%04d", numero);
            }
        }
        return "ORD-0001";
    }

    public int contarOrdenesActivasPorCliente(String rut) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orden_lavado WHERE rut_cliente = ? AND estado != 'ENTREGADO'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int contarOrdenesActivasPorTipo(String tipoServicio) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orden_lavado WHERE tipo_servicio = ? AND estado != 'ENTREGADO'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tipoServicio);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private String obtenerTipoServicio(OrdenLavado orden) {
        if (orden instanceof LavadoComun) return "COMUN";
        if (orden instanceof LavadoSeco) return "SECO";
        if (orden instanceof LavadoVolumen) return "VOLUMEN";
        throw new IllegalArgumentException("Subclase de OrdenLavado no soportada.");
    }
}
