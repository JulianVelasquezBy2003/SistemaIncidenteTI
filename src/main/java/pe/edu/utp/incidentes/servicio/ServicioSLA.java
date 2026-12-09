
package pe.edu.utp.incidentes.servicio;

<<<<<<< HEAD
import java.util.ArrayList;
import java.util.List;
import java.io.File;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import pe.edu.utp.incidentes.modelo.Prioridad;
import pe.edu.utp.incidentes.modelo.EstadoTicket;
import pe.edu.utp.incidentes.modelo.TicketSoporte;
import pe.edu.utp.incidentes.interfaces.IEscalonable;
=======
import java.util.List;
import pe.edu.utp.incidentes.modelo.Prioridad;
import pe.edu.utp.incidentes.modelo.EstadoTicket;
import pe.edu.utp.incidentes.modelo.TicketSoporte;
>>>>>>> 1c68ddd41e8f2aa4d7db70195ed7f371d9a170c3

/**
 * 
 * @author Angela
 */

public class ServicioSLA {

<<<<<<< HEAD
    // Los límites de SLA (en horas) viven en un único lugar: TicketSoporte.
    // Este servicio los lee y los modifica a través de getLimiteHoras / setLimiteHoras,
    // de modo que el formulario y TicketSoporte.excedeTiempoLimite() usan siempre los mismos valores.

    // Porcentaje a partir del cual un ticket se considera por vencer.
    private double porcentajePorVencer = 0.80;

    // Archivo XML independiente para conservar la configuración SLA.
    private static final String RUTA_CONFIGURACION = "src/main/resources/XML/sla.xml";

    public ServicioSLA() {
        cargarConfiguracion();
    }

    /** Carga los límites guardados. Si el XML no existe, conserva 4/24/72. */
    public final void cargarConfiguracion() {
        File archivo = new File(RUTA_CONFIGURACION);
        if (!archivo.isFile()) {
            return;
        }
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            Document documento = factory.newDocumentBuilder().parse(archivo);
            Element raiz = documento.getDocumentElement();
            int alta = Integer.parseInt(raiz.getAttribute("alta"));
            int media = Integer.parseInt(raiz.getAttribute("media"));
            int baja = Integer.parseInt(raiz.getAttribute("baja"));
            configurarLimites(alta, media, baja);
        } catch (Exception ex) {
            // Una configuración ausente o inválida no impide iniciar el sistema.
            System.err.println("No se pudo cargar sla.xml. Se usarán los límites predeterminados: " + ex.getMessage());
        }
    }

    /** Guarda los límites actuales en XML. */
    public void guardarConfiguracion() throws Exception {
        File archivo = new File(RUTA_CONFIGURACION);
        File carpeta = archivo.getParentFile();
        if (carpeta != null && !carpeta.exists()) {
            carpeta.mkdirs();
        }
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        Document documento = factory.newDocumentBuilder().newDocument();
        Element raiz = documento.createElement("configuracionSLA");
        raiz.setAttribute("alta", String.valueOf(getLimiteAlta()));
        raiz.setAttribute("media", String.valueOf(getLimiteMedia()));
        raiz.setAttribute("baja", String.valueOf(getLimiteBaja()));
        documento.appendChild(raiz);

        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.transform(new DOMSource(documento), new StreamResult(archivo));
    }

    /** Actualiza los límites después de validar que sean positivos y crecientes. */
    public void configurarLimites(int alta, int media, int baja) {
        validarLimites(alta, media, baja);
        TicketSoporte.setLimiteHoras(Prioridad.ALTA, alta);
        TicketSoporte.setLimiteHoras(Prioridad.MEDIA, media);
        TicketSoporte.setLimiteHoras(Prioridad.BAJA, baja);
    }

    private void validarLimites(int alta, int media, int baja) {
        if (alta <= 0 || media <= 0 || baja <= 0 || alta > media || media > baja) {
            throw new IllegalArgumentException("Los límites deben ser positivos y cumplir ALTA <= MEDIA <= BAJA.");
        }
    }

    public int getLimiteAlta() { return TicketSoporte.getLimiteHoras(Prioridad.ALTA); }
    public int getLimiteMedia() { return TicketSoporte.getLimiteHoras(Prioridad.MEDIA); }
    public int getLimiteBaja() { return TicketSoporte.getLimiteHoras(Prioridad.BAJA); }

