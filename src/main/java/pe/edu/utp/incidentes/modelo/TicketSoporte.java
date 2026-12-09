package pe.edu.utp.incidentes.modelo;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import pe.edu.utp.incidentes.interfaces.IEscalonable;
import pe.edu.utp.incidentes.interfaces.IXMLExportable;

/**
 * Clase base de todos los requerimientos de soporte (Incidente,
 * SolicitudServicio y SolicitudCambio) Las clases hijas definen sus propias
 * políticas de atención Implementa IXMLExportable (persistencia) e IEscalonable
 * (SLA)
 *
 * @author Julian
 */
public abstract class TicketSoporte implements IXMLExportable, IEscalonable {

    // Límites de SLA en horas por prioridad, compartidos por todos los tickets.
    // Valores iniciales: ALTA 4 h, MEDIA 24 h, BAJA 72 h (se pueden cambiar en FormSLA)
    private static final Map<Prioridad, Integer> LIMITES_SLA = new EnumMap<>(Prioridad.class);

    static {
        LIMITES_SLA.put(Prioridad.ALTA, 4);
        LIMITES_SLA.put(Prioridad.MEDIA, 24);
        LIMITES_SLA.put(Prioridad.BAJA, 72);
    }

    // Datos comunes
    private String codigo;
    private String titulo;
    private String descripcion;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaResolucion;   // null mientras no se resuelva
    private EstadoTicket estado;
    private Prioridad prioridad;
    private String idSolicitante;
    private String idTecnico;                // vacío si aún no se asigna
    private String solucion;
    private final List<NotaHistorial> historial = new ArrayList<>();

    // Constructor vacío, usado al reconstruir el ticket desde XML
    protected TicketSoporte() {
        this.estado = EstadoTicket.ABIERTO;
        this.prioridad = Prioridad.BAJA;
        this.idTecnico = "";
        this.solucion = "";
    }

    // Crea un ticket nuevo: nace ABIERTO, sin técnico y con la fecha actual
    protected TicketSoporte(String codigo, String titulo, String descripcion, Prioridad prioridad, String idSolicitante) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.prioridad = prioridad;
        this.idSolicitante = idSolicitante;
        this.fechaCreacion = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        this.estado = EstadoTicket.ABIERTO;
        this.idTecnico = "";
        this.solucion = "";
    }

    // Métodos abstractos
    // Tiempo estimado de resolución, en horas, según del tipo de ticket
    public abstract int calcularTiempoEstimadoResolucion();

    // Texto de reporte con los datos propios del tipo de ticket
    public abstract String generarReporteEspecifico();

    // ejecuta antes de cambiar de estado y lanza IllegalStateException si el cambio no está permitido
    protected void validarReglasPropias(EstadoTicket nuevo) {
    }

    // Límite de SLA (horas) de una prioridad
    public static int getLimiteHoras(Prioridad prioridad) {
        return LIMITES_SLA.get(prioridad);
    }

    // Cambia el límite de SLA (horas) de una prioridad. Debe ser mayor que cero
    public static void setLimiteHoras(Prioridad prioridad, int horas) {
        if (horas <= 0) {
            throw new IllegalArgumentException("El límite debe ser mayor que cero.");
        }
        LIMITES_SLA.put(prioridad, horas);
    }

    // Horas transcurridas desde la creación hasta la resolución
    public long calcularHorasTranscurridas() {
        LocalDateTime fin = (fechaResolucion != null) ? fechaResolucion : LocalDateTime.now();
        return Duration.between(fechaCreacion, fin).toHours();
    }

    // Indica si el ticket ya fue resuelto o cerrado (se usa en filtros con lambdas)
    public boolean isResuelto() {
        return estado == EstadoTicket.RESUELTO || estado == EstadoTicket.CERRADO;
    }

    // Cambia el estado aplicando las reglas generales y las propias del tipo Al pasar a RESUELTO registra la fecha de resolución
    public void cambiarEstado(EstadoTicket nuevo) {
        if (nuevo == null || nuevo == estado) {
            return;
        }
        if (estado == EstadoTicket.CERRADO) {
            throw new IllegalStateException("El ticket ya está cerrado y no admite cambios.");
        }
        if (nuevo == EstadoTicket.CERRADO && estado != EstadoTicket.RESUELTO) {
            throw new IllegalStateException("Solo se puede cerrar un ticket que esté resuelto.");
        }
        validarReglasPropias(nuevo);
        this.estado = nuevo;
        if (nuevo == EstadoTicket.RESUELTO && fechaResolucion == null) {
            this.fechaResolucion = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        }
    }

    // Agrega una nota técnica al historial con la fecha actual
    public void agregarNota(String autor, String texto) {
        if (autor == null || autor.isBlank() || texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El autor y el texto son obligatorios.");
        }
        historial.add(new NotaHistorial(autor, texto));
    }

    // Resumen común + datos específicos del tipo (usa polimorfismo)
    public String generarReporte() {
        return codigo + " | " + titulo + " | " + estado + " | " + prioridad + " | " + generarReporteEspecifico();
    }

    
    
    // IEscalonable
    
