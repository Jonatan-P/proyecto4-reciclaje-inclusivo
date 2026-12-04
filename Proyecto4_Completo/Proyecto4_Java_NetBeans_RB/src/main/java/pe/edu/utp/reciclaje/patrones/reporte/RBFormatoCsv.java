package pe.edu.utp.reciclaje.patrones.reporte;
import pe.edu.utp.reciclaje.modelo.RBGestion.*;
public final class RBFormatoCsv implements RBFormatoReporte {
    private String campo(String s){
        if(s.startsWith("=")||s.startsWith("+")||s.startsWith("-")||s.startsWith("@")||s.startsWith("\t")||s.startsWith("\r")||s.startsWith("\n"))s="'"+s;
        return "\""+s.replace("\"","\"\"")+"\"";
    }
    @Override public String representar(Reporte d,RBComponenteReporte t){
        StringBuilder b=new StringBuilder("Tipo;Nombre;Cantidad;Kg\n");
        b.append("Estado;TOTAL_SOLICITUDES;").append(d.solicitudes()).append(";\n")
         .append("Estado;PENDIENTE;").append(d.pendientes()).append(";\n")
         .append("Estado;ASIGNADA;").append(d.asignadas()).append(";\n")
         .append("Estado;COMPLETADA;").append(d.completadas()).append(";\n")
         .append("Estado;CANCELADA;").append(d.canceladas()).append(";\n")
         .append("Total;RECOLECCIONES;").append(t.cantidad()).append(';').append(t.kg().toPlainString()).append('\n');
        for(Grupo g:d.materiales())b.append("Material;").append(campo(g.nombre())).append(';').append(g.cantidad()).append(';').append(g.kg()).append('\n');
        for(Grupo g:d.distritos())b.append("Distrito;").append(campo(g.nombre())).append(';').append(g.cantidad()).append(';').append(g.kg()).append('\n');
        return b.toString();
    }
}
