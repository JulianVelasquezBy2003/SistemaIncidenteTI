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
 * Clase base de todos los requerimientos (Incidente, SolicitudServicio y
 * SolicitudCambio) Las clases hijas Implementa IXMLExportable (persistencia) e IEscalonable
 * @author Julian
 */
public abstract class Ticket implements IXMLExportable, IEscalonable {

    // Límites de SLA en horas por prioridad, compartidos por todos los tickets.
    // Valores iniciales: ALTA 4 h, MEDIA 24 h, BAJA 72 h
    private static final Map<Prioridad, Integer> LIMITES_SLA = new EnumMap<>(Prioridad.class);

    static {
        LIMITES_SLA.put(Prioridad.ALTA, 4);
        LIMITES_SLA.put(Prioridad.MEDIA, 24);
        LIMITES_SLA.put(Prioridad.BAJA, 72);
    }

    //------------------- ATRIBUTOS -------------------
    private String codigo;
    private String titulo;
    private String descripcion;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaResolucion;
    private EstadoTicket estado;
    private Prioridad prioridad;
    private String idSolicitante;
    private String idTecnico;
    private String solucion;
    private final List<NotaHistorial> historial = new ArrayList<>();

    //------------------- CONSTRUCTORES -------------------
    protected Ticket() {
        this.estado = EstadoTicket.ABIERTO;
        this.prioridad = Prioridad.BAJA;
        this.idTecnico = "";
        this.solucion = "";
    }

