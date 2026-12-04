package pe.edu.utp.reciclaje.patrones.reporte;
import java.math.BigDecimal;
import java.util.List;
public record RBGrupoReporte(List<RBComponenteReporte> hijos) implements RBComponenteReporte {
    public RBGrupoReporte {hijos=List.copyOf(hijos);}
    @Override public long cantidad(){return hijos.stream().mapToLong(RBComponenteReporte::cantidad).sum();}
    @Override public BigDecimal kg(){return hijos.stream().map(RBComponenteReporte::kg).reduce(BigDecimal.ZERO,BigDecimal::add);}
}
