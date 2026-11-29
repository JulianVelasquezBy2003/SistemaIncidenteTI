
package pe.edu.utp.incidentes.servicio;

import java.util.List;
import pe.edu.utp.incidentes.modelo.Prioridad;
import pe.edu.utp.incidentes.modelo.EstadoTicket;
import pe.edu.utp.incidentes.modelo.TicketSoporte;

/**
 * 
 * @author Angela
 */

public class ServicioSLA {

    // Límites máximos de atención expresados en horas
    private int limiteAlta = 4;
    private int limiteMedia = 24;
    private int limiteBaja = 72;

    // Porcentaje a partir del cual un ticket se considera
    private double porcentajePorVencer = 0.80;

    // Devuelve el límite de horas según la prioridad
    public int obtenerLimite(Prioridad prioridad) {
        if (prioridad == null) {
            return 0;
        }
        return switch (prioridad) {
            case ALTA -> limiteAlta;
            case MEDIA -> limiteMedia;
            case BAJA -> limiteBaja;
            default -> 0;
        };
    }

    // Calcula el estado del SLA de un ticket
    public String calcularEstadoSLA(TicketSoporte ticket) {
        if (ticket == null || ticket.getPrioridad() == null) {
            return "SIN DATOS";
        }
        int limite = obtenerLimite(ticket.getPrioridad());
        if (limite == 0) {
            return "SIN DATOS";
        }
        long horasTranscurridas = ticket.calcularHorasTranscurridas();
        if (horasTranscurridas >= limite) {
            return "VENCIDO";
        }
        if (horasTranscurridas >= limite * porcentajePorVencer) {
            return "POR VENCER";
        }
        return "EN PLAZO";
    }

    // Escala los tickets cuyo SLA se encuentra vencido
    public int escalarVencidos(List<TicketSoporte> tickets) {
        int cantidadEscalada = 0;
        if (tickets == null) {
            return cantidadEscalada;
        }
        for (TicketSoporte ticket : tickets) {
            if (ticket == null) {
                continue;
            }
            EstadoTicket estado = ticket.getEstado();
            // No volver a escalar tickets ya escalados ni tickets que ya fueron resueltos o cerrados
            if (estado == EstadoTicket.ESCALADO || estado == EstadoTicket.RESUELTO || estado == EstadoTicket.CERRADO) {
                continue;
            }
            if (calcularEstadoSLA(ticket).equals("VENCIDO")) {
                ticket.escalar();
                cantidadEscalada++;
            }
        }
        return cantidadEscalada;
    }
    
    // Permite modificar el porcentaje de alerta
    public void setPorcentajePorVencer(double porcentaje) {
        if (porcentaje > 0 && porcentaje < 1) {
            this.porcentajePorVencer = porcentaje;
        }
    }
}
