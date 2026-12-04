package pe.edu.utp.reciclaje.dao;

import java.sql.SQLException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import pe.edu.utp.reciclaje.modelo.RBGestion.*;

public interface RBGestionDAO {
    List<Solicitud> solicitudes() throws SQLException;
    List<RecicladorOpcion> recicladoresActivos() throws SQLException;
    void solicitar(String dni,String nombre,String direccion,String distrito,String material,BigDecimal kg) throws SQLException;
    void asignar(int solicitud,int reciclador) throws SQLException;
    void cancelar(int solicitud) throws SQLException;
    List<Ruta> rutas() throws SQLException;
    void planificar(int solicitud,String descripcion,LocalDate fecha) throws SQLException;
    void iniciar(int ruta) throws SQLException;
    void completar(int ruta,BigDecimal kg,int puntos) throws SQLException;
    List<Saldo> saldos() throws SQLException;
    List<Movimiento> movimientos(String dni) throws SQLException;
    void canjear(String dni,int puntos) throws SQLException;
    Reporte reporte() throws SQLException;
}
