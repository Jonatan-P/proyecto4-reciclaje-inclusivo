package pe.edu.utp.reciclaje.patrones.reporte;
import java.sql.SQLException;
import pe.edu.utp.reciclaje.modelo.RBGestion.Reporte;
@FunctionalInterface public interface RBFuenteReporte { Reporte obtener() throws SQLException; }
