package pe.edu.utp.incidentes.servicio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;

import pe.edu.utp.incidentes.modelo.Persona;
import pe.edu.utp.incidentes.modelo.Tecnico;
import pe.edu.utp.incidentes.modelo.Ticket;
import pe.edu.utp.incidentes.modelo.HistorialBitacora;
import pe.edu.utp.incidentes.modelo.EstadoTicket;
import pe.edu.utp.incidentes.modelo.Prioridad;

import pe.edu.utp.incidentes.repositorio.RepositorioTickets;
import pe.edu.utp.incidentes.persistencia.GestorXML;

/**
 * Clase principal de coordinacion del sistema. Administra tickets, personal, tecnicos, cola de atencion y bitacora.
 * @author Angela
 */
public class GestorSistema {

    //------------------- ATRIBUTOS -------------------
    private final RepositorioTickets<Ticket> tickets;
    private final RepositorioTickets<Persona> personal;
    private Queue<Ticket> colaAtencion;
    private final Map<String, Tecnico> tecnicos;
    private List<HistorialBitacora> bitacora;
    private final GestorXML gestorXML;

    //------------------- CONSTRUCTORES -------------------
    // Constructor principal
    public GestorSistema() {
        tickets = new RepositorioTickets<>(Ticket::getCodigo);
        personal = new RepositorioTickets<>(Persona::getId);
        colaAtencion = new PriorityQueue<>(crearComparadorTickets());
        tecnicos = new HashMap<>();
        bitacora = new ArrayList<>();
        gestorXML = new GestorXML();
    }

    // Constructor alternativo para utilizar rutas XML 
    public GestorSistema(GestorXML gestorXML) {
        this.tickets = new RepositorioTickets<>(Ticket::getCodigo);
        this.personal = new RepositorioTickets<>(Persona::getId);
        this.colaAtencion = new PriorityQueue<>(crearComparadorTickets());
        this.tecnicos = new HashMap<>();
        this.bitacora = new ArrayList<>();
        this.gestorXML = gestorXML;
    }

    //------------------- CONFIGURACION DE COLA -------------------
    // Define el orden de atencion: ALTA, MEDIA y BAJA. Si tienen igual prioridad, atiende el mas antiguo
    private Comparator<Ticket> crearComparadorTickets() {
        return Comparator.comparingInt((Ticket t)
                -> obtenerOrdenPrioridad(t.getPrioridad()))
                .thenComparing(Ticket::getFechaCreacion);
    }

    // Convierte la prioridad en un valor de orden
    private int obtenerOrdenPrioridad(Prioridad prioridad) {
        return switch (prioridad) {
            case ALTA -> 1;
            case MEDIA -> 2;
            case BAJA -> 3;
            default -> 4;
        };
    }

    // Construye la cola con los tickets pendientes
    public void construirColaAtencion() {
        colaAtencion = new PriorityQueue<>(crearComparadorTickets());
        for (Ticket ticket : tickets.listarTodos()) {
            if (ticket.getEstado() == EstadoTicket.ABIERTO || ticket.getEstado() == EstadoTicket.ESCALADO) {
                colaAtencion.offer(ticket);
            }
        }
    }

    // Devuelve el siguiente ticket de la cola
    public Ticket obtenerSiguienteTicket() {
        return colaAtencion.poll();
    }

    //------------------- INICIO Y CARGA DEL SISTEMA -------------------
    // Carga los archivos XML y llena las colecciones
    public void iniciar() throws Exception {
        recargar();
    }

    // Descarta los datos en memoria y vuelve a cargarlos desde XML
    public void recargar() throws Exception {
        List<Persona> personasCargadas = gestorXML.cargarPersonal();
        List<Ticket> ticketsCargados = gestorXML.cargarTickets();
        List<HistorialBitacora> bitacoraCargada = gestorXML.cargarBitacora();
        Map<Prioridad, Integer> limitesSLA = gestorXML.cargarLimitesSLA();
        personal.limpiar();
        tickets.limpiar();
        tecnicos.clear();
        
        for (Persona persona : personasCargadas) {
            personal.registrar(persona);
            if (persona instanceof Tecnico tecnico) {
                tecnicos.put(tecnico.getId(), tecnico);
            }
        }

        for (Ticket ticket : ticketsCargados) {
            tickets.registrar(ticket);
        }

        bitacora = bitacoraCargada;
        // Recupera los limites de SLA guardados en XML
        limitesSLA.forEach(Ticket::setLimiteHoras);
        construirColaAtencion();
    }

    //------------------- GESTION DE TICKETS -------------------
    // Genera codigos consecutivos sin repetir los existentes
    public String generarCodigoTicket() {
        int numero = 1;
        String codigo;

        do {
            codigo = String.format("TK-%04d", numero);
            numero++;
        } while (tickets.existe(codigo));
        return codigo;
    }

    // Registra un ticket nuevo
    public boolean registrarTicket(Ticket ticket) {
        if (ticket == null) {
            return false;
        }

        boolean registrado = tickets.registrar(ticket);
        if (registrado) {
            colaAtencion.offer(ticket);
            registrarEvento(
                    ticket.getCodigo(),
                    ticket.getIdSolicitante(),
                    "CREACION_TICKET",
                    "Se registro el ticket: " + ticket.getTitulo()
            );
        }
        return registrado;
    }