    // Crea un ticket nuevo: ABIERTO, sin técnico y con la fecha actual
    protected Ticket(String codigo, String titulo, String descripcion, Prioridad prioridad, String idSolicitante) {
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
    
     //------------------- GETTERS & SETTERS -------------------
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

    //------------------- METODOS ABSTRACTOS -------------------
    // Tiempo estimado de resolución, en horas, según del tipo de ticket
    public abstract int calcularTiempoEstimadoResolucion();
    // Texto de reporte con los datos propios del tipo de ticket
    public abstract String generarReporteEspecifico();
    // ejecuta antes de cambiar de estado y lanza IllegalStateException si el cambio no está permitido
    protected void validarReglasPropias(EstadoTicket nuevo) {
    }

    //------------------- METODOS -------------------
  
    //------------------- CONFIGURACION SLA -------------------
    // Limite de SLA (horas) de una prioridad
    public static int getLimiteHoras(Prioridad prioridad) {
        return LIMITES_SLA.get(prioridad);
    }

    // Cambia el limite de SLA de una prioridad
    public static void setLimiteHoras(Prioridad prioridad, int horas) {
        if (horas <= 0) {
            throw new IllegalArgumentException("El limite debe ser mayor que cero.");
        }
        LIMITES_SLA.put(prioridad, horas);
    }


    //------------------- GESTION DE TIEMPO Y ESTADO -------------------
    // Horas transcurridas desde la creacion hasta la resolucion
    public long calcularHorasTranscurridas() {
        LocalDateTime fin = (fechaResolucion != null) ? fechaResolucion : LocalDateTime.now();
        return Duration.between(fechaCreacion, fin).toHours();
    }

    // Indica si el ticket ya fue resuelto o cerrado
    public boolean isResuelto() {
        return estado == EstadoTicket.RESUELTO || estado == EstadoTicket.CERRADO;
    }

    // Cambia el estado del ticket y registra la fecha de resolucion
    public void cambiarEstado(EstadoTicket nuevo) {
        if (nuevo == null || nuevo == estado) {
            return;
        }
        if (estado == EstadoTicket.CERRADO) {
            throw new IllegalStateException("El ticket ya esta cerrado y no admite cambios.");
        }
        if (nuevo == EstadoTicket.CERRADO && estado != EstadoTicket.RESUELTO) {
            throw new IllegalStateException("Solo se puede cerrar un ticket que este resuelto.");
        }
        validarReglasPropias(nuevo);
        this.estado = nuevo;
        if (nuevo == EstadoTicket.RESUELTO && fechaResolucion == null) {
            this.fechaResolucion = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        }
    }

    //------------------- HISTORIAL -------------------
    // Agrega una nota tecnica al historial con la fecha actual
    public void agregarNota(String autor, String texto) {
        if (autor == null || autor.isBlank() || texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El autor y el texto son obligatorios.");
        }
        historial.add(new NotaHistorial(autor, texto));
    }

    //------------------- INTERFAZ IEscalonable -------------------
    // Comprueba si el ticket excede su limite de tiempo
    @Override
    public boolean excedeTiempoLimite() {
        return !isResuelto() && calcularHorasTranscurridas() > getLimiteHoras(prioridad);
    }

    // Escala el ticket y aumenta su prioridad a ALTA
    @Override
    public void escalar() {
        if (isResuelto()) {
            throw new IllegalStateException("No se puede escalar un ticket resuelto o cerrado.");
        }
        cambiarEstado(EstadoTicket.ESCALADO);
        this.prioridad = Prioridad.ALTA;
    }


    //------------------- REPORTES -------------------
    // Resumen comun y datos especificos del tipo de ticket
    public String generarReporte() {
        return codigo + " | " + titulo + " | " + estado + " | " + prioridad + " | " + generarReporteEspecifico();
    }

    //------------------- PERSISTENCIA XML -------------------
    // Metodo auxiliar para agregar campos propios de los tickets hijos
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

    // Convierte el ticket a XML
    @Override
    public Element toXML(Document doc) {
        Element e = doc.createElement("ticket");
        e.setAttribute("tipo", getClass().getSimpleName());
        e.setAttribute("codigo", codigo);
        ValidacionXML.agregarNodo(doc, e, "titulo", titulo);
        ValidacionXML.agregarNodo(doc, e, "descripcion", descripcion);
        ValidacionXML.agregarNodo(doc, e, "fechaCreacion", ValidacionXML.fechaATexto(fechaCreacion));
        ValidacionXML.agregarNodo(doc, e, "fechaResolucion", ValidacionXML.fechaATexto(fechaResolucion));
        ValidacionXML.agregarNodo(doc, e, "estado", estado.name());
        ValidacionXML.agregarNodo(doc, e, "prioridad", prioridad.name());
        ValidacionXML.agregarNodo(doc, e, "idSolicitante", idSolicitante);
        ValidacionXML.agregarNodo(doc, e, "idTecnico", idTecnico);
        ValidacionXML.agregarNodo(doc, e, "solucion", solucion);
        Element nodoHistorial = doc.createElement("historial");
        for (NotaHistorial nota : historial) {
            nodoHistorial.appendChild(nota.toXML(doc));
        }
        e.appendChild(nodoHistorial);
        return e;
    }

    // Recupera los datos del ticket desde XML
    @Override
    public void fromXML(Element e) {
        this.codigo = e.getAttribute("codigo");
        this.titulo = ValidacionXML.leerNodo(e, "titulo");
        this.descripcion = ValidacionXML.leerNodo(e, "descripcion");
        this.fechaCreacion = ValidacionXML.leerFecha(e, "fechaCreacion");
        this.fechaResolucion = ValidacionXML.leerFecha(e, "fechaResolucion");
        this.estado = EstadoTicket.valueOf(ValidacionXML.leerNodo(e, "estado"));
        this.prioridad = Prioridad.valueOf(ValidacionXML.leerNodo(e, "prioridad"));
        this.idSolicitante = ValidacionXML.leerNodo(e, "idSolicitante");
        this.idTecnico = ValidacionXML.leerNodo(e, "idTecnico");
        this.solucion = ValidacionXML.leerNodo(e, "solucion");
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

    //------------------- REPRESENTACION DEL OBJETO -------------------
    @Override
    public String toString() {
        return codigo + " - " + titulo;
    }
}
