package pe.edu.utp.reciclaje.patrones.incentivo;
import java.math.BigDecimal;
import java.math.RoundingMode;
public final class RBPuntosBase implements RBReglaPuntos {
    @Override public int calcular(BigDecimal kg){
        return Math.max(1,kg.multiply(BigDecimal.TEN).setScale(0,RoundingMode.DOWN).intValueExact());
    }
}