<<<<<<< HEAD
    // Un ticket sin resolver excede su límite si alcanzó o superó las horas de su prioridad (mismo criterio que ServicioSLA)
    @Override
    public boolean excedeTiempoLimite() {
        return !isResuelto() && calcularHorasTranscurridas() >= getLimiteHoras(prioridad);
=======
    // Un ticket sin resolver excede su límite si superó las horas de su prioridad
    @Override
    public boolean excedeTiempoLimite() {
        return !isResuelto() && calcularHorasTranscurridas() > getLimiteHoras(prioridad);
>>>>>>> 1c68ddd41e8f2aa4d7db70195ed7f371d9a170c3
    }

    //  Escala el ticket: pasa a ESCALADO y sube la prioridad a ALTA
    @Override
    public void escalar() {
        if (isResuelto()) {
            throw new IllegalStateException("No se puede escalar un ticket resuelto o cerrado.");
        }
        cambiarEstado(EstadoTicket.ESCALADO);
        this.prioridad = Prioridad.ALTA;
    }

    
    
    // Persistencia XML
    
    // Crea el elemento Ticket; con los atributos tipo y codigo, los datos comunes y el historial
    @Override
    public Element toXML(Document doc) {
        Element e = doc.createElement("ticket");
        e.setAttribute("tipo", getClass().getSimpleName());
        e.setAttribute("codigo", codigo);
        UtilXML.agregarNodo(doc, e, "titulo", titulo);
        UtilXML.agregarNodo(doc, e, "descripcion", descripcion);
        UtilXML.agregarNodo(doc, e, "fechaCreacion", UtilXML.fechaATexto(fechaCreacion));
        UtilXML.agregarNodo(doc, e, "fechaResolucion", UtilXML.fechaATexto(fechaResolucion));
        UtilXML.agregarNodo(doc, e, "estado", estado.name());
        UtilXML.agregarNodo(doc, e, "prioridad", prioridad.name());
        UtilXML.agregarNodo(doc, e, "idSolicitante", idSolicitante);
        UtilXML.agregarNodo(doc, e, "idTecnico", idTecnico);
        UtilXML.agregarNodo(doc, e, "solucion", solucion);

        Element nodoHistorial = doc.createElement("historial");
        for (NotaHistorial nota : historial) {
            nodoHistorial.appendChild(nota.toXML(doc));
        }
        e.appendChild(nodoHistorial);
        return e;
    }

    // Carga los datos comunes y el historial desde un elemento XML
    @Override
    public void fromXML(Element e) {
        this.codigo = e.getAttribute("codigo");
        this.titulo = UtilXML.leerNodo(e, "titulo");
        this.descripcion = UtilXML.leerNodo(e, "descripcion");
        this.fechaCreacion = UtilXML.leerFecha(e, "fechaCreacion");
        this.fechaResolucion = UtilXML.leerFecha(e, "fechaResolucion");
        this.estado = EstadoTicket.valueOf(UtilXML.leerNodo(e, "estado"));
        this.prioridad = Prioridad.valueOf(UtilXML.leerNodo(e, "prioridad"));
        this.idSolicitante = UtilXML.leerNodo(e, "idSolicitante");
        this.idTecnico = UtilXML.leerNodo(e, "idTecnico");
        this.solucion = UtilXML.leerNodo(e, "solucion");

        historial.clear();
         NodeList nodos = e.getElementsByTagName("historial");
        if (nodos.getLength() > 0) {
            Element contenedor = (Element) nodos.item(0);
            NodeList notas = contenedor.getElementsByTagName("nota");
            for (int i = 0; i < notas.getLength(); i++) {
                NotaHistorial nota = new NotaHistorial();
                nota.fromXML((Element) notas.item(i));
                historial.add(nota);
            }
        }
    }

    // Agrega un nodo propio del tipo de ticket, ubicándolo antes del historial para que quede siempre al final del elemento
    protected static void agregarCampo(Document doc, Element ticket, String nombre, String valor) {
        Element hijo = doc.createElement(nombre);
        hijo.setTextContent(valor == null ? "" : valor);
        NodeList historiales = ticket.getElementsByTagName("historial");
        if (historiales.getLength() > 0) {
            ticket.insertBefore(hijo, historiales.item(0));
        } else {
            ticket.appendChild(hijo);
        }
    }

    
    
    // GETTERS & SETTERS
    
    // Nombre de la clase concreta (Incidente, SolicitudServicio, SolicitudCambio)
    public String getTipo() {
        return getClass().getSimpleName();
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaResolucion() {
        return fechaResolucion;
    }

    public EstadoTicket getEstado() {
        return estado;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Prioridad prioridad) {
        this.prioridad = prioridad;
    }

    public String getIdSolicitante() {
        return idSolicitante;
    }

    public void setIdSolicitante(String idSolicitante) {
        this.idSolicitante = idSolicitante;
    }

    public String getIdTecnico() {
        return idTecnico;
    }

    public void setIdTecnico(String idTecnico) {
        this.idTecnico = (idTecnico == null) ? "" : idTecnico;
    }

    public String getSolucion() {
        return solucion;
    }

    public void setSolucion(String solucion) {
        this.solucion = (solucion == null) ? "" : solucion;
    }

    // para agregar notas se usa agregarNota()
    public List<NotaHistorial> getHistorial() {
        return Collections.unmodifiableList(historial);
    }

    @Override
    public String toString() {
        return codigo + " - " + titulo;
    }
}
