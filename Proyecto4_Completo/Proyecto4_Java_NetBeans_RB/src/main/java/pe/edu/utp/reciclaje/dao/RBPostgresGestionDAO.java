package pe.edu.utp.reciclaje.dao;

import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import pe.edu.utp.reciclaje.config.RBConexion;
import pe.edu.utp.reciclaje.modelo.RBGestion.*;

public final class RBPostgresGestionDAO implements RBGestionDAO {
    @FunctionalInterface private interface Mapper<T>{ T map(ResultSet rs) throws SQLException; }
    private void bind(PreparedStatement p,Object... args) throws SQLException {
        for(int i=0;i<args.length;i++) p.setObject(i+1,args[i]);
    }
    private <T> List<T> consultar(String sql,Mapper<T> mapper,Object... args) throws SQLException {
        try(Connection c=RBConexion.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement(sql)){
            bind(p,args);
            try(ResultSet rs=p.executeQuery()){
                List<T> datos=new ArrayList<>();
                while(rs.next()) datos.add(mapper.map(rs));
                return datos;
            }
        }
    }
    private void ejecutar(String sql,Object... args) throws SQLException {
        try(Connection c=RBConexion.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement(sql)){
            bind(p,args); p.execute();
        }
    }
    @Override public List<Solicitud> solicitudes() throws SQLException {
        return consultar("SELECT s.*,c.nombre FROM public.solicitud_recojo s JOIN public.ciudadano c ON c.dni=s.dni_ciudadano ORDER BY s.id_solicitud DESC",
          r->new Solicitud(r.getInt("id_solicitud"),r.getString("dni_ciudadano"),r.getString("nombre"),
            r.getString("direccion"),r.getString("distrito"),r.getString("material"),r.getBigDecimal("kg_estimados"),r.getString("estado"),r.getObject("id_reciclador",Integer.class)));
    }
    @Override public List<RecicladorOpcion> recicladoresActivos() throws SQLException {
        return consultar("SELECT id_reciclador,nombres||' '||apellidos AS nombre FROM public.reciclador WHERE activo ORDER BY nombres,apellidos",
            r->new RecicladorOpcion(r.getInt(1),r.getString(2)));
    }
    @Override public void solicitar(String dni,String nombre,String direccion,String distrito,String material,BigDecimal kg) throws SQLException {
        ejecutar("SELECT public.fn_rb_solicitar(?,?,?,?,?,?)",dni,nombre,direccion,distrito,material,kg);
    }
    @Override public void asignar(int solicitud,int reciclador) throws SQLException {
        ejecutar("SELECT public.fn_rb_asignar(?,?)",solicitud,reciclador);
    }
    @Override public void cancelar(int solicitud) throws SQLException {
        ejecutar("SELECT public.fn_rb_cancelar(?)",solicitud);
    }
    @Override public List<Ruta> rutas() throws SQLException {
        return consultar("SELECT r.*,s.direccion,s.id_reciclador FROM public.ruta_recojo r JOIN public.solicitud_recojo s USING(id_solicitud) ORDER BY id_ruta DESC",
            r->new Ruta(r.getInt("id_ruta"),r.getInt("id_solicitud"),r.getString("descripcion"),r.getDate("fecha_programada").toLocalDate(),
            r.getString("estado"),r.getBigDecimal("kg_reales"),r.getString("direccion"),r.getObject("id_reciclador",Integer.class)));
    }
    @Override public void planificar(int solicitud,String descripcion,LocalDate fecha) throws SQLException {
        ejecutar("SELECT public.fn_rb_planificar(?,?,?)",solicitud,descripcion,Date.valueOf(fecha));
    }
    @Override public void iniciar(int ruta) throws SQLException { ejecutar("SELECT public.fn_rb_iniciar(?)",ruta); }
    @Override public void completar(int ruta,BigDecimal kg,int puntos) throws SQLException {
        ejecutar("SELECT public.fn_rb_completar(?,?,?)",ruta,kg,puntos);
    }
    @Override public List<Saldo> saldos() throws SQLException {
        return consultar("SELECT dni,nombre,saldo FROM public.v_rb_saldos ORDER BY nombre",r->new Saldo(r.getString(1),r.getString(2),r.getLong(3)));
    }
    @Override public List<Movimiento> movimientos(String dni) throws SQLException {
        return consultar("SELECT dni_ciudadano,concepto,puntos,fecha FROM public.movimiento_incentivo WHERE (?='' OR dni_ciudadano=?) ORDER BY id_movimiento DESC",
           r->new Movimiento(r.getString(1),r.getString(2),r.getInt(3),r.getTimestamp(4).toLocalDateTime().toString()),dni,dni);
    }
    @Override public void canjear(String dni,int puntos) throws SQLException { ejecutar("SELECT public.fn_rb_canjear(?,?)",dni,puntos); }
    @Override public Reporte reporte() throws SQLException {
        // Una instantánea coherente para todos los totales del reporte.
        try(Connection c=RBConexion.getInstancia().getConexion()){
            c.setReadOnly(true); c.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ); c.setAutoCommit(false);
            try {
                long[] a=new long[5];
                try(PreparedStatement p=c.prepareStatement("SELECT count(*),count(*) FILTER (WHERE estado='PENDIENTE'),count(*) FILTER (WHERE estado='ASIGNADA'),count(*) FILTER (WHERE estado='COMPLETADA'),count(*) FILTER (WHERE estado='CANCELADA') FROM public.solicitud_recojo"); ResultSet r=p.executeQuery()){
                    if(r.next())for(int i=0;i<5;i++)a[i]=r.getLong(i+1);
                }
                List<Grupo> materiales=grupos(c,"SELECT material,recolecciones,kg FROM public.v_rb_reporte_material ORDER BY material");
                List<Grupo> distritos=grupos(c,"SELECT distrito,recolecciones,kg FROM public.v_rb_reporte_distrito ORDER BY distrito");
                c.commit();return new Reporte(a[0],a[1],a[2],a[3],a[4],List.copyOf(materiales),List.copyOf(distritos));
            }catch(SQLException ex){c.rollback();throw ex;}
        }
    }
    private List<Grupo> grupos(Connection c,String sql) throws SQLException {
        List<Grupo> g=new ArrayList<>();
        try(PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()){
            while(r.next())g.add(new Grupo(r.getString(1),r.getLong(2),r.getBigDecimal(3)));
        }
        return g;
    }
}
