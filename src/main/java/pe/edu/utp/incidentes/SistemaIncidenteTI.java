package pe.edu.utp.incidentes;

import javax.swing.SwingUtilities;

import pe.edu.utp.incidentes.vista.Login;

import javax.swing.JOptionPane;
import pe.edu.utp.incidentes.servicio.GestorSistema;

/**
 * Punto de entrada del sistema. Carga el personal y muestra el login
 *
 * @author Julian y Angela
 */
public class SistemaIncidenteTI {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            try {
                // Crear el gestor del sistema
                GestorSistema gestor = new GestorSistema();
                // Cargar información desde XML
                gestor.iniciar();

                // Abrir Login enviándole el gestor
                Login login = new Login(gestor);
                login.setLocationRelativeTo(null); //centra la ventana
                login.setVisible(true); //la hace visible

            } catch (Exception e) {
                JOptionPane.showMessageDialog( null, "Error al iniciar el sistema: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
