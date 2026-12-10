package pe.edu.utp.incidentes.modelo;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import pe.edu.utp.incidentes.interfaces.IXMLExportable;

/**
 * Nota técnica de avance asociada a un ticket. Un ticket tiene de 0 a muchas notas (composición).
 *
 * @author Julian
 */
public class NotaHistorial implements IXMLExportable {

    private LocalDateTime fecha;
    private String autor;
    private String texto;

    /** Constructor vacío, usado al reconstruir la nota desde XML. */
    public NotaHistorial() {
    }

    /** Crea una nota con la fecha y hora actuales. */
    public NotaHistorial(String autor, String texto) {
        this.fecha = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        this.autor = autor;
        this.texto = texto;
    }

    @Override
    public Element toXML(Document doc) {
        Element e = doc.createElement("nota");
        e.setAttribute("fecha", ValidacionXML.fechaATexto(fecha));
        e.setAttribute("autor", autor == null ? "" : autor);
        e.setTextContent(texto == null ? "" : texto);
        return e;
    }

    @Override
    public void fromXML(Element e) {
        this.fecha = ValidacionXML.textoAFecha(e.getAttribute("fecha"));
        this.autor = e.getAttribute("autor");
        this.texto = e.getTextContent().trim();
    }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }

    @Override
    public String toString() {
        return ValidacionXML.fechaATexto(fecha).replace('T', ' ') + " [" + autor + "] " + texto;
    }
}
