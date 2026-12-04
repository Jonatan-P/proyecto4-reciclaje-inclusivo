package pe.edu.utp.reciclaje.servicio;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import pe.edu.utp.reciclaje.dao.RBGestionDAO;
import pe.edu.utp.reciclaje.modelo.RBGestion.*;
import pe.edu.utp.reciclaje.modelo.RBRutaBorrador;
import pe.edu.utp.reciclaje.patrones.incentivo.*;
import pe.edu.utp.reciclaje.patrones.observer.RBCambios;
import pe.edu.utp.reciclaje.patrones.reporte.*;

public final class RBGestionFacade {
    public static final List<String> MATERIALES=List.of("Papel/cartón","Plástico","Vidrio","Metal","Otros");
    private final RBGestionDAO dao;
    private final RBReglaPuntos puntos=new RBBonoVolumen(new RBPuntosBase());
    private final RBCambios cambios=new RBCambios();
    private final RBReporteProxy reportes;
    public RBGestionFacade(RBGestionDAO dao){
        this.dao=dao;reportes=new RBReporteProxy(dao::reporte);cambios.suscribir(reportes::invalidar);
    }
    public void suscribir(Runnable o){ cambios.suscribir(o); }
    private void cambio(){ cambios.notificar(); }
    private static void texto(String s,int max,String nombre){if(s==null||s.isBlank()||s.length()>max)throw new IllegalArgumentException(nombre+": complete hasta "+max+" caracteres");}
    private static void dni(String s){ if(s==null||!s.matches("[0-9]{8}"))throw new IllegalArgumentException("DNI: escriba 8 dígitos"); }
    private static void peso(BigDecimal kg){if(kg==null||kg.signum()<=0||kg.compareTo(new BigDecimal("10000"))>0||kg.stripTrailingZeros().scale()>2)throw new IllegalArgumentException("Ingrese un peso mayor a 0 y hasta 10000 kg, máximo 2 decimales");}
    private static void id(int id){if(id<=0)throw new IllegalArgumentException("Seleccione un registro válido");}
    public List<Solicitud> solicitudes() throws SQLException {return dao.solicitudes();}
    public List<RecicladorOpcion> recicladoresActivos() throws SQLException {return dao.recicladoresActivos();}
    public void solicitar(String dni,String nombre,String dir,String distrito,String material,BigDecimal kg) throws SQLException {
        dni(dni);texto(nombre,120,"Nombre");texto(dir,180,"Dirección");texto(distrito,80,"Distrito");peso(kg);
        if(!MATERIALES.contains(material))throw new IllegalArgumentException("Seleccione un material");
        dao.solicitar(dni,nombre,dir,distrito,material,kg);cambio();
    }
    public void asignar(int s,int r) throws SQLException {id(s);id(r);dao.asignar(s,r);cambio();}
    public void cancelar(int s) throws SQLException {id(s);dao.cancelar(s);cambio();}
    public List<Ruta> rutas() throws SQLException {return dao.rutas();}
    public void planificar(int s,RBRutaBorrador b) throws SQLException {
        id(s);texto(b.descripcion(),240,"Descripción");if(b.fecha()==null)throw new IllegalArgumentException("Ingrese una fecha");
        dao.planificar(s,b.descripcion(),b.fecha());cambio();
    }
    public void iniciar(int r) throws SQLException {id(r);dao.iniciar(r);cambio();}
    public int estimarPuntos(BigDecimal kg){peso(kg);return puntos.calcular(kg);}
    public void completar(int r,BigDecimal kg) throws SQLException {id(r);dao.completar(r,kg,estimarPuntos(kg));cambio();}
    public List<Saldo> saldos() throws SQLException {return dao.saldos();}
    public List<Movimiento> movimientos(String dni) throws SQLException {if(!dni.isEmpty())dni(dni);return dao.movimientos(dni);}
    public void canjear(String dni,int p) throws SQLException {dni(dni);if(p<=0)throw new IllegalArgumentException("Ingrese puntos positivos");dao.canjear(dni,p);cambio();}
    public Reporte reporte(boolean actualizar) throws SQLException {if(actualizar)reportes.invalidar();return reportes.obtener();}
}