=======
    // Límites máximos de atención expresados en horas
    private int limiteAlta = 4;
    private int limiteMedia = 24;
    private int limiteBaja = 72;

    // Porcentaje a partir del cual un ticket se considera
    private double porcentajePorVencer = 0.80;

>>>>>>> 1c68ddd41e8f2aa4d7db70195ed7f371d9a170c3
    // Devuelve el límite de horas según la prioridad
    public int obtenerLimite(Prioridad prioridad) {
        if (prioridad == null) {
            return 0;
        }
<<<<<<< HEAD
        return TicketSoporte.getLimiteHoras(prioridad);
=======
        return switch (prioridad) {
            case ALTA -> limiteAlta;
            case MEDIA -> limiteMedia;
            case BAJA -> limiteBaja;
            default -> 0;
        };
>>>>>>> 1c68ddd41e8f2aa4d7db70195ed7f371d9a170c3
    }

    // Calcula el estado del SLA de un ticket
    public String calcularEstadoSLA(TicketSoporte ticket) {
        if (ticket == null || ticket.getPrioridad() == null) {
            return "SIN DATOS";
        }
        int limite = obtenerLimite(ticket.getPrioridad());
        if (limite == 0) {
            return "SIN DATOS";
        }
        long horasTranscurridas = ticket.calcularHorasTranscurridas();
        if (horasTranscurridas >= limite) {
            return "VENCIDO";
        }
        if (horasTranscurridas >= limite * porcentajePorVencer) {
            return "POR VENCER";
        }
        return "EN PLAZO";
    }

<<<<<<< HEAD
    // Escala los tickets cuyo SLA se encuentra vencido (protocolo IEscalonable).
    // Devuelve los tickets que fueron escalados para que el formulario pueda registrarlos en la bitácora.
    public List<TicketSoporte> escalarVencidos(List<TicketSoporte> tickets) {
        List<TicketSoporte> escalados = new ArrayList<>();
        if (tickets == null) {
            return escalados;
=======
    // Escala los tickets cuyo SLA se encuentra vencido
    public int escalarVencidos(List<TicketSoporte> tickets) {
        int cantidadEscalada = 0;
        if (tickets == null) {
            return cantidadEscalada;
>>>>>>> 1c68ddd41e8f2aa4d7db70195ed7f371d9a170c3
        }
        for (TicketSoporte ticket : tickets) {
            if (ticket == null) {
                continue;
            }
            EstadoTicket estado = ticket.getEstado();
            // No volver a escalar tickets ya escalados ni tickets que ya fueron resueltos o cerrados
            if (estado == EstadoTicket.ESCALADO || estado == EstadoTicket.RESUELTO || estado == EstadoTicket.CERRADO) {
                continue;
            }
<<<<<<< HEAD
            // Se calcula antes de escalar, porque escalar() sube la prioridad a ALTA y cambia el límite
            if (calcularEstadoSLA(ticket).equals("VENCIDO")) {
                IEscalonable escalonable = ticket;
                escalonable.escalar();
                escalados.add(ticket);
            }
        }
        return escalados;
    }

=======
            if (calcularEstadoSLA(ticket).equals("VENCIDO")) {
                ticket.escalar();
                cantidadEscalada++;
            }
        }
        return cantidadEscalada;
    }
    
>>>>>>> 1c68ddd41e8f2aa4d7db70195ed7f371d9a170c3
    // Permite modificar el porcentaje de alerta
    public void setPorcentajePorVencer(double porcentaje) {
        if (porcentaje > 0 && porcentaje < 1) {
            this.porcentajePorVencer = porcentaje;
        }
    }
}
