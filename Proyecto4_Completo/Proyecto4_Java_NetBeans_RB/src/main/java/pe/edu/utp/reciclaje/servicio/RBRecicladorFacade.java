package pe.edu.utp.reciclaje.servicio;

import java.sql.SQLException;
import java.util.List;
import pe.edu.utp.reciclaje.dao.RBRecicladorDAO;
import pe.edu.utp.reciclaje.modelo.RBReciclador;

/** Facade: ofrece operaciones de aplicación simples al controlador. */
public class RBRecicladorFacade {
    private final RBRecicladorDAO rbDao;
    public RBRecicladorFacade(RBRecicladorDAO rbDao){this.rbDao=rbDao;}
    public int registrar(RBReciclador r) throws SQLException { validar(r); return rbDao.insertar(r); }
    public boolean actualizar(RBReciclador r) throws SQLException { validar(r); return rbDao.actualizar(r); }
    public boolean eliminar(int id) throws SQLException { if(id<=0) throw new IllegalArgumentException("Seleccione un registro válido."); return rbDao.eliminar(id); }
    public List<RBReciclador> listar(String filtro) throws SQLException { return rbDao.listar(filtro); }
    private void validar(RBReciclador r){
        if(r.getRbDni()==null || !r.getRbDni().matches("\\d{8}")) throw new IllegalArgumentException("El DNI debe contener exactamente 8 dígitos.");
        if(vacio(r.getRbNombres())||vacio(r.getRbApellidos())||vacio(r.getRbDireccion())||vacio(r.getRbDistrito()))
            throw new IllegalArgumentException("Complete nombres, apellidos, dirección y distrito.");
        if(r.getRbTelefono()!=null && !r.getRbTelefono().isBlank() && !r.getRbTelefono().matches("\\d{7,9}"))
            throw new IllegalArgumentException("El teléfono debe contener entre 7 y 9 dígitos.");
        if(r.getRbCorreo()!=null && !r.getRbCorreo().isBlank() && !r.getRbCorreo().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))
            throw new IllegalArgumentException("Ingrese un correo válido.");
    }
    private boolean vacio(String s){return s==null||s.isBlank();}
}
