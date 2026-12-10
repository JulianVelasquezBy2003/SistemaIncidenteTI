package pe.edu.utp.incidentes.vista;

import java.awt.Color;
import java.awt.Component;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import pe.edu.utp.incidentes.modelo.Persona;
import pe.edu.utp.incidentes.modelo.Prioridad;
import pe.edu.utp.incidentes.modelo.TicketSoporte;
import pe.edu.utp.incidentes.servicio.GestorSistema;
import pe.edu.utp.incidentes.servicio.ServicioSLA;

/**
 * Formulario de Control de SLAs y Prioridades. Compara el tiempo transcurrido
 * de cada ticket con el límite permitido según su prioridad, muestra alertas
 * y permite escalar los tickets cuyo plazo venció.
 *
 * @author Julian
 */
public class FormSLA extends javax.swing.JFrame {

    // Cada cuánto se revisan los plazos automáticamente (1 minuto)
    private static final int INTERVALO_REVISION_MS = 60_000;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final GestorSistema gestor;
    private final Persona usuarioActual;
    private final ServicioSLA servicioSLA = new ServicioSLA();
    private final Timer temporizador;

    /**
     * Constructor del formulario.
     *
     * @param gestor gestor del sistema con los tickets en memoria
     * @param usuarioActual usuario que inició sesión (para la bitácora)
     */
    public FormSLA(GestorSistema gestor, Persona usuarioActual) {
        this.gestor = gestor;
        this.usuarioActual = usuarioActual;
        initComponents();
        mostrarLimitesActuales();
        configurarRenderizadoEstadoSLA();
        // Revisión automática: actualiza la tabla y escala los tickets vencidos
        temporizador = new Timer(INTERVALO_REVISION_MS, e -> revisionAutomatica());
        temporizador.start();
        revisionAutomatica();
    }

    // Detiene el temporizador al cerrar la ventana
    @Override
    public void dispose() {
        if (temporizador != null) {
            temporizador.stop();
        }
        super.dispose();
    }

    // Carga en los campos de texto los límites vigentes
    private void mostrarLimitesActuales() {
        txtLimiteAlta.setText(String.valueOf(servicioSLA.obtenerLimite(Prioridad.ALTA)));
        txtLimiteMedia.setText(String.valueOf(servicioSLA.obtenerLimite(Prioridad.MEDIA)));
        txtLimiteBaja.setText(String.valueOf(servicioSLA.obtenerLimite(Prioridad.BAJA)));
    }

