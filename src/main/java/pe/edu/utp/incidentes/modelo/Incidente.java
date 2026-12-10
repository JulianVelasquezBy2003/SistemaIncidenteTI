package pe.edu.utp.incidentes.modelo;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Ticket de Incidente: Falla de hardware, redes o software Hereda de
 * TicketSoporte. los incidentes críticos calculan una penalización por los
 * minutos que el servicio estuvo fuera de operación
 * @author Julian
 */
public class Incidente extends Ticket {

    //------------------- ATRIBUTOS -------------------
    // Tarifa de penalización (soles por minuto fuera de servicio) para incidentes críticos
    public static final double TARIFA_PENALIZACION_POR_MINUTO = 5.0;
    private CategoriaIncidente categoria;
    private boolean critico;
    private int minutosFueraServicio;

    //------------------- CONSTRUCTORES -------------------
    public Incidente() {
        super();
    }

    // Crea un incidente nuevo. Si es crítico, la prioridad se fuerza a ALTA para que no exista un incidente crítico con urgencia baja
    public Incidente(String codigo, String titulo, String descripcion, Prioridad prioridad, String idSolicitante, CategoriaIncidente categoria, boolean critico) {
        super(codigo, titulo, descripcion, critico ? Prioridad.ALTA : prioridad, idSolicitante);
        this.categoria = categoria;
        this.critico = critico;
        this.minutosFueraServicio = 0;
    }

    //------------------- GETTERS & SETTERS -------------------
    public CategoriaIncidente getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaIncidente categoria) {
        this.categoria = categoria;
    }
    
    // Marca el incidente como crítico (y sube su prioridad a ALTA) o lo desmarca
    public void setCritico(boolean critico) {
        this.critico = critico;
        if (critico) {
            setPrioridad(Prioridad.ALTA);
        }
    }

    public int getMinutosFueraServicio() {
        return minutosFueraServicio;
    }

    public void setMinutosFueraServicio(int minutosFueraServicio) {
        if (minutosFueraServicio < 0) {
            throw new IllegalArgumentException("Los minutos no pueden ser negativos.");
        }
        this.minutosFueraServicio = minutosFueraServicio;
    }

    //------------------- METODOS -------------------
    
    // Si el incidente es crítico, la penalización es minutos x tarifa; si no, es 0
    public double calcularPenalizacion() {
        return critico ? minutosFueraServicio * TARIFA_PENALIZACION_POR_MINUTO : 0.0;
    }
    
    public boolean isCritico() {
        return critico;
    }

    // Tiempo estimado según la prioridad; un incidente crítico se atiende en la mitad
    @Override
    public int calcularTiempoEstimadoResolucion() {
        int horas = switch (getPrioridad()) {
            case ALTA ->  4;
            case MEDIA -> 8;
            case BAJA -> 24;
        };
        return critico ? Math.max(1, horas / 2) : horas;
    }

    @Override
    public String generarReporteEspecifico() {
        return String.format("INCIDENTE | Categoría: %s | Crítico: %s | Fuera de servicio: %d min | Penalización: S/ %.2f",
                categoria, critico ? "Sí" : "No", minutosFueraServicio, calcularPenalizacion());
    }

    @Override
    public Element toXML(Document doc) {
        Element e = super.toXML(doc);
        agregarCampo(doc, e, "categoria", categoria == null ? "" : categoria.name());
        agregarCampo(doc, e, "critico", String.valueOf(critico));
        agregarCampo(doc, e, "minutosFueraServicio", String.valueOf(minutosFueraServicio));
        return e;
    }

    @Override
    public void fromXML(Element e) {
        super.fromXML(e);
        String cat = ValidacionXML.leerNodo(e, "categoria");
        this.categoria = cat.isEmpty() ? null : CategoriaIncidente.valueOf(cat);
        this.critico = ValidacionXML.leerBoolean(e, "critico");
        this.minutosFueraServicio = ValidacionXML.leerInt(e, "minutosFueraServicio");
    }

}
