package pe.edu.utp.reciclaje.dao;

import java.sql.*;
import java.util.*;
import pe.edu.utp.reciclaje.config.RBConexion;
import pe.edu.utp.reciclaje.modelo.RBReciclador;

/** Implementación PostgreSQL del contrato DAO. */
public class RBPostgresRecicladorDAO implements RBRecicladorDAO {
    private RBReciclador mapear(ResultSet rbRs) throws SQLException {
        return new RBReciclador(rbRs.getInt("id_reciclador"), rbRs.getString("dni"),
            rbRs.getString("nombres"), rbRs.getString("apellidos"), rbRs.getString("telefono"),
            rbRs.getString("direccion"), rbRs.getString("distrito"), rbRs.getString("correo"),
            rbRs.getDate("fecha_registro").toLocalDate(), rbRs.getBoolean("activo"));
    }
    @Override public int insertar(RBReciclador r) throws SQLException {
        String rbSql = "SELECT public.fn_registrar_reciclador(CAST(? AS CHAR(8)),?,?,?,?,?,?)";
        try (Connection c=RBConexion.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement(rbSql)) {
            p.setString(1,r.getRbDni()); p.setString(2,r.getRbNombres()); p.setString(3,r.getRbApellidos());
            p.setString(4,r.getRbTelefono()); p.setString(5,r.getRbDireccion()); p.setString(6,r.getRbDistrito()); p.setString(7,r.getRbCorreo());
            try (ResultSet rs=p.executeQuery()) { if(rs.next()) return rs.getInt(1); }
        }
        return 0;
    }
    @Override public boolean actualizar(RBReciclador r) throws SQLException {
        String s="UPDATE public.reciclador SET dni=?, nombres=?, apellidos=?, telefono=NULLIF(?,''), direccion=?, distrito=?, correo=NULLIF(?,''), activo=? WHERE id_reciclador=?";
        try(Connection c=RBConexion.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement(s)){
            p.setString(1,r.getRbDni()); p.setString(2,r.getRbNombres()); p.setString(3,r.getRbApellidos());
            p.setString(4,r.getRbTelefono()); p.setString(5,r.getRbDireccion()); p.setString(6,r.getRbDistrito());
            p.setString(7,r.getRbCorreo()); p.setBoolean(8,r.isRbActivo()); p.setInt(9,r.getRbId());
            return p.executeUpdate()>0;
        }
    }
    @Override public boolean eliminar(int id) throws SQLException {
        try(Connection c=RBConexion.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement("DELETE FROM public.reciclador WHERE id_reciclador=?")){
            p.setInt(1,id); return p.executeUpdate()>0;
        }
    }
    @Override public Optional<RBReciclador> buscarPorId(int id) throws SQLException {
        try(Connection c=RBConexion.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement("SELECT * FROM public.reciclador WHERE id_reciclador=?")){
            p.setInt(1,id); try(ResultSet rs=p.executeQuery()){return rs.next()?Optional.of(mapear(rs)):Optional.empty();}
        }
    }
    @Override public List<RBReciclador> listar(String filtro) throws SQLException {
        List<RBReciclador> lista=new ArrayList<>();
        String s="SELECT * FROM public.reciclador WHERE (?='' OR dni ILIKE ? OR nombres ILIKE ? OR apellidos ILIKE ? OR distrito ILIKE ?) ORDER BY id_reciclador DESC";
        String f=filtro==null?"":filtro.trim();
        try(Connection c=RBConexion.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement(s)){
            p.setString(1,f); for(int i=2;i<=5;i++) p.setString(i,"%"+f+"%");
            try(ResultSet rs=p.executeQuery()){while(rs.next()) lista.add(mapear(rs));}
        }
        return lista;
    }
}
