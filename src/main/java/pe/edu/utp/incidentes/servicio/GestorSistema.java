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
import pe.edu.utp.incidentes.modelo.TecnicoSoporte;
import pe.edu.utp.incidentes.modelo.TicketSoporte;
import pe.edu.utp.incidentes.modelo.EventoBitacora;
import pe.edu.utp.incidentes.modelo.EstadoTicket;
import pe.edu.utp.incidentes.modelo.Prioridad;

import pe.edu.utp.incidentes.repositorio.RepositorioTickets;
import pe.edu.utp.incidentes.persistencia.GestorXML;

/**
 * Clase principal de coordinación del sistema, Administra tickets, personal,
 * técnicos, cola de atención y bitácora de eventos.
 *
 * @author Angela
 */
public class GestorSistema {

    // Repositorio de tickets.
    private final RepositorioTickets<TicketSoporte> tickets;

    // Repositorio de usuarios y personal.
    private final RepositorioTickets<Persona> personal;

    // Cola de atención de tickets.
    private Queue<TicketSoporte> colaAtencion;

    // Mapa de técnicos identificados por su código.
    private final Map<String, TecnicoSoporte> tecnicos;

    // Lista de eventos registrados.
    private List<EventoBitacora> bitacora;

    // Administrador de archivos XML.
    private final GestorXML gestorXML;

    // Constructor
    public GestorSistema() {
        tickets = new RepositorioTickets<>(TicketSoporte::getCodigo);
        personal = new RepositorioTickets<>(Persona::getId);
        colaAtencion = new PriorityQueue<>(crearComparadorTickets());
        tecnicos = new HashMap<>();
        bitacora = new ArrayList<>();
        gestorXML = new GestorXML();
    }

    // Constructor alternativo para utilizar un GestorXML con rutas personalizadas
    public GestorSistema(GestorXML gestorXML) {
        this.tickets = new RepositorioTickets<>(TicketSoporte::getCodigo);
        this.personal = new RepositorioTickets<>(Persona::getId);
        this.colaAtencion = new PriorityQueue<>(crearComparadorTickets());
        this.tecnicos = new HashMap<>();
        this.bitacora = new ArrayList<>();
        this.gestorXML = gestorXML;
    }

    // Define el orden de atención: 
    // primero prioridad ALTA, luego MEDIA y finalmente BAJA. Si tienen la misma prioridad, se atiende el más antiguo
    private Comparator<TicketSoporte> crearComparadorTickets() {
        return Comparator.comparingInt((TicketSoporte t)
                -> obtenerOrdenPrioridad(t.getPrioridad())).thenComparing(TicketSoporte::getFechaCreacion);
    }

    // Convierte la prioridad en un valor de orden
    private int obtenerOrdenPrioridad(Prioridad prioridad) {
        return switch (prioridad) {
            case ALTA ->
                1;
            case MEDIA ->
                2;
            case BAJA ->
                3;
            default ->
                4;
        };
    }

    // Carga los archivos XML y llena las colecciones
    public void iniciar() throws Exception {
        recargar();
    }

    /**
     * Descarta lo que hay en memoria y vuelve a cargar todo desde los XML.
     * Primero lee los tres archivos y solo si todos se leen bien reemplaza los
     * datos en memoria; así un XML dañado no deja el sistema vacío.
     */
    public void recargar() throws Exception {
        List<Persona> personasCargadas = gestorXML.cargarPersonal();
        List<TicketSoporte> ticketsCargados = gestorXML.cargarTickets();
        List<EventoBitacora> bitacoraCargada = gestorXML.cargarBitacora();

        personal.limpiar();
        tickets.limpiar();
        tecnicos.clear();
        for (Persona persona : personasCargadas) {
            personal.registrar(persona);
            if (persona instanceof TecnicoSoporte tecnico) {
                tecnicos.put(tecnico.getId(), tecnico);
            }
        }
        for (TicketSoporte ticket : ticketsCargados) {
            tickets.registrar(ticket);
        }
        bitacora = bitacoraCargada;
        construirColaAtencion();
    }

    // Guarda toda la información en los archivos XML
    public void cerrar() throws Exception {
        gestorXML.guardarTodo(personal.listarTodos(), tickets.listarTodos(), bitacora);
    }

    // Construye la cola con los tickets pendientes
    public void construirColaAtencion() {
        colaAtencion = new PriorityQueue<>(crearComparadorTickets());
        for (TicketSoporte ticket : tickets.listarTodos()) {
            if (ticket.getEstado() == EstadoTicket.ABIERTO || ticket.getEstado() == EstadoTicket.ESCALADO) {
                colaAtencion.offer(ticket);
            }
        }
    }

    // Asigna un técnico a un ticket
    public boolean asignarTecnico(TicketSoporte ticket, TecnicoSoporte tecnico) {
        if (ticket == null || tecnico == null) {
            return false;
        }
        if (!tickets.existe(ticket.getCodigo())) {
            return false;
        }
        if (!tecnicos.containsKey(tecnico.getId())) {
            return false;
        }
        // Evitar asignar nuevamente un ticket que ya tiene técnico.
        if (ticket.getIdTecnico() != null && !ticket.getIdTecnico().isEmpty()) {
            return false;
        }
        // Primero el cambio de estado: si la regla del tipo lo rechaza (por ejemplo, solicitud
        // de servicio sin aprobación de jefatura) lanza IllegalStateException y el ticket
        // no queda asignado a medias
        ticket.cambiarEstado(EstadoTicket.EN_PROCESO);
        ticket.setIdTecnico(tecnico.getId());
        tecnico.incrementarCarga();
        // Retirar el ticket de la cola de pendientes.
        colaAtencion.remove(ticket);
        registrarEvento(ticket.getCodigo(), tecnico.getNombre(), "ASIGNACION_TECNICO", "Ticket asignado al técnico " + tecnico.getNombre());
        return true;
    }

