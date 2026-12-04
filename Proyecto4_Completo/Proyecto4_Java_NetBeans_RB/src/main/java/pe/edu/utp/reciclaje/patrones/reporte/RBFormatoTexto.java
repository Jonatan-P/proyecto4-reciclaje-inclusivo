package pe.edu.utp.reciclaje.patrones.reporte;
import pe.edu.utp.reciclaje.modelo.RBGestion.Reporte;
public final class RBFormatoTexto implements RBFormatoReporte {
    @Override public String representar(Reporte d,RBComponenteReporte t){
        return "Solicitudes: "+d.solicitudes()+"  |  Pendientes: "+d.pendientes()+"  |  Asignadas: "+d.asignadas()
                +"  |  Completadas: "+d.completadas()+"  |  Canceladas: "+d.canceladas()
                +"\nRecolecciones completadas: "+t.cantidad()+"  |  Kg recuperados: "+t.kg().toPlainString();
    }
}
