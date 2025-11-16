package conexion;

import java.math.BigDecimal;

public class Empleado {
    private int id;
    private String nombre;
    private BigDecimal salario;
    private String departamento;
    private boolean activo;

    public Empleado() {}

    public Empleado(int id, String nombre, BigDecimal salario, String departamento, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.salario = salario;
        this.departamento = departamento;
        this.activo = activo;
    }

    public Empleado(String nombre, BigDecimal salario, String departamento, boolean activo) {
        this.nombre = nombre;
        this.salario = salario;
        this.departamento = departamento;
        this.activo = activo;
    }

    // getters y setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getSalario() { return salario; }
    public void setSalario(BigDecimal salario) { this.salario = salario; }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return "Empleado{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", salario=" + salario +
                ", departamento='" + departamento + '\'' +
                ", activo=" + activo +
                '}';
    }
}
