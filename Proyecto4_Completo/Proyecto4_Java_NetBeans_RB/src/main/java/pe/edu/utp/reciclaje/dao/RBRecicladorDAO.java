package pe.edu.utp.reciclaje.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import pe.edu.utp.reciclaje.modelo.RBReciclador;

public interface RBRecicladorDAO {
    int insertar(RBReciclador rbReciclador) throws SQLException;
    boolean actualizar(RBReciclador rbReciclador) throws SQLException;
    boolean eliminar(int rbId) throws SQLException;
    Optional<RBReciclador> buscarPorId(int rbId) throws SQLException;
    List<RBReciclador> listar(String rbFiltro) throws SQLException;
}
