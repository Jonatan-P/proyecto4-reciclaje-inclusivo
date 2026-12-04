package pe.edu.utp.reciclaje.patrones.incentivo;
import java.math.BigDecimal;
/** Decorator: añade el bono sin modificar la regla original. */
public final class RBBonoVolumen implements RBReglaPuntos {
    private final RBReglaPuntos base;
    public RBBonoVolumen(RBReglaPuntos base){this.base=base;}
    @Override public int calcular(BigDecimal kg){return base.calcular(kg)+(kg.compareTo(BigDecimal.TEN)>=0?20:0);}
}
