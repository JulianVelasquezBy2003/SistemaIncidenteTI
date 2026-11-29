package pe.edu.utp.incidentes.modelo;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Técnico de soporte con una especialidad y un contador de carga de trabajo
 * (tickets activos asignados)
 *
 * @author Julian
 */
public class TecnicoSoporte extends Persona {

    private Especialidad especialidad;
    private int cargaActual;

    //Constructor vacío, usado al reconstruir el técnico desde XML
    public TecnicoSoporte() {
    }

    public TecnicoSoporte(String id, String nombre, String usuario, String contrasena, String correo, Especialidad especialidad) {
        super(id, nombre, usuario, contrasena, correo, Rol.TECNICO);
        this.especialidad = especialidad;
        this.cargaActual = 0;
    }

    // Suma un ticket a la carga del técnico (al asignarle un caso)
    public void incrementarCarga() {
        cargaActual++;
    }

    // Resta un ticket a la carga (al resolver o reasignar). Nunca baja de 0
    public void disminuirCarga() {
        if (cargaActual > 0) {
            cargaActual--;
        }
    }

    @Override
    public Element toXML(Document doc) {
        Element e = super.toXML(doc);
        UtilXML.agregarNodo(doc, e, "especialidad", especialidad == null ? "" : especialidad.name());
        UtilXML.agregarNodo(doc, e, "cargaActual", String.valueOf(cargaActual));
        return e;
    }

    @Override
    public void fromXML(Element e) {
        super.fromXML(e);
        String esp = UtilXML.leerNodo(e, "especialidad");
        this.especialidad = esp.isEmpty() ? null : Especialidad.valueOf(esp);
        this.cargaActual = UtilXML.leerInt(e, "cargaActual");
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(Especialidad especialidad) {
        this.especialidad = especialidad;
    }

    public int getCargaActual() {
        return cargaActual;
    }

    public void setCargaActual(int cargaActual) {
        this.cargaActual = Math.max(0, cargaActual);
    }
}
