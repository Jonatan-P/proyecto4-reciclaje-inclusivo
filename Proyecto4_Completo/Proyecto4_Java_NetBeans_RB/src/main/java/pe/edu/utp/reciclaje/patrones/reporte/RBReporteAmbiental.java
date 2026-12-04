package pe.edu.utp.reciclaje.patrones.reporte;
import pe.edu.utp.reciclaje.modelo.RBGestion.*;
/** Bridge: separa el cálculo del reporte de su presentación (texto o CSV). */
public final class RBReporteAmbiental {
    private final RBFormatoReporte formato;
    public RBReporteAmbiental(RBFormatoReporte formato){this.formato=formato;}
    public static RBComponenteReporte total(Reporte datos){
        return new RBGrupoReporte(datos.materiales().stream().<RBComponenteReporte>map(g->new RBHojaReporte(g.cantidad(),g.kg())).toList());
    }
    public String generar(Reporte datos){ return formato.representar(datos,total(datos)); }
}
