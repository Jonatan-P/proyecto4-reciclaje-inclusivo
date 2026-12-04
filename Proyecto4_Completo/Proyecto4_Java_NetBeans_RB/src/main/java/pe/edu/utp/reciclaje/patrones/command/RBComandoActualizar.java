package pe.edu.utp.reciclaje.patrones.command;
import pe.edu.utp.reciclaje.modelo.RBReciclador;
import pe.edu.utp.reciclaje.servicio.RBRecicladorFacade;
public class RBComandoActualizar implements RBComando {
    private final RBRecicladorFacade rbFacade; private final RBReciclador rbReciclador;
    public RBComandoActualizar(RBRecicladorFacade f,RBReciclador r){rbFacade=f;rbReciclador=r;}
    public void ejecutar() throws Exception {rbFacade.actualizar(rbReciclador);}
}
