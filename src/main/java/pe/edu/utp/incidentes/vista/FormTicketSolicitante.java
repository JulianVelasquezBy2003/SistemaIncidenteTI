package pe.edu.utp.incidentes.vista;

import java.awt.GraphicsConfiguration;
import java.awt.HeadlessException;
import javax.swing.DefaultListModel;

import java.util.List;
import pe.edu.utp.incidentes.modelo.Persona;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.stream.Collectors;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import pe.edu.utp.incidentes.modelo.TicketSoporte;
import pe.edu.utp.incidentes.modelo.EstadoTicket;
import pe.edu.utp.incidentes.servicio.GestorSistema;

/**
 * Formulario de Gestión de Tickets (casos). Permite registrar requerimientos
 * (Incidente, Solicitud de Servicio o Solicitud de Cambio), actualizar su
 * estado, asignar técnicos, registrar el diagnóstico, escalar y cerrar casos.
 * Los botones disponibles dependen del rol del usuario en sesión.
 *
 * @author Julian
 */
public class FormTicketSolicitante extends javax.swing.JFrame {

    private GestorSistema gestor;
    private DefaultListModel<String> modeloTicketsResueltos;

    // Usuario que inició sesión
    private Persona usuarioActual;

    // Personal del sistema (se necesitará para volver al Login)
    private List<Persona> personal;

    // Constructor utilizado por el diseñador de NetBeans.
    public FormTicketSolicitante() {
        this(null, new java.util.ArrayList<>(), null);
    }

    // Constructor compatible con el anterior.
    public FormTicketSolicitante(Persona usuarioActual, List<Persona> personal) {
        this(usuarioActual, personal, null);
    }

    // Constructor principal
    public FormTicketSolicitante(Persona usuarioActual, List<Persona> personal, GestorSistema gestor) {
        this.usuarioActual = usuarioActual;
        this.personal = personal;
        this.gestor = gestor;
        initComponents();
<<<<<<< HEAD
        configurarBotonCerrarSesion();
=======
>>>>>>> 1c68ddd41e8f2aa4d7db70195ed7f371d9a170c3
        modeloTicketsResueltos = new DefaultListModel<>();
        lstTicketsResueltos.setModel(modeloTicketsResueltos);
        lstTicketsResueltos.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSolucionSeleccionada();
            }
        });
        mostrarDatosDeSesion();

        // Conectar los eventos de búsqueda y filtros
        cmbFiltroTipo1.addActionListener(e -> filtrarTickets());
        cmbFiltroEstado1.addActionListener(e -> filtrarTickets());
        txtBusqueda.addActionListener(e -> filtrarTickets());
        tblTickets.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSolucionSeleccionada();
            }
        });

        btnCerrarCaso.addActionListener(e -> cerrarCasoSeleccionado());
        btnCola.addActionListener(e -> mostrarTicketsPorPrioridad());
        if (gestor != null && usuarioActual != null) {
            cmbFiltroTipo1.setSelectedItem("TODOS");
            cmbFiltroEstado1.setSelectedItem("TODOS");
            cargarMisTickets();
        }
        if (gestor != null && usuarioActual != null) {
            cargarMisTickets();
            cargarTicketsResueltos();
        }
    }

<<<<<<< HEAD
    // Agrega el botón para finalizar la sesión del solicitante.
    private void configurarBotonCerrarSesion() {
        javax.swing.JButton btnCerrarSesion = new javax.swing.JButton("Cerrar sesión");
        btnCerrarSesion.setBackground(new java.awt.Color(94, 96, 101));
        btnCerrarSesion.setForeground(java.awt.Color.WHITE);
        btnCerrarSesion.setFont(new java.awt.Font("Dialog", java.awt.Font.BOLD, 12));
        btnCerrarSesion.addActionListener(e -> cerrarSesion());
        lblSesion.setBounds(620, 20, 300, 20);
        pnlEncabezado.add(btnCerrarSesion, new org.netbeans.lib.awtextra.AbsoluteConstraints(935, 11, 135, 34));
        pnlEncabezado.revalidate();
        pnlEncabezado.repaint();
    }

    private void cerrarSesion() {
        if (!Mensajes.confirmar(this, "¿Desea cerrar la sesión?")) {
            return;
        }
        dispose();
        Login login = new Login(gestor);
        login.setLocationRelativeTo(null);
        login.setVisible(true);
    }

