package conexion;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmpleadoDAO {

    // crear - devuelve id generado
    public int crear(Empleado e) throws SQLException {
        String sql = "INSERT INTO empleados (nombre, salario, departamento, activo) VALUES (?, ?, ?, ?)";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getNombre());
            ps.setBigDecimal(2, e.getSalario());
            ps.setString(3, e.getDepartamento());
            ps.setBoolean(4, e.isActivo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
                return -1;
            }
        }
    }

    // obtenerTodos
    public List<Empleado> obtenerTodos() throws SQLException {
        String sql = "SELECT id, nombre, salario, departamento, activo FROM empleados";
        List<Empleado> lista = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Empleado e = new Empleado(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getBigDecimal("salario"),
                        rs.getString("departamento"),
                        rs.getBoolean("activo")
                );
                lista.add(e);
            }
        }
        return lista;
    }

    // obtenerPorId
    public Optional<Empleado> obtenerPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, salario, departamento, activo FROM empleados WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Empleado e = new Empleado(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getBigDecimal("salario"),
                            rs.getString("departamento"),
                            rs.getBoolean("activo")
                    );
                    return Optional.of(e);
                }
            }
        }
        return Optional.empty();
    }

    // actualizar
    public boolean actualizar(Empleado e) throws SQLException {
        String sql = "UPDATE empleados SET nombre = ?, salario = ?, departamento = ?, activo = ? WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setBigDecimal(2, e.getSalario());
            ps.setString(3, e.getDepartamento());
            ps.setBoolean(4, e.isActivo());
            ps.setInt(5, e.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // eliminar
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM empleados WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // versión usada en transacciones: actualizar salario con conexión externa
    public void incrementarSalario(Connection con, int idEmpleado, BigDecimal monto) throws SQLException {
        String sql = "UPDATE empleados SET salario = salario + ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, monto);
            ps.setInt(2, idEmpleado);
            ps.executeUpdate();
        }
    }
}