    // Registra un evento en la bitácora
    public void registrarEvento(String codigoTicket, String autor, String accion, String detalle) {
        EventoBitacora evento = new EventoBitacora();
        evento.setId("E" + String.format("%03d", bitacora.size() + 1));
        evento.setCodigoTicket(codigoTicket);
        evento.setFecha(LocalDateTime.now());
        evento.setAutor(autor);
        evento.setAccion(accion);
        evento.setDetalle(detalle);
        bitacora.add(evento);
    }

    // Registra un ticket nuevo
    public boolean registrarTicket(TicketSoporte ticket) {
        if (ticket == null) {
            return false;
        }
        boolean registrado = tickets.registrar(ticket);
        if (registrado) {
            colaAtencion.offer(ticket);
            registrarEvento(ticket.getCodigo(), ticket.getIdSolicitante(),
                    "CREACION_TICKET", "Se registró el ticket: " + ticket.getTitulo());
        }
        return registrado;
    }

    // Devuelve el siguiente ticket de la cola
    public TicketSoporte obtenerSiguienteTicket() {
        return colaAtencion.poll();
    }

    // Devuelve una copia de los tickets
    public List<TicketSoporte> listarTickets() {
        return tickets.listarTodos();
    }

    //Devuelve una copia del personal
    public List<Persona> listarPersonal() {
        return personal.listarTodos();
    }

    // Devuelve una copia de la bitácora
    public List<EventoBitacora> listarBitacora() {
        return new ArrayList<>(bitacora);
    }

    //  Busca un ticket por su código
    public TicketSoporte buscarTicket(String codigo) {
        return tickets.buscarPorId(codigo);
    }

    // Elimina un ticket y lo retira de la cola de atención.
    public boolean eliminarTicket(String codigo, String autor) {
        TicketSoporte ticket = tickets.buscarPorId(codigo);
        if (ticket == null) {
            return false;
        }
        // Retirar el ticket de la cola de atención.
        colaAtencion.remove(ticket);
        // Eliminarlo del repositorio.
        boolean eliminado = tickets.eliminar(codigo);
        if (eliminado) {
            registrarEvento(
                    codigo, autor, "ELIMINACION_TICKET","Se eliminó el ticket: " + ticket.getTitulo());
        }
        return eliminado;
    }

    // Busca una persona por su identificador
    public Persona buscarPersona(String id) {
        return personal.buscarPorId(id);
    }

    // Busca un técnico por su identificador
    public TecnicoSoporte buscarTecnico(String id) {
        return tecnicos.get(id);
    }

    // Devuelve el repositorio de tickets
    public RepositorioTickets<TicketSoporte> getTickets() {
        return tickets;
    }

    // Devuelve el repositorio de personal
    public RepositorioTickets<Persona> getPersonal() {
        return personal;
    }

    // Devuelve el mapa de técnicos
    public Map<String, TecnicoSoporte> getTecnicos() {
        return new HashMap<>(tecnicos);
    }

    // Devuelve la cantidad de tickets registrados
    public int cantidadTickets() {
        return tickets.cantidad();
    }

    // Devuelve la cantidad de personas registradas
    public int cantidadPersonal() {
        return personal.cantidad();
    }

    public void guardarCambios() throws Exception {
        gestorXML.guardarTodo(
                personal.listarTodos(),
                tickets.listarTodos(),
                bitacora
        );
    }

    //----------------------- Form Usuarios -----------------------
    // Registra una persona y actualiza el mapa de tecnicos.
    public boolean registrarPersona(Persona persona) {
        if (persona == null) {
            return false;
        }
        boolean registrado = personal.registrar(persona);
        if (registrado && persona instanceof TecnicoSoporte tecnico) {
            tecnicos.put(tecnico.getId(), tecnico);
        }
        return registrado;
    }

    // Actualiza los datos de una persona existente.
    public boolean actualizarPersona(String id, Persona persona) {
        if (persona == null) {
            return false;
        }
        boolean actualizado = personal.actualizar(id, persona);
        if (actualizado) {
            if (persona instanceof TecnicoSoporte tecnico) {
                tecnicos.put(tecnico.getId(), tecnico);
            } else {
                tecnicos.remove(id);
            }
        }
        return actualizado;
    }

    // Elimina una persona y sincroniza el mapa de tecnicos.
    public boolean eliminarPersona(String id) {
        boolean eliminado = personal.eliminar(id);
        if (eliminado) {
            tecnicos.remove(id);
        }
        return eliminado;
    }

    //----------------------- Form TicketSolicitante -----------------------
    // Genera códigos consecutivos sin repetir los existentes.
    public String generarCodigoTicket() {
        int numero = 1;
        String codigo;
        do {
            codigo = String.format("TK-%04d", numero);
            numero++;
        } while (tickets.existe(codigo));
        return codigo;
    }

}
