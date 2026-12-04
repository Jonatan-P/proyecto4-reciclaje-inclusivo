package pe.edu.utp.reciclaje;

import javax.swing.SwingUtilities;
import pe.edu.utp.reciclaje.vista.RBVentanaPrincipal;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RBVentanaPrincipal().setVisible(true));
    }
}
