package pe.edu.utp.incidentes.persistencia;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import pe.edu.utp.incidentes.modelo.Persona;
import pe.edu.utp.incidentes.modelo.Cliente;
import pe.edu.utp.incidentes.modelo.TecnicoSoporte;

import pe.edu.utp.incidentes.modelo.TicketSoporte;
import pe.edu.utp.incidentes.modelo.Incidente;
import pe.edu.utp.incidentes.modelo.SolicitudServicio;
import pe.edu.utp.incidentes.modelo.SolicitudCambio;

import pe.edu.utp.incidentes.modelo.EventoBitacora;

/**
 * Gestiona la lectura y escritura de los archivos XML
 * Utiliza las librerías nativas de Java DOM y Transformer
 *
 * @author Angela
 */
public class GestorXML {

    private final String rutaPersonal;
    private final String rutaTickets;
    private final String rutaBitacora;

    // Constructor con rutas predeterminadas
    public GestorXML() {
        this(
                "src/main/resources/XML/personal.xml",
                "src/main/resources/XML/tickets.xml",
                "src/main/resources/XML/bitacora.xml"
        );
    }

    //Constructor que permite establecer las rutas de los XML
    public GestorXML(
            String rutaPersonal,
            String rutaTickets,
            String rutaBitacora) {

        this.rutaPersonal = rutaPersonal;
        this.rutaTickets = rutaTickets;
        this.rutaBitacora = rutaBitacora;
    }

    // Crea un lector XML.
    private DocumentBuilder crearLector() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setExpandEntityReferences(false);
        return factory.newDocumentBuilder();
    }

    // Crea un documento XML vacío con su elemento raíz.
    private Document crearDocumento(String raiz) throws Exception {
        DocumentBuilder lector = crearLector();
        Document documento = lector.newDocument();
        Element elementoRaiz = documento.createElement(raiz);
        documento.appendChild(elementoRaiz);
        return documento;
    }

    // Lee un archivo XML. Si no existe, devuelve un documento nuevo.
    private Document leerDocumento(String ruta,String raiz) throws Exception {
        File archivo = new File(ruta);
        if (!archivo.exists()) {
            return crearDocumento(raiz);
        }
        return crearLector().parse(archivo);
    }

    // Guarda un documento XML en el disco.
    private void guardarDocumento(Document documento, String ruta) throws Exception {
        File archivo = new File(ruta);
        File carpeta = archivo.getParentFile();
        if (carpeta != null && !carpeta.exists()) {
            carpeta.mkdirs();
        }
        TransformerFactory factory = TransformerFactory.newInstance();
        Transformer transformer = factory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty("{http://xml.apache.org/xslt} indent-amount", "4");
        DOMSource origen = new DOMSource(documento);
        StreamResult destino = new StreamResult(archivo);
        transformer.transform(origen, destino);
    }

    // Obtiene los elementos hijos de un nodo.
    private List<Element> obtenerElementos(Element padre, String nombre) {
        List<Element> resultado = new ArrayList<>();
        NodeList nodos = padre.getChildNodes();
        for (int i = 0; i < nodos.getLength(); i++) {
            Node nodo = nodos.item(i);
            if (nodo.getNodeType() == Node.ELEMENT_NODE && nodo.getNodeName().equals(nombre)) {
                resultado.add((Element) nodo);
            }
        }
        return resultado;
    }

    // PERSONAL

    // Carga los usuarios, clientes y técnicos desde personal.xml.
    public List<Persona> cargarPersonal() throws Exception {
        List<Persona> personas = new ArrayList<>();
        Document documento = leerDocumento(rutaPersonal, "personas");
        Element raiz = documento.getDocumentElement();
        List<Element> elementos = obtenerElementos(raiz, "persona");
        for (Element elemento : elementos) {
            String tipo = elemento.getAttribute("tipo");
            Persona persona;
            persona = switch (tipo) {
                case "Cliente" -> new Cliente();
                case "TecnicoSoporte" -> new TecnicoSoporte();
                default -> new Persona();
            };
            persona.fromXML(elemento);
            personas.add(persona);
        }
        return personas;
    }

    // Guarda todas las personas en personal.xml.
    public void guardarPersonal (List<Persona> personas) throws Exception {
        Document documento = crearDocumento("personas");
        Element raiz = documento.getDocumentElement();
        for (Persona persona : personas) {
            Element elemento = persona.toXML(documento);
            raiz.appendChild(elemento);
        }
        guardarDocumento(documento, rutaPersonal);
    }


    // TICKETS

    // Carga los diferentes tipos de tickets.
    public List<TicketSoporte> cargarTickets() throws Exception {
        List<TicketSoporte> tickets = new ArrayList<>();
        Document documento = leerDocumento( rutaTickets, "tickets");
        Element raiz = documento.getDocumentElement();
        List<Element> elementos = obtenerElementos(raiz, "ticket");
        for (Element elemento : elementos) {
            String tipo = elemento.getAttribute("tipo");
            TicketSoporte ticket;
            switch (tipo) {
                case "Incidente" -> ticket = new Incidente();
                case "SolicitudServicio" -> ticket = new SolicitudServicio();
                case "SolicitudCambio" -> ticket = new SolicitudCambio();
                default -> throw new IllegalArgumentException("Tipo de ticket desconocido: " + tipo);
            }
            ticket.fromXML(elemento);
            tickets.add(ticket);
        }
        return tickets;
    }

    // Guarda los tickets en tickets.xml.
    public void guardarTickets (List<TicketSoporte> tickets) throws Exception {
        Document documento = crearDocumento("tickets");
        Element raiz = documento.getDocumentElement();
        for (TicketSoporte ticket : tickets) {
            Element elemento = ticket.toXML(documento);
            raiz.appendChild(elemento);
        }
        guardarDocumento(documento, rutaTickets);
    }


    // BITÁCORA

    // Carga los eventos desde bitacora.xml.
    public List<EventoBitacora> cargarBitacora() throws Exception {
        List<EventoBitacora> eventos = new ArrayList<>();
        Document documento = leerDocumento(rutaBitacora, "bitacora");
        Element raiz = documento.getDocumentElement();
        List<Element> elementos = obtenerElementos(raiz, "evento");
        for (Element elemento : elementos) {
            EventoBitacora evento = new EventoBitacora();
            evento.fromXML(elemento);
            eventos.add(evento);
        }
        return eventos;
    }

    // Guarda los eventos en bitacora.xml.
    public void guardarBitacora (List<EventoBitacora> eventos) throws Exception {
        Document documento = crearDocumento("bitacora");
        Element raiz = documento.getDocumentElement();
        for (EventoBitacora evento : eventos) {
            Element elemento = evento.toXML(documento);
            raiz.appendChild(elemento);
        }
        guardarDocumento(documento, rutaBitacora);
    }

    // Guarda toda la información del sistema.
    public void guardarTodo(
            List<Persona> personas,
            List<TicketSoporte> tickets,
            List<EventoBitacora> eventos) throws Exception {
        guardarPersonal(personas);
        guardarTickets(tickets);
        guardarBitacora(eventos);
    }
}
