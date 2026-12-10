package pe.edu.utp.incidentes.modelo;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Solicitud de aprovisionamiento de accesos, creación de cuentas o instalación
 * de software estándar. Hereda de TicketSoporte, no puede atenderse ni
 * resolverse hasta que la jefatura lo valide
 * @author Julian
 */
public class SolicitudServicio extends Ticket {

    //------------------- ATRIBUTOS -------------------
    // Horas de una atención estándar de servicio
    private static final int HORAS_ATENCION_ESTANDAR = 24;
    private boolean aprobadaPorJefatura;
    private String jefeAprobador;

    //------------------- CONSTRUCTORES -------------------
    // Constructor vacío, usado al reconstruir el ticket desde XML
    public SolicitudServicio() {
        super();
        this.jefeAprobador = "";
    }

    // Crea una solicitud nueva, pendiente de aprobación del jefe indicado
    public SolicitudServicio(String codigo, String titulo, String descripcion, Prioridad prioridad, String idSolicitante, String jefeAprobador) {
        super(codigo, titulo, descripcion, prioridad, idSolicitante);
        this.jefeAprobador = (jefeAprobador == null) ? "" : jefeAprobador;
        this.aprobadaPorJefatura = false;
    }

    //------------------- GETTERS & SETTERS -------------------
    public String getJefeAprobador() {
        return jefeAprobador;
    }

    public void setJefeAprobador(String jefeAprobador) {
        this.jefeAprobador = (jefeAprobador == null) ? "" : jefeAprobador;
    }

    //------------------- METODOS -------------------
    public boolean isAprobadaPorJefatura() {
        return aprobadaPorJefatura;
    }
    
    // Registra la aprobación de la jefatura y el nombre de quien aprobó
    public void validarAprobacion(String jefe) {
        if (jefe == null || jefe.isBlank()) {
            throw new IllegalArgumentException("Debe indicar quién aprueba la solicitud.");
        }
        aprobadaPorJefatura = true;
        jefeAprobador = jefe;
    }

    // Sin aprobación no se puede pasar a EN_PROCESO ni a RESUELTO
    @Override
    protected void validarReglasPropias(EstadoTicket nuevo) {
        boolean avanza = (nuevo == EstadoTicket.EN_PROCESO || nuevo == EstadoTicket.RESUELTO);
        if (avanza && !aprobadaPorJefatura) {
            throw new IllegalStateException("La solicitud de servicio requiere la validación de la jefatura antes de atenderse.");
        }
    }

    // Atención estándar; si aún no fue aprobada se suma el tiempo de espera de la aprobación
    @Override
    public int calcularTiempoEstimadoResolucion() {
        return aprobadaPorJefatura ? HORAS_ATENCION_ESTANDAR : HORAS_ATENCION_ESTANDAR * 2;
    }

    @Override
    public String generarReporteEspecifico() {
        return String.format("SOLICITUD DE SERVICIO | Jefe aprobador: %s | Aprobada: %s",
                jefeAprobador.isEmpty() ? "(sin definir)" : jefeAprobador,
                aprobadaPorJefatura ? "Sí" : "No");
    }

    @Override
    public Element toXML(Document doc) {
        Element e = super.toXML(doc);
        agregarCampo(doc, e, "aprobadaPorJefatura", String.valueOf(aprobadaPorJefatura));
        agregarCampo(doc, e, "jefeAprobador", jefeAprobador);
        return e;
    }

    @Override
    public void fromXML(Element e) {
        super.fromXML(e);
        this.aprobadaPorJefatura = ValidacionXML.leerBoolean(e, "aprobadaPorJefatura");
        this.jefeAprobador = ValidacionXML.leerNodo(e, "jefeAprobador");
    }
}
