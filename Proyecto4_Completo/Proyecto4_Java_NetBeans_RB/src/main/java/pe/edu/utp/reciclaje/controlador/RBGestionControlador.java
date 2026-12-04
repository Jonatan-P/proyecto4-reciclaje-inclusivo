package pe.edu.utp.reciclaje.controlador;
import java.math.BigDecimal;
import java.util.List;
import java.sql.SQLException;
import pe.edu.utp.reciclaje.dao.RBPostgresGestionDAO;
import pe.edu.utp.reciclaje.modelo.RBGestion.*;
import pe.edu.utp.reciclaje.modelo.RBRutaBorrador;
import pe.edu.utp.reciclaje.patrones.command.RBComando;
import pe.edu.utp.reciclaje.servicio.RBGestionFacade;

/** Controlador GRASP de módulos complementarios; reutiliza el contrato Command. */
public final class RBGestionControlador {
    private final RBGestionFacade f=new RBGestionFacade(new RBPostgresGestionDAO());
    private void ejecutar(RBComando c) throws Exception{c.ejecutar();}
    public void suscribir(Runnable o){f.suscribir(o);}
    public List<Solicitud> solicitudes() throws SQLException{return f.solicitudes();}
    public List<RecicladorOpcion> recicladores() throws SQLException{return f.recicladoresActivos();}
    public void solicitar(String d,String n,String a,String di,String m,BigDecimal kg) throws Exception{ejecutar(()->f.solicitar(d,n,a,di,m,kg));}
    public void asignar(int s,int r)throws Exception{ejecutar(()->f.asignar(s,r));}
    public void cancelar(int s)throws Exception{ejecutar(()->f.cancelar(s));}
    public List<Ruta> rutas()throws SQLException{return f.rutas();}
    public void planificar(int s,RBRutaBorrador b)throws Exception{ejecutar(()->f.planificar(s,b));}
    public void iniciar(int r)throws Exception{ejecutar(()->f.iniciar(r));}
    public void completar(int r,BigDecimal kg)throws Exception{ejecutar(()->f.completar(r,kg));}
    public int puntos(BigDecimal kg){return f.estimarPuntos(kg);}
    public List<Saldo> saldos()throws SQLException{return f.saldos();}
    public List<Movimiento> movimientos(String dni)throws SQLException{return f.movimientos(dni);}
    public void canjear(String dni,int p)throws Exception{ejecutar(()->f.canjear(dni,p));}
    public Reporte reporte(boolean actualizar)throws SQLException{return f.reporte(actualizar);}
}
