package conexion;

import java.math.BigDecimal;
import java.sql.*;

public class ProcedimientosService {

    // Invoca el procedimiento asignar_empleado_a_proyecto
    public void asignarEmpleadoAProyecto(int empleadoId, int proyectoId) {
        String sql = "{CALL asignar_empleado_a_proyecto(?, ?)}";
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, empleadoId);
            cs.setInt(2, proyectoId);
            cs.execute();
            System.out.println("Procedimiento asignar_empleado_a_proyecto ejecutado.");
        } catch (SQLException e) {
            System.err.println("Error en asignarEmpleadoAProyecto: " + e.getMessage());
        }
    }

    // Invoca el procedimiento actualizar_salario_departamento con OUT
    public int actualizarSalariosDepartamento(String departamento, double porcentaje) {
        String sql = "{CALL actualizar_salario_departamento(?, ?, ?)}";
        try (Connection con = DatabaseConfig.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, departamento);
            cs.setBigDecimal(2, BigDecimal.valueOf(porcentaje));
            cs.registerOutParameter(3, Types.INTEGER);
            cs.execute();
            int actualizados = cs.getInt(3);
            System.out.println("Procedimiento actualizar_salario_departamento ejecutado. Actualizados: " + actualizados);
            return actualizados;
        } catch (SQLException e) {
            System.err.println("Error en actualizarSalariosDepartamento: " + e.getMessage());
            return -1;
        }
    }
}