    // Busca un ticket por su codigo
    public Ticket buscarTicket(String codigo) {
        return tickets.buscarPorId(codigo);
    }

    // Devuelve una copia de los tickets
    public List<Ticket> listarTickets() {
        return tickets.listarTodos();
    }

    // Elimina un ticket y lo retira de la cola
    public boolean eliminarTicket(String codigo, String autor) {
        Ticket ticket = tickets.buscarPorId(codigo);
        if (ticket == null) {
            return false;
        }

        colaAtencion.remove(ticket);
        boolean eliminado = tickets.eliminar(codigo);
        if (eliminado) {
            registrarEvento(
                    codigo,
                    autor,
                    "ELIMINACION_TICKET",
                    "Se elimino el ticket: " + ticket.getTitulo()
            );
        }
        return eliminado;
    }

    //------------------- ASIGNACION DE TECNICOS -------------------
    // Asigna un tecnico a un ticket
    public boolean asignarTecnico(Ticket ticket, Tecnico tecnico) {
        if (ticket == null || tecnico == null) {
            return false;
        }
        if (!tickets.existe(ticket.getCodigo())) {
            return false;
        }
        if (!tecnicos.containsKey(tecnico.getId())) {
            return false;
        }
        // Evita asignar nuevamente un ticket que ya tiene tecnico
        if (ticket.getIdTecnico() != null
                && !ticket.getIdTecnico().isEmpty()) {
            return false;
        }
        // Primero cambia el estado para validar las reglas del ticket
        ticket.cambiarEstado(EstadoTicket.EN_PROCESO);
        ticket.setIdTecnico(tecnico.getId());
        tecnico.incrementarCarga();
        // Retira el ticket de la cola de pendientes
        colaAtencion.remove(ticket);
        registrarEvento(
                ticket.getCodigo(),
                tecnico.getNombre(),
                "ASIGNACION_TECNICO",
                "Ticket asignado al tecnico " + tecnico.getNombre()
        );
        return true;
    }

    // Busca un tecnico por su identificador
    public Tecnico buscarTecnico(String id) {
        return tecnicos.get(id);
    }

    //------------------- GESTION DE PERSONAL (FORM USUARIOS) -------------------
    // Registra una persona y actualiza el mapa de tecnicos
    public boolean registrarPersona(Persona persona) {
        if (persona == null) {
            return false;
        }

        boolean registrado = personal.registrar(persona);
        if (registrado && persona instanceof Tecnico tecnico) {
            tecnicos.put(tecnico.getId(), tecnico);
        }
        return registrado;
    }

    // Actualiza los datos de una persona existente
    public boolean actualizarPersona(String id, Persona persona) {
        if (persona == null) {
            return false;
        }

        boolean actualizado = personal.actualizar(id, persona);
        if (actualizado) {
            if (persona instanceof Tecnico tecnico) {
                tecnicos.put(tecnico.getId(), tecnico);
            } else {
                tecnicos.remove(id);
            }
        }
        return actualizado;
    }

    // Elimina una persona y sincroniza el mapa de tecnicos
    public boolean eliminarPersona(String id) {
        boolean eliminado = personal.eliminar(id);

        if (eliminado) {
            tecnicos.remove(id);
        }
        return eliminado;
    }

    // Busca una persona por su identificador
    public Persona buscarPersona(String id) {
        return personal.buscarPorId(id);
    }

    // Devuelve una copia del personal
    public List<Persona> listarPersonal() {
        return personal.listarTodos();
    }

    //------------------- GESTION DE BITACORA -------------------
    // Registra un evento en la bitacora
    public void registrarEvento(
            String codigoTicket,
            String autor,
            String accion,
            String detalle) {
        
        HistorialBitacora evento = new HistorialBitacora();
        evento.setId("E" + String.format("%03d", bitacora.size() + 1));
        evento.setCodigoTicket(codigoTicket);
        evento.setFecha(LocalDateTime.now());
        evento.setAutor(autor);
        evento.setAccion(accion);
        evento.setDetalle(detalle);
        bitacora.add(evento);
    }

    // Devuelve una copia de la bitacora
    public List<HistorialBitacora> listarBitacora() {
        return new ArrayList<>(bitacora);
    }

    //------------------- ACCESO A REPOSITORIOS -------------------
    // Devuelve el repositorio de tickets
    public RepositorioTickets<Ticket> getTickets() {
        return tickets;
    }

    // Devuelve el repositorio de personal
    public RepositorioTickets<Persona> getPersonal() {
        return personal;
    }

    // Devuelve una copia del mapa de tecnicos
    public Map<String, Tecnico> getTecnicos() {
        return new HashMap<>(tecnicos);
    }

    //------------------- CONSULTAS GENERALES -------------------
    // Devuelve la cantidad de tickets registrados
    public int cantidadTickets() {
        return tickets.cantidad();
    }

    // Devuelve la cantidad de personas registradas
    public int cantidadPersonal() {
        return personal.cantidad();
    }

    //------------------- PERSISTENCIA Y CIERRE -------------------
    // Guarda los cambios realizados
    public void guardarCambios() throws Exception {
        gestorXML.guardarTodo(
                personal.listarTodos(),
                tickets.listarTodos(),
                bitacora
        );
    }

    // Guarda toda la informacion en los archivos XML
    public void cerrar() throws Exception {
        gestorXML.guardarTodo(
                personal.listarTodos(),
                tickets.listarTodos(),
                bitacora
        );
    }
}
