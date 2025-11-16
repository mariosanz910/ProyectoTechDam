package conexion;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AsignacionDAO {

    public int crear(Asignacion a) throws SQLException {
        String sql = "INSERT INTO asignaciones (empleado_id, proyecto_id, fecha_asignacion) VALUES (?, ?, ?)";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getEmpleadoId());
            ps.setInt(2, a.getProyectoId());
            ps.setDate(3, Date.valueOf(a.getFechaAsignacion()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
                return -1;
            }
        }
    }

    public List<Asignacion> obtenerPorProyecto(int proyectoId) throws SQLException {
        String sql = "SELECT id, empleado_id, proyecto_id, fecha_asignacion FROM asignaciones WHERE proyecto_id = ?";
        List<Asignacion> lista = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, proyectoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Asignacion a = new Asignacion(
                            rs.getInt("id"),
                            rs.getInt("empleado_id"),
                            rs.getInt("proyecto_id"),
                            rs.getDate("fecha_asignacion").toLocalDate()
                    );
                    lista.add(a);
                }
            }
        }
        return lista;
    }

    // crear con conexión externa (para transacciones con savepoint)
    public void crear(Connection con, int empleadoId, int proyectoId) throws SQLException {
        String sql = "INSERT INTO asignaciones (empleado_id, proyecto_id, fecha_asignacion) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, empleadoId);
            ps.setInt(2, proyectoId);
            ps.setDate(3, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
        }
    }
}
