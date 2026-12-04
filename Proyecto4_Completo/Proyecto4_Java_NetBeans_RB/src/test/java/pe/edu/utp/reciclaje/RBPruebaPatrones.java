package pe.edu.utp.reciclaje;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import pe.edu.utp.reciclaje.dao.RBGestionDAO;
import pe.edu.utp.reciclaje.modelo.RBGestion.*;
import pe.edu.utp.reciclaje.modelo.RBRutaBorrador;
import pe.edu.utp.reciclaje.patrones.incentivo.*;
import pe.edu.utp.reciclaje.patrones.reporte.*;
import pe.edu.utp.reciclaje.servicio.RBGestionFacade;
/** Pruebas sin servidor: ejecutar main con el classpath de src/main y src/test. */
public final class RBPruebaPatrones {
    private static void check(boolean b,String etiqueta){if(!b)throw new AssertionError(etiqueta);System.out.println("OK: "+etiqueta);}
    public static void main(String[] args)throws Exception{
        RBReglaPuntos regla=new RBBonoVolumen(new RBPuntosBase());
        check(regla.calcular(new BigDecimal("5.5"))==55,"5.5 kg = 55 puntos");
        check(regla.calcular(new BigDecimal("10"))==120,"10 kg = 120 puntos");
        check(regla.calcular(new BigDecimal("0.01"))==1,"mínimo 1 punto");
        RBRutaBorrador b=new RBRutaBorrador("Ruta de prueba",LocalDate.of(2026,12,1));
        check(b.copiar()!=b&&b.copiar().equals(b),"Prototype copia un borrador");
        Reporte datos=new Reporte(3,1,0,2,0,List.of(new Grupo("Papel/cartón",1,new BigDecimal("10")),new Grupo("Vidrio",1,new BigDecimal("2.5"))),List.of(new Grupo("Distrito ficticio",2,new BigDecimal("12.5"))));
        check(RBReporteAmbiental.total(datos).kg().compareTo(new BigDecimal("12.5"))==0,"Composite suma 12.5 kg");
        check(new RBReporteAmbiental(new RBFormatoTexto()).generar(datos).contains("12.5"),"Bridge texto");
        check(new RBReporteAmbiental(new RBFormatoCsv()).generar(datos).contains("Material;\"Vidrio\";1;2.5"),"Bridge CSV");
        AtomicInteger consultas=new AtomicInteger(), cambios=new AtomicInteger(), completados=new AtomicInteger();
        RBGestionDAO dao=(RBGestionDAO)java.lang.reflect.Proxy.newProxyInstance(RBGestionDAO.class.getClassLoader(),new Class<?>[]{RBGestionDAO.class},(o,m,a)->{
            switch(m.getName()){
                case "reporte": consultas.incrementAndGet();return datos;
                case "completar": check((Integer)a[2]==120,"Facade envía puntos calculados");completados.incrementAndGet();return null;
                default: throw new UnsupportedOperationException(m.getName());
            }
        });
        RBGestionFacade facade=new RBGestionFacade(dao);facade.suscribir(cambios::incrementAndGet);
        facade.reporte(false);facade.reporte(false);check(consultas.get()==1,"Proxy reutiliza lectura");
        facade.completar(1,new BigDecimal("10"));check(completados.get()==1&&cambios.get()==1,"Observer notifica cambio exitoso");
        facade.reporte(false);check(consultas.get()==2,"Proxy se invalida tras cambio");
        try{facade.completar(1,new BigDecimal("-1"));throw new AssertionError("peso inválido");}
        catch(IllegalArgumentException expected){check(completados.get()==1,"validación impide persistir peso negativo");}
        System.out.println("Pruebas de lógica finalizadas. Integración PostgreSQL pendiente.");
    }
}
