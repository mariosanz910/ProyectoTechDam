package conexion;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProyectoDAO {

    public int crear(Proyecto p) throws SQLException {
        String sql = "INSERT INTO proyectos (nombre, presupuesto) VALUES (?, ?)";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNombre());
            ps.setBigDecimal(2, p.getPresupuesto());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
                return -1;
            }
        }
    }

    public List<Proyecto> obtenerTodos() throws SQLException {
        String sql = "SELECT id, nombre, presupuesto FROM proyectos";
        List<Proyecto> lista = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Proyecto p = new Proyecto(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getBigDecimal("presupuesto")
                );
                lista.add(p);
            }
        }
        return lista;
    }

    public Optional<Proyecto> obtenerPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, presupuesto FROM proyectos WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Proyecto p = new Proyecto(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getBigDecimal("presupuesto")
                    );
                    return Optional.of(p);
                }
            }
        }
        return Optional.empty();
    }

    public boolean actualizar(Proyecto p) throws SQLException {
        String sql = "UPDATE proyectos SET nombre = ?, presupuesto = ? WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setBigDecimal(2, p.getPresupuesto());
            ps.setInt(3, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM proyectos WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Métodos para transacciones (usando conexión externa)
    public void restarPresupuesto(Connection con, int proyectoId, BigDecimal monto) throws SQLException {
        String sql = "UPDATE proyectos SET presupuesto = presupuesto - ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, monto);
            ps.setInt(2, proyectoId);
            ps.executeUpdate();
        }
    }

    public void sumarPresupuesto(Connection con, int proyectoId, BigDecimal monto) throws SQLException {
        String sql = "UPDATE proyectos SET presupuesto = presupuesto + ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, monto);
            ps.setInt(2, proyectoId);
            ps.executeUpdate();
        }
    }
}
