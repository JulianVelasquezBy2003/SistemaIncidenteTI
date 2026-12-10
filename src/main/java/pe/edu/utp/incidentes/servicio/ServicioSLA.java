package pe.edu.utp.incidentes.servicio;

import java.util.ArrayList;
import java.util.List;
import pe.edu.utp.incidentes.modelo.Prioridad;
import pe.edu.utp.incidentes.modelo.EstadoTicket;
import pe.edu.utp.incidentes.modelo.TicketSoporte;

/**
 * Servicio de control de SLA. Los límites de horas por prioridad viven en
 * TicketSoporte (única fuente de verdad), de modo que excedeTiempoLimite() y
 * este servicio siempre usan los mismos valores.
 *
 * @author Angela
 */
public class ServicioSLA {

    // Porcentaje del límite a partir del cual un ticket se considera "por vencer"
    private double porcentajePorVencer = 0.80;

    // Devuelve el límite de horas según la prioridad
    public int obtenerLimite(Prioridad prioridad) {
        if (prioridad == null) {
            return 0;
        }
        return TicketSoporte.getLimiteHoras(prioridad);
    }

    // Cambia los límites (en horas) de las tres prioridades
    public void actualizarLimites(int alta, int media, int baja) {
        TicketSoporte.setLimiteHoras(Prioridad.ALTA, alta);
        TicketSoporte.setLimiteHoras(Prioridad.MEDIA, media);
        TicketSoporte.setLimiteHoras(Prioridad.BAJA, baja);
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

    // Escala los tickets cuyo SLA está vencido y devuelve los que se escalaron
    public List<TicketSoporte> escalarVencidos(List<TicketSoporte> tickets) {
        List<TicketSoporte> escalados = new ArrayList<>();
        if (tickets == null) {
            return escalados;
        }
        for (TicketSoporte ticket : tickets) {
            if (ticket == null) {
                continue;
            }
            EstadoTicket estado = ticket.getEstado();
            // No volver a escalar tickets ya escalados ni los resueltos o cerrados
            if (estado == EstadoTicket.ESCALADO || estado == EstadoTicket.RESUELTO || estado == EstadoTicket.CERRADO) {
                continue;
            }
            if (calcularEstadoSLA(ticket).equals("VENCIDO")) {
                try {
                    ticket.escalar();
                    escalados.add(ticket);
                } catch (IllegalStateException ex) {
                    // Si una regla propia del tipo impide escalar, se omite ese ticket
                }
            }
        }
        return escalados;
    }

    // Permite modificar el porcentaje de alerta
    public void setPorcentajePorVencer(double porcentaje) {
        if (porcentaje > 0 && porcentaje < 1) {
            this.porcentajePorVencer = porcentaje;
        }
    }
}