=======
>>>>>>> 1c68ddd41e8f2aa4d7db70195ed7f371d9a170c3
    // Muestra en el encabezado el nombre del usuario en sesión
    private void mostrarDatosDeSesion() {
        if (usuarioActual == null) {
            return; // modo diseñador
        }
        lblSesion.setText("Sesión: " + usuarioActual.getNombre());
    }

    // Carga los tickets pertenecientes al solicitante actual
    private void cargarMisTickets() {
        if (gestor == null || usuarioActual == null) {
            return;
        }

        List<TicketSoporte> misTickets = gestor.listarTickets()
                .stream()
                .filter(t -> usuarioActual.getId().equals(
                t.getIdSolicitante()))
                .collect(Collectors.toList());
        mostrarTicketsEnTabla(misTickets);
    }

    private void mostrarTicketsEnTabla(List<TicketSoporte> tickets) {
        DefaultTableModel modelo = (DefaultTableModel) tblTickets.getModel();
        modelo.setRowCount(0);
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        for (TicketSoporte ticket : tickets) {
            String tipo = ticket.getClass().getSimpleName();
            String tecnico = "Sin asignar";
            if (ticket.getIdTecnico() != null && !ticket.getIdTecnico().isBlank()) {
                Persona persona = gestor.buscarPersona(ticket.getIdTecnico());
                if (persona != null) {
                    tecnico = persona.getNombre();
                }
            }

            String fecha = ticket.getFechaCreacion() == null ? "-" : ticket.getFechaCreacion().format(formato);
            modelo.addRow(new Object[]{
                ticket.getCodigo(),
                tipo,
                ticket.getTitulo(),
                ticket.getPrioridad(),
                ticket.getEstado(),
                tecnico,
                fecha
            });
        }
    }

    // Filtra los tickets del solicitante actual
    private void filtrarTickets() {
        if (gestor == null || usuarioActual == null) {
            return;
        }
        String busqueda = txtBusqueda.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo1.getSelectedItem().toString();
        String estado = cmbFiltroEstado1.getSelectedItem().toString();

        List<TicketSoporte> resultado = gestor.listarTickets()
                .stream()
                .filter(t -> t.getIdSolicitante()
                .equals(usuarioActual.getId()))
                .filter(t -> t.getTitulo()
                .toLowerCase().contains(busqueda))
                .filter(t -> {
                    String tipoReal = t.getClass().getSimpleName();

                    boolean coincideTipo = tipo.equals("TODOS")
                            || (tipo.equals("INCIDENTE") && tipoReal.equals("Incidente"))
                            || (tipo.equals("SOLICITUD_SERVICIO") && tipoReal.equals("SolicitudServicio"))
                            || (tipo.equals("SOLICITUD_CAMBIO") && tipoReal.equals("SolicitudCambio"));
                    return coincideTipo;
                })
                .filter(t -> estado.equals("TODOS") || t.getEstado().name().equals(estado))
                .collect(Collectors.toList());
        mostrarTicketsEnTabla(resultado);
    }

    // Muestra la solución del ticket seleccionado
    private void mostrarSolucionSeleccionada() {
        String seleccionado = lstTicketsResueltos.getSelectedValue();
        if (seleccionado == null) {
            txaSolucion.setText("");
            return;
        }

        String codigo = seleccionado.split(" \\| ", 2)[0];
        TicketSoporte ticket = gestor.buscarTicket(codigo);

        if (ticket != null) {
            String solucion = ticket.getSolucion();
            if (solucion == null || solucion.isBlank()) {
                txaSolucion.setText("El técnico no ha registrado una solución.");
            } else {
                txaSolucion.setText(solucion);
            }
        }
    }

    // Permite al solicitante confirmar y cerrar un caso resuelto.
    private void cerrarCasoSeleccionado() {
        if (gestor == null) {
            return;
        }

        int fila = tblTickets.getSelectedRow();
        if (fila < 0) {
            Mensajes.advertencia(this, "Seleccione un ticket de la tabla.");
            return;
        }
        String codigo = tblTickets.getValueAt(fila, 0).toString();
        TicketSoporte ticket = gestor.buscarTicket(codigo);

        if (ticket == null) {
            Mensajes.advertencia(this,
                    "No se encontró el ticket.");
            return;
        }
        if (!ticket.getIdSolicitante().equals(usuarioActual.getId())) {
            Mensajes.advertencia(this, "No puede cerrar tickets de otros solicitantes.");
            return;
        }
        if (ticket.getEstado() != EstadoTicket.RESUELTO) {
            Mensajes.advertencia(this, "Solo puede cerrar tickets que estén RESUELTOS.");
            return;
        }
        if (!Mensajes.confirmar(this, "¿Confirma que la solución fue satisfactoria?")) {
            return;
        }

        try {
            ticket.cambiarEstado(EstadoTicket.CERRADO);
            gestor.registrarEvento(
                    ticket.getCodigo(),
                    usuarioActual.getNombre(),
                    "CIERRE_SOLICITANTE",
                    "El solicitante confirmó la solución y cerró el caso."
            );
            gestor.guardarCambios();
            cargarMisTickets();
            txaSolucion.setText("");
            Mensajes.info(this, "El caso se cerró correctamente.");
        } catch (Exception e) {
            Mensajes.error(this, "No se pudo cerrar el caso: " + e.getMessage());
        }
    }

    // Muestra los tickets pendientes ordenados por prioridad.
    private void mostrarTicketsPorPrioridad() {
        if (gestor == null || usuarioActual == null) {
            return;
        }

        List<TicketSoporte> pendientes = gestor.listarTickets()
                .stream()
                .filter(t -> t.getIdSolicitante().equals(usuarioActual.getId()))
                .filter(t -> t.getEstado() == EstadoTicket.ABIERTO || t.getEstado() == EstadoTicket.ESCALADO)
                .sorted(Comparator.comparing(TicketSoporte::getPrioridad).reversed()
                        .thenComparing(TicketSoporte::getFechaCreacion))
                .collect(Collectors.toList());
        mostrarTicketsEnTabla(pendientes);
    }

    // Carga los tickets resueltos del solicitante.
    private void cargarTicketsResueltos() {
        modeloTicketsResueltos.clear();
        if (gestor == null || usuarioActual == null) {
            return;
        }
        gestor.listarTickets()
                .stream()
                .filter(t -> usuarioActual.getId()
                .equals(t.getIdSolicitante()))
                .filter(t -> t.getEstado() == EstadoTicket.RESUELTO)
                .forEach(t -> {
                    String elemento = t.getCodigo() + " | " + t.getTitulo();
                    modeloTicketsResueltos.addElement(elemento);
                });
        txaSolucion.setText("");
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
        lblSesion = new javax.swing.JLabel();
        pnlDatos = new javax.swing.JPanel();
        btnCerrarCaso = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        lstTicketsResueltos = new javax.swing.JList<>();
        scrSolucion = new javax.swing.JScrollPane();
        txaSolucion = new javax.swing.JTextArea();
        scrTickets = new javax.swing.JScrollPane();
        tblTickets = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        cmbFiltroTipo1 = new javax.swing.JComboBox<>();
        cmbFiltroEstado1 = new javax.swing.JComboBox<>();
        lblFiltroTipo1 = new javax.swing.JLabel();
        lblFiltroEstado1 = new javax.swing.JLabel();
        txtBusqueda = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        btnCola = new javax.swing.JButton();
        pnlDatos1 = new javax.swing.JPanel();
        btnReqCambio = new javax.swing.JButton();
        btnReqIncidente = new javax.swing.JButton();
        btnReqServicio = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        pnlFondo.setBackground(new java.awt.Color(108, 128, 150));
        pnlFondo.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlEncabezado.setBackground(new java.awt.Color(38, 49, 68));
        pnlEncabezado.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 22)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("FORMULARIOS DE REQUERIMIENTO");
        pnlEncabezado.add(lblTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(25, 8, 600, 40));

        lblSesion.setFont(new java.awt.Font("Dialog", 1, 13)); // NOI18N
        lblSesion.setForeground(new java.awt.Color(108, 128, 150));
        lblSesion.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblSesion.setText("Sesión: -");
        pnlEncabezado.add(lblSesion, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 20, 440, 20));

        pnlFondo.add(pnlEncabezado, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1090, 55));

        pnlDatos.setBackground(new java.awt.Color(193, 204, 222));
        pnlDatos.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        pnlDatos.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnCerrarCaso.setBackground(new java.awt.Color(108, 128, 150));
        btnCerrarCaso.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        btnCerrarCaso.setForeground(new java.awt.Color(193, 204, 222));
        btnCerrarCaso.setText("Cerrar caso");
        btnCerrarCaso.setToolTipText("Confirmar la solución y cerrar el ticket");
        btnCerrarCaso.addActionListener(this::btnCerrarCasoActionPerformed);
        pnlDatos.add(btnCerrarCaso, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 230, 117, 34));

        jLabel4.setFont(new java.awt.Font("Dialog", 1, 15)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(38, 49, 68));
        jLabel4.setText("Solucion de TI :");
        pnlDatos.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, -1, -1));

        jScrollPane1.setViewportView(lstTicketsResueltos);

        pnlDatos.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 350, 70));

        txaSolucion.setEditable(false);
        txaSolucion.setBackground(new java.awt.Color(223, 228, 238));
        txaSolucion.setColumns(20);
        txaSolucion.setFont(new java.awt.Font("Dialog", 0, 13)); // NOI18N
        txaSolucion.setForeground(new java.awt.Color(36, 41, 46));
        txaSolucion.setLineWrap(true);
        txaSolucion.setRows(5);
        txaSolucion.setWrapStyleWord(true);
        txaSolucion.setBorder(null);
        scrSolucion.setViewportView(txaSolucion);

        pnlDatos.add(scrSolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 120, 350, 100));

        pnlFondo.add(pnlDatos, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 380, 370, 280));

        tblTickets.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Tipo", "Título", "Prioridad", "Estado", "Técnico", "Fecha"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblTickets.setRowHeight(22);
        tblTickets.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrTickets.setViewportView(tblTickets);

        pnlFondo.add(scrTickets, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 200, 670, 460));

        jPanel2.setBackground(new java.awt.Color(36, 41, 46));

        cmbFiltroTipo1.setBackground(new java.awt.Color(223, 228, 238));
        cmbFiltroTipo1.setFont(new java.awt.Font("Dialog", 0, 13)); // NOI18N
        cmbFiltroTipo1.setForeground(new java.awt.Color(11, 19, 32));
        cmbFiltroTipo1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "INCIDENTE", "SOLICITUD_SERVICIO", "SOLICITUD_CAMBIO" }));

        cmbFiltroEstado1.setBackground(new java.awt.Color(223, 228, 238));
        cmbFiltroEstado1.setFont(new java.awt.Font("Dialog", 0, 13)); // NOI18N
        cmbFiltroEstado1.setForeground(new java.awt.Color(11, 19, 32));
        cmbFiltroEstado1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "ABIERTO", "EN_PROCESO", "ESCALADO", "RESUELTO", "CERRADO" }));

        lblFiltroTipo1.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        lblFiltroTipo1.setForeground(new java.awt.Color(223, 228, 238));
        lblFiltroTipo1.setText("Tipo");

        lblFiltroEstado1.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        lblFiltroEstado1.setForeground(new java.awt.Color(223, 228, 238));
        lblFiltroEstado1.setText("Filtrar por estado");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblFiltroTipo1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbFiltroTipo1, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 107, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblFiltroEstado1, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbFiltroEstado1, javax.swing.GroupLayout.PREFERRED_SIZE, 245, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(28, 28, 28))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(lblFiltroEstado1, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbFiltroEstado1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel2Layout.createSequentialGroup()
                        .addComponent(lblFiltroTipo1, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbFiltroTipo1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        pnlFondo.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 70, 670, 80));

        txtBusqueda.setBackground(new java.awt.Color(193, 204, 222));
        pnlFondo.add(txtBusqueda, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 160, 250, -1));

        jLabel1.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jLabel1.setText("Buscar por nombre :");
        pnlFondo.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 160, -1, 30));

        btnCola.setBackground(new java.awt.Color(38, 49, 68));
        btnCola.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        btnCola.setForeground(new java.awt.Color(108, 128, 150));
        btnCola.setText("Cola por prioridad");
        btnCola.setToolTipText("Tickets pendientes ordenados por prioridad");
        pnlFondo.add(btnCola, new org.netbeans.lib.awtextra.AbsoluteConstraints(910, 160, 160, 30));

        pnlDatos1.setBackground(new java.awt.Color(193, 204, 222));
        pnlDatos1.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        pnlDatos1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnReqCambio.setBackground(new java.awt.Color(108, 128, 150));
        btnReqCambio.setFont(new java.awt.Font("Dialog", 1, 15)); // NOI18N
        btnReqCambio.setForeground(new java.awt.Color(223, 228, 238));
        btnReqCambio.setText("Requerimiento Solicitud de Cambio");
        btnReqCambio.setToolTipText("Derivar el ticket a un nivel superior");
        btnReqCambio.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnReqCambio.addActionListener(this::btnReqCambioActionPerformed);
        pnlDatos1.add(btnReqCambio, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 200, 330, 60));

        btnReqIncidente.setBackground(new java.awt.Color(36, 41, 46));
        btnReqIncidente.setFont(new java.awt.Font("Dialog", 1, 15)); // NOI18N
        btnReqIncidente.setForeground(new java.awt.Color(223, 228, 238));
        btnReqIncidente.setText("Requerimiento de Incidente");
        btnReqIncidente.setToolTipText("Derivar el ticket a un nivel superior");
        btnReqIncidente.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnReqIncidente.addActionListener(this::btnReqIncidenteActionPerformed);
        pnlDatos1.add(btnReqIncidente, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 60, 330, 60));

        btnReqServicio.setBackground(new java.awt.Color(38, 49, 68));
        btnReqServicio.setFont(new java.awt.Font("Dialog", 1, 15)); // NOI18N
        btnReqServicio.setForeground(new java.awt.Color(223, 228, 238));
        btnReqServicio.setText("Requerimiento Solicitud de Servicio");
        btnReqServicio.setToolTipText("Derivar el ticket a un nivel superior");
        btnReqServicio.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnReqServicio.addActionListener(this::btnReqServicioActionPerformed);
        pnlDatos1.add(btnReqServicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 130, 330, 60));

        jLabel3.setFont(new java.awt.Font("Dialog", 1, 16)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(38, 49, 68));
        jLabel3.setText("Seleccionar Requerimiento :");
        pnlDatos1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        pnlFondo.add(pnlDatos1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 70, 370, 290));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlFondo, javax.swing.GroupLayout.DEFAULT_SIZE, 1093, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlFondo, javax.swing.GroupLayout.PREFERRED_SIZE, 670, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnReqIncidenteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReqIncidenteActionPerformed
        TicketIncidente ventana = new TicketIncidente(usuarioActual, gestor, this::cargarMisTickets);
        ventana.setLocationRelativeTo(this);
        ventana.setVisible(true);
    }//GEN-LAST:event_btnReqIncidenteActionPerformed

    private void btnReqServicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReqServicioActionPerformed
        TicketServicio ventana = new TicketServicio(usuarioActual);
        ventana.setLocationRelativeTo(this);
        ventana.setVisible(true);
    }//GEN-LAST:event_btnReqServicioActionPerformed

    private void btnReqCambioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReqCambioActionPerformed
        TicketCambio ventana = new TicketCambio(usuarioActual);
        ventana.setLocationRelativeTo(this);
        ventana.setVisible(true);
    }//GEN-LAST:event_btnReqCambioActionPerformed

    private void btnCerrarCasoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarCasoActionPerformed
        String seleccionado = lstTicketsResueltos.getSelectedValue();
        if (seleccionado == null) {
            Mensajes.advertencia(this,
                    "Seleccione un caso resuelto.");
            return;
        }

        String codigo = seleccionado.split(" \\| ", 2)[0];
        TicketSoporte ticket = gestor.buscarTicket(codigo);
        if (ticket == null) {
            Mensajes.advertencia(this,
                    "No se encontró el ticket.");
            return;
        }
        if (!usuarioActual.getId().equals( ticket.getIdSolicitante())) {
            Mensajes.advertencia(this, "No puede cerrar tickets de otros solicitantes.");
            return;
        }
        if (ticket.getEstado() != EstadoTicket.RESUELTO) {
            Mensajes.advertencia(this, "El ticket ya no está pendiente de confirmación.");
            return;
        }
        if (ticket.getSolucion() == null || ticket.getSolucion().isBlank()) {
            Mensajes.advertencia(this, "El técnico debe registrar una solución primero.");
            return;
        }

        if (!Mensajes.confirmar(this,
                "¿Está satisfecho con la solución del técnico?\n" + "¿Desea cerrar el caso " + codigo + "?")) {
            return;
        }

        try {
            ticket.cambiarEstado(EstadoTicket.CERRADO);
            gestor.registrarEvento(
                    codigo,
                    usuarioActual.getNombre(),
                    "CIERRE_SOLICITANTE",
                    "El solicitante confirmó la solución y cerró el caso."
            );
            gestor.guardarCambios();
            cargarMisTickets();
            cargarTicketsResueltos();
            Mensajes.info(this, "El caso " + codigo + " se cerró correctamente.");
        } catch (Exception e) {
            Mensajes.error(this, "Error al cerrar el caso: " + e.getMessage());
        }
    }//GEN-LAST:event_btnCerrarCasoActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrarCaso;
    private javax.swing.JButton btnCola;
    private javax.swing.JButton btnReqCambio;
    private javax.swing.JButton btnReqIncidente;
    private javax.swing.JButton btnReqServicio;
    private javax.swing.JComboBox<String> cmbFiltroEstado1;
    private javax.swing.JComboBox<String> cmbFiltroTipo1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblFiltroEstado1;
    private javax.swing.JLabel lblFiltroTipo1;
    private javax.swing.JLabel lblSesion;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JList<String> lstTicketsResueltos;
    private javax.swing.JPanel pnlDatos;
    private javax.swing.JPanel pnlDatos1;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFondo;
    private javax.swing.JScrollPane scrSolucion;
    private javax.swing.JScrollPane scrTickets;
    private javax.swing.JTable tblTickets;
    private javax.swing.JTextArea txaSolucion;
    private javax.swing.JTextField txtBusqueda;
    // End of variables declaration//GEN-END:variables
}
