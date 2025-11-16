package conexion;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Savepoint;
import java.sql.SQLException;
import java.util.List;

public class TransaccionesService {

    private final ProyectoDAO proyectoDAO = new ProyectoDAO();
    private final AsignacionDAO asignacionDAO = new AsignacionDAO();

    // Opción A: transferir presupuesto entre proyectos (commit/rollback)
    public boolean transferirPresupuesto(int proyectoOrigenId, int proyectoDestinoId, BigDecimal monto) {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            proyectoDAO.restarPresupuesto(conn, proyectoOrigenId, monto);
            proyectoDAO.sumarPresupuesto(conn, proyectoDestinoId, monto);

            conn.commit();
            System.out.println("transferirPresupuesto: commit realizado.");
            return true;
        } catch (SQLException e) {
            System.err.println("transferirPresupuesto: error -> " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); System.out.println("transferirPresupuesto: rollback ejecutado."); } catch (SQLException ex) {}
            }
            return false;
        } finally {
            DatabaseConfig.closeConnection(conn);
        }
    }

    // Opción B: asignación múltiple con savepoints
    public void asignarEmpleadosConSavepoint(int proyectoId, List<Integer> empleadoIds) {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            for (int empId : empleadoIds) {
                Savepoint sp = conn.setSavepoint("SP_" + empId);
                try {
                    asignacionDAO.crear(conn, empId, proyectoId);
                    System.out.println("Asignado empleado " + empId);
                } catch (SQLException e) {
                    System.err.println("Fallo al asignar empleado " + empId + ", rollback a savepoint.");
                    conn.rollback(sp);
                    // continuar con siguientes empleados
                }
            }

            conn.commit();
            System.out.println("asignarEmpleadosConSavepoint: commit realizado.");
        } catch (SQLException e) {
            System.err.println("asignarEmpleadosConSavepoint: error general -> " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
        } finally {
            DatabaseConfig.closeConnection(conn);
        }
    }
}
