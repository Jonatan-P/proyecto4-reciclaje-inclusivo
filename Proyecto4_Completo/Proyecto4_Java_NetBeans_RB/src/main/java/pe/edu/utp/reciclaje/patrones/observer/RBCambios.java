package pe.edu.utp.reciclaje.patrones.observer;
import java.util.ArrayList;
import java.util.List;
/** Observer: los cambios confirmados notifican a las vistas suscritas. */
public final class RBCambios {
    private final List<Runnable> observadores=new ArrayList<>();
    public void suscribir(Runnable observador){observadores.add(observador);}
    public void notificar(){for(Runnable o:List.copyOf(observadores))o.run();}
}
