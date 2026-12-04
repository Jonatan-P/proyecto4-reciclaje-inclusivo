package pe.edu.utp.reciclaje.modelo;

import java.time.LocalDate;

/** Entidad del dominio: representa a una persona recicladora registrada. */
public class RBReciclador {
    private int rbId;
    private String rbDni, rbNombres, rbApellidos, rbTelefono, rbDireccion, rbDistrito, rbCorreo;
    private LocalDate rbFechaRegistro;
    private boolean rbActivo;

    public RBReciclador() {}
    public RBReciclador(int rbId, String rbDni, String rbNombres, String rbApellidos,
            String rbTelefono, String rbDireccion, String rbDistrito, String rbCorreo,
            LocalDate rbFechaRegistro, boolean rbActivo) {
        this.rbId=rbId; this.rbDni=rbDni; this.rbNombres=rbNombres; this.rbApellidos=rbApellidos;
        this.rbTelefono=rbTelefono; this.rbDireccion=rbDireccion; this.rbDistrito=rbDistrito;
        this.rbCorreo=rbCorreo; this.rbFechaRegistro=rbFechaRegistro; this.rbActivo=rbActivo;
    }
    public int getRbId(){return rbId;} public void setRbId(int v){rbId=v;}
    public String getRbDni(){return rbDni;} public void setRbDni(String v){rbDni=v;}
    public String getRbNombres(){return rbNombres;} public void setRbNombres(String v){rbNombres=v;}
    public String getRbApellidos(){return rbApellidos;} public void setRbApellidos(String v){rbApellidos=v;}
    public String getRbTelefono(){return rbTelefono;} public void setRbTelefono(String v){rbTelefono=v;}
    public String getRbDireccion(){return rbDireccion;} public void setRbDireccion(String v){rbDireccion=v;}
    public String getRbDistrito(){return rbDistrito;} public void setRbDistrito(String v){rbDistrito=v;}
    public String getRbCorreo(){return rbCorreo;} public void setRbCorreo(String v){rbCorreo=v;}
    public LocalDate getRbFechaRegistro(){return rbFechaRegistro;} public void setRbFechaRegistro(LocalDate v){rbFechaRegistro=v;}
    public boolean isRbActivo(){return rbActivo;} public void setRbActivo(boolean v){rbActivo=v;}
}