    // Pinta la columna "Estado SLA" según el nivel de alerta
    private void configurarRenderizadoEstadoSLA() {
        tblSLA.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean sel,
                    boolean foco, int fila, int col) {
                Component c = super.getTableCellRendererComponent(tabla, valor, sel, foco, fila, col);
                if (!sel) {
                    String estado = String.valueOf(valor);
                    c.setBackground(switch (estado) {
                        case "VENCIDO" -> new Color(244, 177, 177);
                        case "POR VENCER" -> new Color(250, 227, 160);
                        case "EN PLAZO" -> new Color(190, 228, 196);
                        default -> tabla.getBackground();
                    });
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });
    }

    // Tickets que siguen activos (el SLA solo aplica mientras no se resuelven)
    private List<TicketSoporte> ticketsActivos() {
        return gestor.listarTickets().stream()
                .filter(t -> !t.isResuelto())
                .collect(Collectors.toList());
    }

    // Revisión periódica: escala automáticamente los vencidos y refresca la vista
    private void revisionAutomatica() {
        int escalados = escalarVencidos();
        refrescar();
        if (escalados > 0) {
            lblMensajeAlerta.setText("Se escalaron automáticamente " + escalados + " ticket(s) vencido(s).");
        }
    }

    // Escala los tickets vencidos, deja rastro en la bitácora y guarda el XML
    private int escalarVencidos() {
        List<TicketSoporte> escalados = servicioSLA.escalarVencidos(gestor.listarTickets());
        if (escalados.isEmpty()) {
            return 0;
        }
        String autor = (usuarioActual != null) ? usuarioActual.getNombre() : "SISTEMA";
        escalados.forEach(t -> gestor.registrarEvento(t.getCodigo(), autor, "ESCALAMIENTO_SLA",
                "Ticket escalado por vencimiento del SLA."));
        gestor.construirColaAtencion();
        try {
            gestor.guardarCambios();
        } catch (Exception ex) {
            Mensajes.error(this, "Se escaló, pero no se pudo guardar el XML: " + ex.getMessage());
        }
        return escalados.size();
    }

    // Recalcula la tabla (con el filtro elegido) y los contadores de alertas
    private void refrescar() {
        List<TicketSoporte> activos = ticketsActivos();

        // Contadores: cantidad de tickets activos por estado de SLA
        Map<String, Long> conteo = activos.stream()
                .collect(Collectors.groupingBy(servicioSLA::calcularEstadoSLA, Collectors.counting()));
        long enPlazo = conteo.getOrDefault("EN PLAZO", 0L);
        long porVencer = conteo.getOrDefault("POR VENCER", 0L);
        long vencidos = conteo.getOrDefault("VENCIDO", 0L);
        lblEnPlazo.setText("EN PLAZO: " + enPlazo);
        lblPorVencer.setText("POR VENCER: " + porVencer);
        lblVencidosSLA.setText("VENCIDOS: " + vencidos);
        lblVencidosSLA.setBackground(vencidos > 0 ? new Color(192, 57, 43) : new Color(108, 128, 150));
        if (vencidos > 0) {
            lblMensajeAlerta.setText("ALERTA: hay " + vencidos + " ticket(s) con el SLA vencido.");
        } else if (porVencer > 0) {
            lblMensajeAlerta.setText("Atención: " + porVencer + " ticket(s) están por vencer.");
        } else {
            lblMensajeAlerta.setText("Sin alertas activas.");
        }

        // Tabla: filtrada por estado SLA y ordenada por antigüedad
        String filtro = (String) cmbFiltroSLA.getSelectedItem();
        DefaultTableModel modelo = (DefaultTableModel) tblSLA.getModel();
        modelo.setRowCount(0);
        activos.stream()
                .filter(t -> "TODOS".equals(filtro) || servicioSLA.calcularEstadoSLA(t).equals(filtro))
                .sorted((a, b) -> a.getFechaCreacion().compareTo(b.getFechaCreacion()))
                .forEach(t -> modelo.addRow(new Object[]{
                    t.getCodigo(),
                    t.getTipo(),
                    t.getPrioridad(),
                    t.getEstado(),
                    t.getIdTecnico().isEmpty() ? "(sin asignar)" : t.getIdTecnico(),
                    t.getFechaCreacion().format(FORMATO_FECHA),
                    t.calcularHorasTranscurridas(),
                    servicioSLA.obtenerLimite(t.getPrioridad()),
                    servicioSLA.calcularEstadoSLA(t)
                }));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlFondo = new javax.swing.JPanel();
        pnlEncabezado = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        pnlLimites = new javax.swing.JPanel();
        lblLimiteAlta = new javax.swing.JLabel();
        txtLimiteAlta = new javax.swing.JTextField();
        lblLimiteMedia = new javax.swing.JLabel();
        txtLimiteMedia = new javax.swing.JTextField();
        lblLimiteBaja = new javax.swing.JLabel();
        txtLimiteBaja = new javax.swing.JTextField();
        btnGuardarLimites = new javax.swing.JButton();
        pnlAlertas = new javax.swing.JPanel();
        lblEnPlazo = new javax.swing.JLabel();
        lblPorVencer = new javax.swing.JLabel();
        lblVencidosSLA = new javax.swing.JLabel();
        lblMensajeAlerta = new javax.swing.JLabel();
        btnActualizar = new javax.swing.JButton();
        btnEscalarVencidos = new javax.swing.JButton();
        lblFiltroSLA = new javax.swing.JLabel();
        cmbFiltroSLA = new javax.swing.JComboBox<>();
        btnFiltrar = new javax.swing.JButton();
        scrSLA = new javax.swing.JScrollPane();
        tblSLA = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Control de SLAs y Prioridades - Sistema de Incidentes TI");
        setResizable(false);

        pnlFondo.setBackground(new java.awt.Color(204, 217, 230));
        pnlFondo.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlEncabezado.setBackground(new java.awt.Color(38, 49, 68));
        pnlEncabezado.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 22)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("CONTROL DE SLAs Y PRIORIDADES");
        pnlEncabezado.add(lblTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 8, 700, 40));

        pnlFondo.add(pnlEncabezado, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1000, 55));

        pnlLimites.setBackground(new java.awt.Color(233, 239, 245));
        pnlLimites.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        pnlLimites.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblLimiteAlta.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        lblLimiteAlta.setForeground(new java.awt.Color(38, 49, 68));
        lblLimiteAlta.setText("Prioridad ALTA (horas)");
        pnlLimites.add(lblLimiteAlta, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 170, 30));

        txtLimiteAlta.setBackground(new java.awt.Color(223, 228, 238));
        txtLimiteAlta.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        txtLimiteAlta.setForeground(new java.awt.Color(11, 19, 32));
        txtLimiteAlta.setText("4");
        pnlLimites.add(txtLimiteAlta, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 10, 60, 30));

        lblLimiteMedia.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        lblLimiteMedia.setForeground(new java.awt.Color(38, 49, 68));
        lblLimiteMedia.setText("Prioridad MEDIA (horas)");
        pnlLimites.add(lblLimiteMedia, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, 170, 30));

        txtLimiteMedia.setBackground(new java.awt.Color(223, 228, 238));
        txtLimiteMedia.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        txtLimiteMedia.setForeground(new java.awt.Color(11, 19, 32));
        txtLimiteMedia.setText("24");
        pnlLimites.add(txtLimiteMedia, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 50, 60, 30));

        lblLimiteBaja.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        lblLimiteBaja.setForeground(new java.awt.Color(38, 49, 68));
        lblLimiteBaja.setText("Prioridad BAJA (horas)");
        pnlLimites.add(lblLimiteBaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, 170, 30));

        txtLimiteBaja.setBackground(new java.awt.Color(223, 228, 238));
        txtLimiteBaja.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        txtLimiteBaja.setForeground(new java.awt.Color(11, 19, 32));
        txtLimiteBaja.setText("72");
        pnlLimites.add(txtLimiteBaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 90, 60, 30));

        btnGuardarLimites.setBackground(new java.awt.Color(108, 128, 150));
        btnGuardarLimites.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        btnGuardarLimites.setForeground(new java.awt.Color(223, 228, 238));
        btnGuardarLimites.setText("Aplicar límites");
        btnGuardarLimites.addActionListener(this::btnGuardarLimitesActionPerformed);
        pnlLimites.add(btnGuardarLimites, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 50, 160, 40));

        pnlFondo.add(pnlLimites, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 65, 470, 130));

        pnlAlertas.setBackground(new java.awt.Color(233, 239, 245));
        pnlAlertas.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        pnlAlertas.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblEnPlazo.setBackground(new java.awt.Color(36, 41, 46));
        lblEnPlazo.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        lblEnPlazo.setForeground(new java.awt.Color(255, 255, 255));
        lblEnPlazo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblEnPlazo.setText("EN PLAZO: 0");
        lblEnPlazo.setOpaque(true);
        pnlAlertas.add(lblEnPlazo, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 25, 145, 44));

        lblPorVencer.setBackground(new java.awt.Color(193, 204, 222));
        lblPorVencer.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        lblPorVencer.setForeground(new java.awt.Color(11, 19, 32));
        lblPorVencer.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPorVencer.setText("POR VENCER: 0");
        lblPorVencer.setOpaque(true);
        pnlAlertas.add(lblPorVencer, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 25, 145, 44));

        lblVencidosSLA.setBackground(new java.awt.Color(108, 128, 150));
        lblVencidosSLA.setFont(new java.awt.Font("Dialog", 0, 14)); // NOI18N
        lblVencidosSLA.setForeground(new java.awt.Color(255, 255, 255));
        lblVencidosSLA.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblVencidosSLA.setText("VENCIDOS: 0");
        lblVencidosSLA.setOpaque(true);
        pnlAlertas.add(lblVencidosSLA, new org.netbeans.lib.awtextra.AbsoluteConstraints(325, 25, 145, 44));

        lblMensajeAlerta.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        lblMensajeAlerta.setForeground(new java.awt.Color(38, 49, 68));
        lblMensajeAlerta.setText("Sin alertas activas.");
        pnlAlertas.add(lblMensajeAlerta, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, 455, 30));

        pnlFondo.add(pnlAlertas, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 65, 485, 130));

        btnActualizar.setBackground(new java.awt.Color(36, 41, 46));
        btnActualizar.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        btnActualizar.setForeground(new java.awt.Color(193, 204, 222));
        btnActualizar.setText("Actualizar tiempos");
        btnActualizar.setToolTipText("Recalcular el tiempo transcurrido de cada ticket");
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);
        pnlFondo.add(btnActualizar, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 210, 170, 34));

        btnEscalarVencidos.setBackground(new java.awt.Color(38, 49, 68));
        btnEscalarVencidos.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        btnEscalarVencidos.setForeground(new java.awt.Color(193, 204, 222));
        btnEscalarVencidos.setText("Escalar vencidos");
        btnEscalarVencidos.setToolTipText("Escalar automáticamente los tickets con SLA vencido");
        btnEscalarVencidos.addActionListener(this::btnEscalarVencidosActionPerformed);
        pnlFondo.add(btnEscalarVencidos, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 210, 154, 34));

        lblFiltroSLA.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        lblFiltroSLA.setForeground(new java.awt.Color(1, 62, 103));
        lblFiltroSLA.setText("Mostrar");
        pnlFondo.add(lblFiltroSLA, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 210, 55, 30));

        cmbFiltroSLA.setBackground(new java.awt.Color(223, 228, 238));
        cmbFiltroSLA.setFont(new java.awt.Font("Dialog", 0, 13)); // NOI18N
        cmbFiltroSLA.setForeground(new java.awt.Color(11, 19, 32));
        cmbFiltroSLA.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "EN PLAZO", "POR VENCER", "VENCIDO" }));
        pnlFondo.add(cmbFiltroSLA, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 210, 160, 30));

        btnFiltrar.setBackground(new java.awt.Color(108, 128, 150));
        btnFiltrar.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        btnFiltrar.setForeground(new java.awt.Color(223, 228, 238));
        btnFiltrar.setText("Filtrar");
        btnFiltrar.addActionListener(this::btnFiltrarActionPerformed);
        pnlFondo.add(btnFiltrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 210, 90, 30));

        tblSLA.setBackground(new java.awt.Color(223, 228, 238));
        tblSLA.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Tipo", "Prioridad", "Estado", "Técnico", "Creado", "Transcurrido (h)", "Límite (h)", "Estado SLA"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblSLA.setRowHeight(22);
        tblSLA.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrSLA.setViewportView(tblSLA);

        pnlFondo.add(scrSLA, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 255, 970, 330));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlFondo, javax.swing.GroupLayout.PREFERRED_SIZE, 1000, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlFondo, javax.swing.GroupLayout.PREFERRED_SIZE, 600, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuardarLimitesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarLimitesActionPerformed
        // Los tres límites deben ser números enteros mayores que cero
        try {
            int alta = Integer.parseInt(txtLimiteAlta.getText().trim());
            int media = Integer.parseInt(txtLimiteMedia.getText().trim());
            int baja = Integer.parseInt(txtLimiteBaja.getText().trim());
            if (alta <= 0 || media <= 0 || baja <= 0) {
                Mensajes.advertencia(this, "Los límites deben ser mayores que cero.");
                return;
            }
            if (alta > media || media > baja) {
                Mensajes.advertencia(this, "El límite de ALTA no puede superar al de MEDIA, ni este al de BAJA.");
                return;
            }
        } catch (NumberFormatException ex) {
            Mensajes.error(this, "Ingrese solo números enteros en los límites.");
            return;
        }
        servicioSLA.actualizarLimites(
                Integer.parseInt(txtLimiteAlta.getText().trim()),
                Integer.parseInt(txtLimiteMedia.getText().trim()),
                Integer.parseInt(txtLimiteBaja.getText().trim()));
        revisionAutomatica();
        Mensajes.info(this, "Los límites de SLA se aplicaron correctamente.");
    }//GEN-LAST:event_btnGuardarLimitesActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        refrescar();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnEscalarVencidosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEscalarVencidosActionPerformed
        if (!Mensajes.confirmar(this, "¿Escalar todos los tickets con SLA vencido?")) {
            return;
        }
        int escalados = escalarVencidos();
        refrescar();
        Mensajes.info(this, escalados == 0
                ? "No hay tickets con SLA vencido para escalar."
                : "Se escalaron " + escalados + " ticket(s).");
    }//GEN-LAST:event_btnEscalarVencidosActionPerformed

    private void btnFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarActionPerformed
        refrescar();
    }//GEN-LAST:event_btnFiltrarActionPerformed



    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnEscalarVencidos;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnGuardarLimites;
    private javax.swing.JComboBox<String> cmbFiltroSLA;
    private javax.swing.JLabel lblEnPlazo;
    private javax.swing.JLabel lblFiltroSLA;
    private javax.swing.JLabel lblLimiteAlta;
    private javax.swing.JLabel lblLimiteBaja;
    private javax.swing.JLabel lblLimiteMedia;
    private javax.swing.JLabel lblMensajeAlerta;
    private javax.swing.JLabel lblPorVencer;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblVencidosSLA;
    private javax.swing.JPanel pnlAlertas;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFondo;
    private javax.swing.JPanel pnlLimites;
    private javax.swing.JScrollPane scrSLA;
    private javax.swing.JTable tblSLA;
    private javax.swing.JTextField txtLimiteAlta;
    private javax.swing.JTextField txtLimiteBaja;
    private javax.swing.JTextField txtLimiteMedia;
    // End of variables declaration//GEN-END:variables
}
