package cl.cleanexpress.dao;

import cl.cleanexpress.database.DatabaseConnection;
import cl.cleanexpress.model.Cliente;

import java.sql.*;

public class ClienteDAO {

    public Cliente buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono, direccion FROM cliente WHERE rut = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono"),
                            rs.getString("direccion")
                    );
                }
            }
        }
        return null;
    }

    public void guardarOActualizar(Cliente cliente) throws SQLException {
        String sql = """
            INSERT INTO cliente (rut, nombre_completo, telefono, direccion)
            VALUES (?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE nombre_completo = VALUES(nombre_completo),
                                    telefono = VALUES(telefono),
                                    direccion = VALUES(direccion)
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cliente.getRut());
            stmt.setString(2, cliente.getNombreCompleto());
            stmt.setString(3, cliente.getTelefono());
            if (cliente.getDireccion() != null) {
                stmt.setString(4, cliente.getDireccion());
            } else {
                stmt.setNull(4, Types.VARCHAR);
            }
            stmt.executeUpdate();
        }
    }
}
