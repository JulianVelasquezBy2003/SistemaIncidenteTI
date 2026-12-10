package pe.edu.utp.incidentes.modelo;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import pe.edu.utp.incidentes.interfaces.IXMLExportable;

/**
 * Clase base de todos los usuarios del sistema (solicitantes, técnicos y
 * administradores) Guarda los datos comunes y las credenciales
 * @author Julian
 */
public class Persona implements IXMLExportable {

    //------------------- ATRIBUTOS -------------------
    private String id;
    private String nombre;
    private String usuario;
    private String contrasena;
    private String correo;
    private Rol rol;

    //------------------- CONSTRUCTORES -------------------
    public Persona() {
    }

    public Persona(String id, String nombre, String usuario, String contrasena, String correo, Rol rol) {
        this.id = id;
        this.nombre = nombre;
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.correo = correo;
        this.rol = rol;
    }

    //------------------- GETTERS & SETTERS -------------------
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
    
    //------------------- METODOS -------------------
    // Valida las credenciales ingresadas en el login
    public boolean validarCredenciales(String usuario, String contrasena) {
        return this.usuario != null
                && this.contrasena != null
                && this.usuario.equals(usuario)
                && this.contrasena.equals(contrasena);
    }

    @Override
    public String toString() {
        return nombre;
    }

    // Convierte la persona en un elemento XML
    @Override
    public Element toXML(Document doc) {
        Element e = doc.createElement("persona");
        e.setAttribute("tipo", getClass().getSimpleName());
        e.setAttribute("id", id == null ? "" : id);
        ValidacionXML.agregarNodo(doc, e, "nombre", nombre);
        ValidacionXML.agregarNodo(doc, e, "usuario", usuario);
        ValidacionXML.agregarNodo(doc, e, "contrasena", contrasena);
        ValidacionXML.agregarNodo(doc, e, "correo", correo);
        ValidacionXML.agregarNodo(doc, e, "rol", rol == null ? "" : rol.name());
        return e;
    }

    // Carga los datos comunes desde un elemento XML
    @Override
    public void fromXML(Element e) {
        this.id = e.getAttribute("id");
        this.nombre = ValidacionXML.leerNodo(e, "nombre");
        this.usuario = ValidacionXML.leerNodo(e, "usuario");
        this.contrasena = ValidacionXML.leerNodo(e, "contrasena");
        this.correo = ValidacionXML.leerNodo(e, "correo");
        String valorRol = ValidacionXML.leerNodo(e, "rol");
        this.rol = valorRol.isEmpty() ? null : Rol.valueOf(valorRol);
    }
}
