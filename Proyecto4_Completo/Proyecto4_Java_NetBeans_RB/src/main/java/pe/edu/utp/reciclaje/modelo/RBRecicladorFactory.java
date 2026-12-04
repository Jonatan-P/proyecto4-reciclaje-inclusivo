package pe.edu.utp.reciclaje.modelo;

import java.time.LocalDate;

/** Factory: concentra la creación inicial de la entidad. */
public final class RBRecicladorFactory {
    private RBRecicladorFactory() {}
    public static RBReciclador crear(String rbDni, String rbNombres, String rbApellidos,
            String rbTelefono, String rbDireccion, String rbDistrito, String rbCorreo) {
        return new RBReciclador(0, rbDni, rbNombres, rbApellidos, rbTelefono, rbDireccion,
                rbDistrito, rbCorreo, LocalDate.now(), true);
    }
}
