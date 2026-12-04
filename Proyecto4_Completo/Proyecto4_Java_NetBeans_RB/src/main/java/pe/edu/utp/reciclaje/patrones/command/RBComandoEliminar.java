package pe.edu.utp.reciclaje.patrones.command;
import pe.edu.utp.reciclaje.servicio.RBRecicladorFacade;
public class RBComandoEliminar implements RBComando {
    private final RBRecicladorFacade rbFacade; private final int rbId;
    public RBComandoEliminar(RBRecicladorFacade f,int id){rbFacade=f;rbId=id;}
    public void ejecutar() throws Exception {rbFacade.eliminar(rbId);}
}
