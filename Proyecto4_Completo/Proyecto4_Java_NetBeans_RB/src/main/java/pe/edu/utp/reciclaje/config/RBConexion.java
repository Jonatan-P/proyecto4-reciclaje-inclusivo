package pe.edu.utp.reciclaje.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Singleton responsable de centralizar la conexión JDBC. */
public final class RBConexion {
    private static RBConexion rbInstancia;
    private final String rbUrl = "jdbc:postgresql://localhost:5432/reciclaje_inclusivo";
    private final String rbUsuario = "postgres";
    private final String rbClave = "admin";

    private RBConexion() {
        try { Class.forName("org.postgresql.Driver"); }
        catch (ClassNotFoundException ex) { throw new IllegalStateException("No se encontró el driver PostgreSQL.", ex); }
    }
    public static synchronized RBConexion getInstancia() {
        if (rbInstancia == null) rbInstancia = new RBConexion();
        return rbInstancia;
    }
    public Connection getConexion() throws SQLException {
        return DriverManager.getConnection(rbUrl, rbUsuario, rbClave);
    }
}
