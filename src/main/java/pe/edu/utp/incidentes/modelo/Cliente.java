package pe.edu.utp.incidentes.modelo;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Solicitante del servicio de TI (estudiante, docente o administrativo). Hereda
 * los datos y la persistencia de Persona
 *
 * @author Julian
 */
public class Cliente extends Persona {

    private TipoCliente tipoCliente;

    // Constructor vacío, usado al reconstruir el cliente desde XML
    public Cliente() {
    }

    public Cliente(String id, String nombre, String usuario, String contrasena, String correo, TipoCliente tipoCliente) {
        super(id, nombre, usuario, contrasena, correo, Rol.SOLICITANTE);
        this.tipoCliente = tipoCliente;
    }

    @Override
    public Element toXML(Document doc) {
        Element e = super.toXML(doc);          // datos comunes
        UtilXML.agregarNodo(doc, e, "tipoCliente", tipoCliente == null ? "" : tipoCliente.name());
        return e;
    }

    @Override
    public void fromXML(Element e) {
        super.fromXML(e);
        String tipo = UtilXML.leerNodo(e, "tipoCliente");
        this.tipoCliente = tipo.isEmpty() ? null : TipoCliente.valueOf(tipo);
    }

    public TipoCliente getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(TipoCliente tipoCliente) {
        this.tipoCliente = tipoCliente;
    }
}
