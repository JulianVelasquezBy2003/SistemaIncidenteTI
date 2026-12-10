package pe.edu.utp.incidentes.servicio;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import pe.edu.utp.incidentes.modelo.Ticket;
import pe.edu.utp.incidentes.modelo.Incidente;
import pe.edu.utp.incidentes.modelo.SolicitudServicio;
import pe.edu.utp.incidentes.modelo.SolicitudCambio;

/**
 * Utilidades usadas en el FormReportes
 * @author Angela
 */
public class ServicioReportes {

    
    //------------------- REPORTES DE TICKETS -------------------
    // Cuenta los tickets resueltos por tecnico
    public Map<String, Long> resueltosPorTecnico(List<Ticket> tickets) {
        return tickets.stream()
                .filter(ticket -> ticket != null)
                .filter(Ticket::isResuelto)
                .filter(ticket -> ticket.getIdTecnico() != null
                && !ticket.getIdTecnico().isEmpty())
                .collect(Collectors.groupingBy(
                        Ticket::getIdTecnico,
                        Collectors.counting()
                ));
    }

    // Calcula el tiempo promedio de resolucion por tipo
    public Map<String, Double> tiempoPromedioPorTipo(List<Ticket> tickets) {
        return tickets.stream()
                .filter(ticket -> ticket != null)
                .filter(Ticket::isResuelto)
                .filter(ticket -> ticket.getFechaCreacion() != null && ticket.getFechaResolucion() != null)
                .collect(Collectors.groupingBy(
                        ticket -> obtenerTipo(ticket),
                        Collectors.averagingDouble(ticket ->
                                Duration.between( ticket.getFechaCreacion(), ticket.getFechaResolucion()
                                ).toMinutes() / 60.0 )
                ));
    }

    //------------------- REPORTES DE INCIDENTES -------------------
    // Cuenta los incidentes segun su categoria
    public Map<String, Long> distribucionPorCategoria(List<Ticket> tickets) {
        return tickets.stream()
                .filter(ticket -> ticket instanceof Incidente)
                .map(ticket -> (Incidente) ticket)
                .collect(Collectors.groupingBy(
                        incidente -> incidente.getCategoria().name(),
                        Collectors.counting()
                ));
    }

    // Cuenta los incidentes criticos
    public long contarCriticos(List<Ticket> tickets) {
        return tickets.stream()
                .filter(ticket -> ticket instanceof Incidente)
                .map(ticket -> (Incidente) ticket)
                .filter(Incidente::isCritico)
                .count();
    }

    
    //------------------- METODOS AUXILIARES -------------------
    // Identifica el tipo de ticket
    private String obtenerTipo(Ticket ticket) {
        if (ticket instanceof Incidente) {
            return "Incidente";
        }
        if (ticket instanceof SolicitudServicio) {
            return "Solicitud de Servicio";
        }
        if (ticket instanceof SolicitudCambio) {
            return "Solicitud de Cambio";
        }
        return "Otro";
    }
}
