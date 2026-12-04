package pe.edu.utp.reciclaje.patrones.reporte;
import java.sql.SQLException;
import pe.edu.utp.reciclaje.modelo.RBGestion.Reporte;
/** Proxy virtual: carga datos al solicitarlos; reutiliza hasta invalidación explícita. */
public final class RBReporteProxy implements RBFuenteReporte {
    private final RBFuenteReporte origen; private Reporte cache;
    public RBReporteProxy(RBFuenteReporte origen){this.origen=origen;}
    @Override public Reporte obtener() throws SQLException {if(cache==null)cache=origen.obtener();return cache;}
    public void invalidar(){cache=null;}
}
