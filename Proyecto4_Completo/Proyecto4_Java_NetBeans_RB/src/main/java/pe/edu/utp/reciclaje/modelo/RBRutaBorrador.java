package pe.edu.utp.reciclaje.modelo;
import java.time.LocalDate;
/** Prototype: duplica datos de planificación, no la identidad de una ruta persistida. */
public record RBRutaBorrador(String descripcion, LocalDate fecha) {
    public RBRutaBorrador copiar(){ return new RBRutaBorrador(descripcion, fecha); }
}
