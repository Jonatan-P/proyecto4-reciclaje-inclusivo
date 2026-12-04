package pe.edu.utp.reciclaje.controlador;

import java.sql.SQLException;
import java.util.List;
import pe.edu.utp.reciclaje.dao.RBRecicladorDAO;
import pe.edu.utp.reciclaje.dao.RBPostgresRecicladorDAO;
import pe.edu.utp.reciclaje.modelo.RBReciclador;
import pe.edu.utp.reciclaje.modelo.RBRecicladorFactory;
import pe.edu.utp.reciclaje.servicio.RBRecicladorFacade;
import pe.edu.utp.reciclaje.patrones.command.*;

/** Controlador GRASP: recibe acciones de la vista y coordina el caso de uso. */
public class RBRecicladorControlador {
    private final RBRecicladorFacade rbFacade;
    public RBRecicladorControlador(){ RBRecicladorDAO dao=new RBPostgresRecicladorDAO(); rbFacade=new RBRecicladorFacade(dao); }
    public void registrar(String dni,String nombres,String apellidos,String telefono,String direccion,String distrito,String correo) throws Exception {
        RBReciclador r=RBRecicladorFactory.crear(dni,nombres,apellidos,telefono,direccion,distrito,correo);
        new RBComandoRegistrar(rbFacade,r).ejecutar();
    }
    public void actualizar(int id,String dni,String nombres,String apellidos,String telefono,String direccion,String distrito,String correo,boolean activo) throws Exception {
        RBReciclador r=RBRecicladorFactory.crear(dni,nombres,apellidos,telefono,direccion,distrito,correo);
        r.setRbId(id); r.setRbActivo(activo);
        new RBComandoActualizar(rbFacade,r).ejecutar();
    }
    public void eliminar(int id) throws Exception {new RBComandoEliminar(rbFacade,id).ejecutar();}
    public List<RBReciclador> listar(String filtro) throws SQLException {return rbFacade.listar(filtro);}
}
