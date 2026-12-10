package pe.edu.utp.incidentes.servicio;

import java.util.ArrayList;
import java.util.List;

import pe.edu.utp.incidentes.modelo.Prioridad;
import pe.edu.utp.incidentes.modelo.EstadoTicket;
import pe.edu.utp.incidentes.modelo.Ticket;

/**
 * Servicio de control de SLA. Los limites de horas por prioridad viven en
 * Ticket (unica fuente de verdad), de modo que excedeTiempoLimite() y
 * este servicio siempre usan los mismos valores.
 *
 * @author Julian
 */
public class ServicioSLA {

    //------------------- ATRIBUTOS Y CONFIGURACION -------------------
    // Porcentaje del limite a partir del cual un ticket se considera "por vencer"
    private double porcentajePorVencer = 0.80;

    // Permite modificar el porcentaje de alerta
    public void setPorcentajePorVencer(double porcentaje) {
        if (porcentaje > 0 && porcentaje < 1) {
            this.porcentajePorVencer = porcentaje;
        }
    }

    //------------------- ADMINISTRACION DE LIMITES SLA -------------------
    // Devuelve el limite de horas segun la prioridad
    public int obtenerLimite(Prioridad prioridad) {
        if (prioridad == null) {
            return 0;
        }
        return Ticket.getLimiteHoras(prioridad);
    }

    // Cambia los limites (en horas) de las tres prioridades
    public void actualizarLimites(int alta, int media, int baja) {
        Ticket.setLimiteHoras(Prioridad.ALTA, alta);
        Ticket.setLimiteHoras(Prioridad.MEDIA, media);
        Ticket.setLimiteHoras(Prioridad.BAJA, baja);
    }


    //-------------------CALCULO DEL ESTADO SLA -------------------
    // Calcula el estado del SLA de un ticket
    public String calcularEstadoSLA(Ticket ticket) {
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

    //------------------- ESCALACION DE TICKETS -------------------
    // Escala los tickets cuyo SLA esta vencido y devuelve los que se escalaron
    public List<Ticket> escalarVencidos(List<Ticket> tickets) {
        List<Ticket> escalados = new ArrayList<>();
        if (tickets == null) {
            return escalados;
        }
        
        for (Ticket ticket : tickets) {
            if (ticket == null) {
                continue;
            }
            EstadoTicket estado = ticket.getEstado();
            // No volver a escalar tickets ya escalados ni los resueltos o cerrados
            if (estado == EstadoTicket.ESCALADO
                    || estado == EstadoTicket.RESUELTO
                    || estado == EstadoTicket.CERRADO) {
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
}
