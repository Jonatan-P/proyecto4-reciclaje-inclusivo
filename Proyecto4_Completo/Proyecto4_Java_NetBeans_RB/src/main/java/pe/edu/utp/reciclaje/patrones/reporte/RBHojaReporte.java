package pe.edu.utp.reciclaje.patrones.reporte;
import java.math.BigDecimal;
public record RBHojaReporte(long cantidad,BigDecimal kg) implements RBComponenteReporte {}
