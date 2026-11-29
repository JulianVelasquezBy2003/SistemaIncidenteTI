package pe.edu.utp.incidentes.modelo;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Utilidades para leer y escribir nodos XML con tipos simples (texto, fecha,
 * número y booleano). Evita repetir el mismo código en cada clase
 * Es de uso interno del paquete modelo
 *
 * @author Julian
 */
final class UtilXML {

    private UtilXML() {
    }

    /** Crea un nodo hijo con texto y lo agrega al final del padre */
    static Element agregarNodo(Document doc, Element padre, String nombre, String valor) {
        Element hijo = doc.createElement(nombre);
        hijo.setTextContent(valor == null ? "" : valor);
        padre.appendChild(hijo);
        return hijo;
    }

    /** Lee el texto del primer nodo con ese nombre (cadena vacía si no existe) */
    static String leerNodo(Element padre, String nombre) {
        NodeList lista = padre.getElementsByTagName(nombre);
        return lista.getLength() > 0 ? lista.item(0).getTextContent().trim() : "";
    }

    /** Lee una fecha ISO; devuelve null si el nodo está vacío o no existe */
    static LocalDateTime leerFecha(Element padre, String nombre) {
        return textoAFecha(leerNodo(padre, nombre));
    }

    /** Lee un entero; devuelve 0 si el nodo está vacío o no es un número */
    static int leerInt(Element padre, String nombre) {
        try {
            return Integer.parseInt(leerNodo(padre, nombre));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /** Lee un booleano ("true"/"false"); false si está vacío */
    static boolean leerBoolean(Element padre, String nombre) {
        return Boolean.parseBoolean(leerNodo(padre, nombre));
    }

    /** Convierte una fecha a texto ISO (sin nanosegundos); vacío si es null */
    static String fechaATexto(LocalDateTime fecha) {
        return fecha == null ? "" : fecha.truncatedTo(ChronoUnit.SECONDS).toString();
    }

    /** Convierte texto ISO a fecha; null si está vacío */
    static LocalDateTime textoAFecha(String texto) {
        return (texto == null || texto.isBlank()) ? null : LocalDateTime.parse(texto.trim());
    }
}
