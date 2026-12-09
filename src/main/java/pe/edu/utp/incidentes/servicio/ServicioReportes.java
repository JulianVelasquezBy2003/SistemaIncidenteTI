package pe.edu.utp.incidentes.servicio;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import pe.edu.utp.incidentes.modelo.TicketSoporte;
import pe.edu.utp.incidentes.modelo.Incidente;

/**
 *
 * @author Angela
 */

public class ServicioReportes {
    // Cuenta los tickets resueltos por técnico
    public Map<String, Long> resueltosPorTecnico (List<TicketSoporte> tickets) {
        return tickets.stream().filter(ticket -> ticket != null)
                .filter(TicketSoporte::isResuelto)
                .filter(ticket -> ticket.getIdTecnico() != null
                && !ticket.getIdTecnico().isEmpty()).collect(Collectors.groupingBy( TicketSoporte::getIdTecnico, Collectors.counting() ));
    }

    // Calcula el tiempo promedio de resolución por tipo
    public Map<String, Double> tiempoPromedioPorTipo (List<TicketSoporte> tickets) {
        return tickets.stream()
                .filter(ticket -> ticket != null)
                .filter(TicketSoporte::isResuelto)
                .filter(ticket -> ticket.getFechaCreacion() != null
                && ticket.getFechaResolucion() != null).collect(Collectors.groupingBy( ticket -> obtenerTipo(ticket),
                        Collectors.averagingDouble(ticket-> Duration.between( ticket.getFechaCreacion(), 
                                ticket.getFechaResolucion()).toMinutes() / 60.0) ));
    }

    // Cuenta los incidentes según su categoría
    public Map<String, Long> distribucionPorCategoria (List<TicketSoporte> tickets) {
        return tickets.stream()
                .filter(ticket -> ticket instanceof Incidente)
                .map(ticket -> (Incidente) ticket)
                .collect(Collectors.groupingBy (incidente -> incidente.getCategoria().name(),
                        Collectors.counting() ));
    }

    // Cuenta los incidentes críticos
    public long contarCriticos(List<TicketSoporte> tickets) {
        return tickets.stream()
                .filter(ticket -> ticket instanceof Incidente)
                .map(ticket -> (Incidente) ticket)
                .filter(Incidente::isCritico)
                .count();
    }

    // Identifica el tipo de ticket
    private String obtenerTipo(TicketSoporte ticket) {
        if (ticket instanceof Incidente) {
            return "Incidente";
        }
        if (ticket instanceof pe.edu.utp.incidentes.modelo.SolicitudServicio) {
            return "Solicitud de Servicio";
        }
        if (ticket instanceof pe.edu.utp.incidentes.modelo.SolicitudCambio) {
            return "Solicitud de Cambio";
        }
        return "Otro";
    }
}
