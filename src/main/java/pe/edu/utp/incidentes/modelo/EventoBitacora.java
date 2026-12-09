package pe.edu.utp.incidentes.modelo;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import pe.edu.utp.incidentes.interfaces.IXMLExportable;

/**
 * Registro de una acción realizada sobre un ticket (cambio de estado,
 * asignación, escalamiento). Da trazabilidad al sistema y se guarda en
 * bitacora.xml.
 *
 * @author Julian
 */
public class EventoBitacora implements IXMLExportable {

    private String id;
    private String codigoTicket;
    private LocalDateTime fecha;
    private String autor;
    private String accion;
    private String detalle;

    /** Constructor vacío, usado al reconstruir el evento desde XML. */
    public EventoBitacora() {
    }

    /** Crea un evento con la fecha y hora actuales. */
    public EventoBitacora(String id, String codigoTicket, String autor,
                          String accion, String detalle) {
        this.id = id;
        this.codigoTicket = codigoTicket;
        this.fecha = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        this.autor = autor;
        this.accion = accion;
        this.detalle = detalle;
    }

    @Override
    public Element toXML(Document doc) {
        Element e = doc.createElement("evento");
        e.setAttribute("id", id == null ? "" : id);
        UtilXML.agregarNodo(doc, e, "codigoTicket", codigoTicket);
        UtilXML.agregarNodo(doc, e, "fecha", UtilXML.fechaATexto(fecha));
        UtilXML.agregarNodo(doc, e, "autor", autor);
        UtilXML.agregarNodo(doc, e, "accion", accion);
        UtilXML.agregarNodo(doc, e, "detalle", detalle);
        return e;
    }

    @Override
    public void fromXML(Element e) {
        this.id = e.getAttribute("id");
        this.codigoTicket = UtilXML.leerNodo(e, "codigoTicket");
        this.fecha = UtilXML.leerFecha(e, "fecha");
        this.autor = UtilXML.leerNodo(e, "autor");
        this.accion = UtilXML.leerNodo(e, "accion");
        this.detalle = UtilXML.leerNodo(e, "detalle");
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCodigoTicket() { return codigoTicket; }
    public void setCodigoTicket(String codigoTicket) { this.codigoTicket = codigoTicket; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }

    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }

    @Override
    public String toString() {
        return id + " | " + codigoTicket + " | " + accion + " | " + detalle;
    }
}
