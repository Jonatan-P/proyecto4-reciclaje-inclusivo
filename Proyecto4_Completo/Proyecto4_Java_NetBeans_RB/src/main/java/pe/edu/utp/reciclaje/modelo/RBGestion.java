package pe.edu.utp.reciclaje.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Objetos de datos de los cuatro módulos complementarios. */
public final class RBGestion {
    private RBGestion() {}
    public record Solicitud(int id, String dni, String ciudadano, String direccion, String distrito,
            String material, BigDecimal kg, String estado, Integer reciclador) {}
    public record Ruta(int id, int solicitud, String descripcion, LocalDate fecha,
            String estado, BigDecimal kg, String direccion, Integer reciclador) {}
    public record RecicladorOpcion(int id, String nombre) {
        @Override public String toString(){ return id + " - " + nombre; }
    }
    public record Saldo(String dni, String nombre, long puntos) {}
    public record Movimiento(String dni, String concepto, int puntos, String fecha) {}
    public record Grupo(String nombre, long cantidad, BigDecimal kg) {}
    public record Reporte(long solicitudes, long pendientes, long asignadas, long completadas, long canceladas,
            List<Grupo> materiales, List<Grupo> distritos) {}
}
