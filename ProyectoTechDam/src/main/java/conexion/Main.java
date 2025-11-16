package conexion;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        EmpleadoDAO empleadoDAO = new EmpleadoDAO();
        ProyectoDAO proyectoDAO = new ProyectoDAO();
        AsignacionDAO asignacionDAO = new AsignacionDAO();
        ProcedimientosService procService = new ProcedimientosService();
        TransaccionesService transService = new TransaccionesService();

        System.out.println("=== DEMO TechDAM ===");

        // 1) Mostrar empleados iniciales
        System.out.println("\n-- Empleados iniciales --");
        empleadoDAO.obtenerTodos().forEach(System.out::println);

        // 2) Crear un empleado nuevo (ejemplo)
        Empleado nuevo = new Empleado("Nuevo Empleado", new BigDecimal("1600.00"), "Infra", true);
        int nuevoId = empleadoDAO.crear(nuevo);
        System.out.println("Empleado creado con id = " + nuevoId);

        // 3) Crear un proyecto nuevo (ejemplo)
        Proyecto p = new Proyecto("Proyecto Nuevo", new BigDecimal("7000.00"));
        int nuevoProyectoId = proyectoDAO.crear(p);
        System.out.println("Proyecto creado con id = " + nuevoProyectoId);

        // 4) Invocar procedimiento: asignar empleado a proyecto
        procService.asignarEmpleadoAProyecto(nuevoId, nuevoProyectoId);

        // 5) Invocar procedimiento: actualizar salarios departamento "Desarrollo" en 5%
        int actualizados = procService.actualizarSalariosDepartamento("Desarrollo", 5.0);
        System.out.println("Empleados actualizados en desarrollo: " + actualizados);

        // 6) Transacción: transferir presupuesto (proyecto 1 -> proyecto 2)
        boolean ok = transService.transferirPresupuesto(1, 2, new BigDecimal("500.00"));
        System.out.println("transferirPresupuesto result: " + ok);

        // 7) Transacción con savepoints: asignar múltiples empleados al proyecto 1
        List<Integer> empleadosParaAsignar = Arrays.asList(1, 2, 999 /*id que falla*/, 3);
        transService.asignarEmpleadosConSavepoint(1, empleadosParaAsignar);

        // 8) Mostrar estado final
        System.out.println("\n-- Estado final Empleados --");
        empleadoDAO.obtenerTodos().forEach(System.out::println);

        System.out.println("\n-- Estado final Proyectos --");
        proyectoDAO.obtenerTodos().forEach(System.out::println);

        System.out.println("\n-- Asignaciones del proyecto 1 --");
        asignacionDAO.obtenerPorProyecto(1).forEach(System.out::println);

        System.out.println("\nDemo finalizado.");
    }
}
