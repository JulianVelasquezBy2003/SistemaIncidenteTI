package pe.edu.utp.incidentes.modelo;

import java.time.LocalDateTime;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Hereda de Ticket, exige una evaluación de riesgos, un plan de rollback, 
 * una ventana de mantenimiento, y no puede ejecutarse hasta ser aprobada
 * @author Julian
 */
public class SolicitudCambio extends Ticket {

    //------------------- ATRIBUTOS -------------------
    private NivelRiesgo nivelRiesgo;
    private String planRollback;
    private LocalDateTime ventanaMantenimiento;
    private boolean aprobado;

    //------------------- CONSTRUCTORES -------------------
    public SolicitudCambio() {
        super();
        this.planRollback = "";

    }
    
    // Crea una solicitud de cambio nueva, pendiente de aprobación
    public SolicitudCambio(String codigo, String titulo, String descripcion, Prioridad prioridad,
            String idSolicitante, NivelRiesgo nivelRiesgo, String planRollback, LocalDateTime ventanaMantenimiento) {

        super(codigo, titulo, descripcion, prioridad, idSolicitante);
        this.nivelRiesgo = nivelRiesgo;
        this.planRollback = (planRollback == null) ? "" : planRollback;
        this.ventanaMantenimiento = ventanaMantenimiento;
        this.aprobado = false;
    }

    //------------------- GETTERS & SETTERS -------------------
    public NivelRiesgo getNivelRiesgo() {
        return nivelRiesgo;
    }

    public void setNivelRiesgo(NivelRiesgo nivelRiesgo) {
        this.nivelRiesgo = nivelRiesgo;
    }

    public String getPlanRollback() {
        return planRollback;
    }

    public void setPlanRollback(String planRollback) {
        this.planRollback = (planRollback == null) ? "" : planRollback;
    }

    public LocalDateTime getVentanaMantenimiento() {
        return ventanaMantenimiento;
    }

    public void setVentanaMantenimiento(LocalDateTime ventanaMantenimiento) {
        this.ventanaMantenimiento = ventanaMantenimiento;
    }

     //------------------- METODOS -------------------
    public boolean isAprobado() {
        return aprobado;
    }

    // Indica si el cambio tiene un plan de rollback escrito
    public boolean tienePlanRollback() {
        return planRollback != null && !planRollback.isBlank();
    }

    // Evalúa el riesgo según el nivel y la existencia del plan de rollback
    public String evaluarRiesgo() {
        if (!tienePlanRollback()) {
            return "No evaluable: falta el plan de rollback.";
        }
        if (nivelRiesgo == null) {
            return "No evaluable: falta definir el nivel de riesgo.";
        }
        return switch (nivelRiesgo) {
            case BAJO -> "Riesgo bajo: puede ejecutarse en la ventana programada.";
            case MEDIO -> "Riesgo medio: requiere supervisión durante la ventana.";
            case ALTO -> "Riesgo alto: requiere aprobación y personal de respaldo.";
        };
    }

    // Aprueba el cambio para que pueda ejecutarse
    public void aprobar() {
        this.aprobado = true;
    }

    // Sin aprobación ni plan de rollback no se puede pasar a EN_PROCESO
    @Override
    protected void validarReglasPropias(EstadoTicket nuevo) {
        if (nuevo == EstadoTicket.EN_PROCESO) {
            if (!aprobado) {
                throw new IllegalStateException("El cambio debe estar aprobado.");
            }
            if (!tienePlanRollback()) {
                throw new IllegalStateException("El cambio necesita un plan de rollback.");
            }
            if (ventanaMantenimiento == null) {
                throw new IllegalStateException("Debe definir una ventana de mantenimiento.");
            }
        }
    }

    // El tiempo estimado crece con el nivel de riesgo
    @Override
    public int calcularTiempoEstimadoResolucion() {
        if (nivelRiesgo == null) {
            return 0;
        }
        return switch (nivelRiesgo) {
            case BAJO -> 24;
            case MEDIO -> 48;
            case ALTO -> 72;
        };
    }

    @Override
    public String generarReporteEspecifico() {
        return String.format("SOLICITUD DE CAMBIO | Riesgo: %s | Ventana: %s | Aprobado: %s | Rollback: %s",
                nivelRiesgo,
                ventanaMantenimiento == null ? "(sin definir)" : ValidacionXML.fechaATexto(ventanaMantenimiento).replace('T', ' '),
                aprobado ? "Sí" : "No",
                tienePlanRollback() ? planRollback : "(sin plan)");
    }

    @Override
    public Element toXML(Document doc) {
        Element e = super.toXML(doc);
        agregarCampo(doc, e, "nivelRiesgo", nivelRiesgo == null ? "" : nivelRiesgo.name());
        agregarCampo(doc, e, "planRollback", planRollback);
        agregarCampo(doc, e, "ventanaMantenimiento", ValidacionXML.fechaATexto(ventanaMantenimiento));
        agregarCampo(doc, e, "aprobado", String.valueOf(aprobado));
        return e;
    }

    @Override
    public void fromXML(Element e) {
        super.fromXML(e);
        String riesgo = ValidacionXML.leerNodo(e, "nivelRiesgo");
        this.nivelRiesgo = riesgo.isEmpty() ? NivelRiesgo.BAJO : NivelRiesgo.valueOf(riesgo);
        this.planRollback = ValidacionXML.leerNodo(e, "planRollback");
        this.ventanaMantenimiento = ValidacionXML.leerFecha(e, "ventanaMantenimiento");
        this.aprobado = ValidacionXML.leerBoolean(e, "aprobado");
    }
}
