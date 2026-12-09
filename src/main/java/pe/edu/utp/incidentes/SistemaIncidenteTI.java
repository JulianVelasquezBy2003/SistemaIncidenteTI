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

<<<<<<< HEAD
                // Al terminar el programa (cualquiera sea la forma de salir) se exporta
                // el estado en memoria a los XML. Se registra solo después de cargar bien,
                // para no sobrescribir los archivos con datos vacíos si la carga falló.
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    try {
                        gestor.cerrar();
                    } catch (Exception ex) {
                        System.err.println("No se pudieron guardar los datos al salir: " + ex.getMessage());
                    }
                }, "guardar-xml-al-salir"));

=======
>>>>>>> 1c68ddd41e8f2aa4d7db70195ed7f371d9a170c3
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
