package pe.edu.utp.reciclaje.patrones.reporte;
import java.math.BigDecimal;
/** Composite: representa de forma uniforme una hoja y un conjunto de totales. */
public interface RBComponenteReporte { long cantidad(); BigDecimal kg(); }
