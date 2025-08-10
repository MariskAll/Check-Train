/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.checktrain;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import com.mycompany.checktrain.util.NavegacionManager;
import com.mycompany.dao.TipoMembresiaDAO;
import com.mycompany.dao.impl.TipoMembresiaDAOImpl;
import com.mycompany.modelo.TipoMembresia;
import java.sql.SQLException;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import com.mycompany.checktrain.util.FormularioUtils;
import com.mycompany.dao.ClienteDAO;
import com.mycompany.dao.MembresiaDAO;
import com.mycompany.dao.PagoDAO;
import com.mycompany.dao.impl.ClienteDAOImpl;
import com.mycompany.dao.impl.MembresiaDAOImpl;
import com.mycompany.dao.impl.PagoDAOimpl;
import com.mycompany.modelo.Cliente;
import com.mycompany.modelo.Membresia;
import com.mycompany.modelo.Pago;
import java.awt.Component;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.DefaultComboBoxModel;
import javax.swing.text.AbstractDocument;
import java.awt.image.BufferedImage;
import com.mycompany.checktrain.util.EmailUtils;
import com.mycompany.checktrain.util.MembresiaExpiracionScheduler;
import com.mycompany.checktrain.util.QRCodeUtils;


/**
 *
 * @author saman
 */
public class RegistrarPagos extends javax.swing.JFrame {
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final MembresiaDAO membresiaDAO = new MembresiaDAOImpl();
    private final PagoDAO pagoDAO = new PagoDAOimpl(); // Usa PagoDAOimpl
    private final TipoMembresiaDAO tipoMembresiaDAO = new TipoMembresiaDAOImpl();
    private List<TipoMembresia> listaMembresias; // Cambiado para almacenar TipoMembresia
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private Cliente clienteActual;
    
    
    
    /**
     * Creates new form RegistrarPagos
     */
    public RegistrarPagos() {
        initComponents();
        configurarFiltros();
        pack();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(new java.awt.Color(255,255,255));
         
        cargarTiposMembresia(); 
        configurarListenerMembresia(); 
        txtFechaPago.setText(LocalDate.now().format(DATE_FORMATTER));
        txtFechaPago.setEditable(false);
        txtFechaFin.setEditable(false);
        txtMonto.setEditable(false); 
        configurarBusquedaCliente();
        configurarAvanceConEnter();
        limpiarFormulario();
        cmbTipoMembresia.setEnabled(false);
        cmbMembresia.addActionListener(e -> ajustarCategoria());   
        
        
        
       
    }
    public void actualizarTablaClientes() {
}
    private void ajustarCategoria() {
    String seleccionado = (String) cmbMembresia.getSelectedItem();
    if (seleccionado == null) return;

    // Si comienza con "Estudiante " → categoría Estudiante
    if (seleccionado.startsWith("Estudiante ")) {
        cmbTipoMembresia.setSelectedItem("Estudiante");
    } else {
        cmbTipoMembresia.setSelectedItem("Público General");
    }
}
    
     private void limpiarFormulario() {
        txtBuscar.setText("");
        cmbMembresia.setSelectedIndex(0);
        txtMonto.setText("");
        txtFechaPago.setText(LocalDate.now().format(DATE_FORMATTER));
        txtFechaFin.setText("");
        txtNombreClienteEncontrado.setText("");
        clienteActual = null; // Reiniciar el cliente actual
     }
     
    private void configurarBusquedaCliente() {
        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    buscarClientePorTelefono(); 
                }
            }
        });
    }
    
    private void buscarClientePorTelefono() {
        String telefono = txtBuscar.getText().trim();

        if (telefono.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese el número de teléfono del cliente.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            limpiarDatosClienteMembresia(); 
            return;
        }

        try {
            clienteActual = clienteDAO.obtenerClientePorTelefono(telefono);
            if (clienteActual != null) {
                txtNombreClienteEncontrado.setText(clienteActual.getNombre() + " " + clienteActual.getApellidoPaterno() + " " + clienteActual.getApellidoMaterno()); // Muestra el nombre completo

                if (clienteActual.getTipoMembresia() != null && !clienteActual.getTipoMembresia().isEmpty()) {
                    cmbMembresia.setSelectedItem(clienteActual.getTipoMembresia());
                } else {
                    cmbMembresia.setSelectedIndex(0);
                }

            } else {
                limpiarDatosClienteMembresia();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de base de datos al buscar cliente: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
            limpiarDatosClienteMembresia();
        }
    }

    private void limpiarDatosClienteMembresia() {
        if (txtNombreClienteEncontrado != null) {
            txtNombreClienteEncontrado.setText("");
        }
        cmbMembresia.setSelectedIndex(0);
        txtMonto.setText("");
        txtFechaPago.setText(LocalDate.now().format(DATE_FORMATTER));
        txtFechaFin.setText("");
        txtNombreClienteEncontrado.setText("");
        clienteActual = null;
        txtBuscar.setEnabled(true);
    }

    private void cargarTiposMembresia() {
        try {
            listaMembresias = tipoMembresiaDAO.obtenerTodas();
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
            model.addElement("Seleccione Membresía");
            for (TipoMembresia tm : listaMembresias) {
                model.addElement(tm.getTipo());
            }
            cmbMembresia.setModel(model);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error de base de datos al cargar los tipos de membresía: " + ex.getMessage(),
                    "Error SQL", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void configurarListenerMembresia() {
        cmbMembresia.addItemListener((ItemEvent evt) -> {
            if (evt.getStateChange() == ItemEvent.SELECTED) {
                actualizarMontoYFechas();
            }
        });
    }

    private void actualizarMontoYFechas() {
        String tipoMembresiaSeleccionado = (String) cmbMembresia.getSelectedItem();
        System.out.println("DEBUG: Tipo de membresía seleccionado en el combo: '" + tipoMembresiaSeleccionado + "'"); // Línea de depuración
        if (tipoMembresiaSeleccionado != null && !tipoMembresiaSeleccionado.equals("Seleccione Membresía")) {
            try {
                TipoMembresia membresia = tipoMembresiaDAO.obtenerPorTipo(tipoMembresiaSeleccionado);
                if (membresia != null) {
                    txtMonto.setText(String.format("%.2f", membresia.getPrecio()));

                    // Calcular fechas
                    LocalDate fechaPago = LocalDate.now();
                    LocalDate fechaFin = fechaPago.plusMonths(membresia.getDuracion());
                    fechaFin = switch (tipoMembresiaSeleccionado) {
                        case "Visita" ->
                            fechaPago;
                        case "Estudiante Visita" ->
                            fechaPago;
                        default ->
                            fechaPago.plusMonths(membresia.getDuracion());
                    };
                    txtFechaPago.setText(fechaPago.format(DATE_FORMATTER));
                    txtFechaFin.setText(fechaFin.format(DATE_FORMATTER));
                } else {
                    txtMonto.setText("");
                    txtFechaFin.setText("");
                    txtNombreClienteEncontrado.setText("");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error de base de datos al obtener el precio de la membresía: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
                txtMonto.setText("");
                txtFechaFin.setText("");
            }
        } else {
            txtMonto.setText("");
            txtFechaPago.setText(LocalDate.now().format(DATE_FORMATTER));
            txtFechaFin.setText("");
        }
    }

    private void configurarFiltros() {
        ((AbstractDocument) txtBuscar.getDocument()).setDocumentFilter(
                new com.mycompany.checktrain.util.NumericDocumentFilter(10, false)
        );
    }

    public void setClienteActual(Cliente cliente) {
        this.clienteActual = cliente;
        // Muestra datos en la UI
        txtBuscar.setText(cliente.getTelefonoMovil());
        txtBuscar.setEnabled(false);
        txtNombreClienteEncontrado.setText(
                cliente.getNombre() + " "
                + cliente.getApellidoPaterno() + " "
                + cliente.getApellidoMaterno()
        );
    }

    private void registrarPago() {
    if (clienteActual == null || clienteActual.getIdCliente() <= 0) {
        JOptionPane.showMessageDialog(this,
            "No se reconoce al cliente. Debes registrar o seleccionar un cliente válido.",
            "Error de cliente", JOptionPane.ERROR_MESSAGE);
        return;
    }

    String tipoSeleccionado = (String) cmbMembresia.getSelectedItem();
    if (tipoSeleccionado == null || tipoSeleccionado.equals("Seleccione Membresía")) {
        JOptionPane.showMessageDialog(this,
            "Por favor selecciona un tipo de membresía.",
            "Advertencia", JOptionPane.WARNING_MESSAGE);
        return;
    }

    String categoria = tipoSeleccionado.startsWith("Estudiante ")
        ? "Estudiante" : "Público General";
    cmbTipoMembresia.setSelectedItem(categoria);

    if (txtMonto.getText().isBlank() || txtFechaFin.getText().isBlank()) {
        JOptionPane.showMessageDialog(this,
            "El monto y la fecha de fin deben calcularse. Selecciona una membresía.",
            "Advertencia", JOptionPane.WARNING_MESSAGE);
        return;
    }

    try {
        // Parseo de monto y lectura de fechaPago
        double monto = Double.parseDouble(txtMonto.getText().replace(",", "."));
        LocalDate fechaPago = LocalDate.parse(txtFechaPago.getText(), DATE_FORMATTER);

        // 1) Obtén el objeto TipoMembresia
        TipoMembresia membresia = tipoMembresiaDAO.obtenerPorTipo(tipoSeleccionado);
        if (membresia == null) {
            throw new IllegalStateException("No se encontró la membresía: " + tipoSeleccionado);
        }

        // 2) Calcula fechaFin en UNA sola variable
        LocalDate fechaFin = switch (tipoSeleccionado) {
            case "Visita", "Estudiante Visita" -> fechaPago;
            default -> fechaPago.plusMonths(membresia.getDuracion());
        };

        // 3) Desactiva membresía anterior
        Membresia membAct = 
            membresiaDAO.obtenerMembresiaActivaPorCliente(clienteActual.getIdCliente());
        if (membAct != null) {
            membAct.setActiva(false);
            membresiaDAO.actualizar(membAct);
        }

        // 4) Inserta nueva membresía
        Membresia nuevaM = new Membresia();
        nuevaM.setIdCliente(clienteActual.getIdCliente());
        nuevaM.setIdTipoMembresia(membresia.getIdTipoMembresia());
        nuevaM.setFechaInicio(fechaPago);
        nuevaM.setFechaFin(fechaFin);
        nuevaM.setActiva(true);
        membresiaDAO.insertar(nuevaM);

        // 5) Inserta pago
        Pago pago = new Pago();
        pago.setIdMembresia(nuevaM.getIdMembresia());
        pago.setMonto(monto);
        pago.setConfirmado(true);
        pago.setFechaPago(fechaPago);
        pagoDAO.insertar(pago);

        // 6) Actualiza cliente
        clienteActual.setTipoMembresia(categoria);
        clienteActual.setEstadoToken(1);
        clienteDAO.actualizarCliente(clienteActual);

        // 7) Muestra token + QR + fechaFin en ventana
        String token = clienteActual.getToken();
        BufferedImage qr = QRCodeUtils.generateQRCodeImage(token, 300, 300);

        RCTokenGenerado tokenWindow =
            new RCTokenGenerado(token, qr, clienteActual);
        tokenWindow.setFechaFin(fechaFin);
        tokenWindow.setLocationRelativeTo(this);
        tokenWindow.setVisible(true);

        // 8) Envío de correo si es primer pago…
        int totalPagos = pagoDAO.getNumeroPagosPorCliente(clienteActual.getIdCliente());
        if (totalPagos == 1) {
            EmailUtils.sendEmailWithQRCodeAsync(
                true,
                clienteActual.getCorreoElectronico(),
                "Tu código QR de acceso a Muñec@s GYM.",
                String.format(
                    "¡Hola, %s!\n\nGracias por registrarte en Muñec@s GYM.\n\n" +
                    "Te compartimos tu código QR de acceso y tu Token Personal: %s\n\n" +
                    "Deberás presentar este código QR para ingresar. ¡Nos vemos pronto!",
                    clienteActual.getNombre(), token
                ),
                qr
            );
        }

        // 9) Cierra ventana de registro
        this.dispose();

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this,
            "Formato de monto inválido.",
            "Error de Formato", JOptionPane.ERROR_MESSAGE);
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this,
            "Error de base de datos:\n" + ex.getMessage(),
            "Error SQL", JOptionPane.ERROR_MESSAGE);
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this,
            "Error inesperado:\n" + ex.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
    }
}

    private void configurarAvanceConEnter() {
        Component[] campos = {txtBuscar, cmbMembresia};
        FormularioUtils.configurarAvanceConEnter(campos, btnRegistrarPago);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlPagos = new javax.swing.JPanel();
        lblTitulo = new java.awt.Label();
        lblBuscar = new java.awt.Label();
        lblNombre = new java.awt.Label();
        lblFechaPago = new java.awt.Label();
        lblMembresia = new java.awt.Label();
        lblMonto = new java.awt.Label();
        lblFecha = new java.awt.Label();
        lblMembresia1 = new java.awt.Label();
        jLabel1 = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        txtNombreClienteEncontrado = new javax.swing.JTextField();
        cmbMembresia = new javax.swing.JComboBox<>();
        cmbTipoMembresia = new javax.swing.JComboBox<>();
        txtMonto = new javax.swing.JTextField();
        txtFechaPago = new javax.swing.JTextField();
        txtFechaFin = new javax.swing.JTextField();
        btnRegistrarPago = new javax.swing.JButton();
        btnRegresar = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMaximumSize(null);
        setPreferredSize(null);
        getContentPane().setLayout(new javax.swing.BoxLayout(getContentPane(), javax.swing.BoxLayout.LINE_AXIS));

        pnlPagos.setBackground(new java.awt.Color(255, 255, 255));
        pnlPagos.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitulo.setBackground(new java.awt.Color(255, 255, 255));
        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 70)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(5, 1, 97));
        lblTitulo.setText("Registrar Pago");
        pnlPagos.add(lblTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 180, -1, 100));

        lblBuscar.setBackground(new java.awt.Color(255, 255, 255));
        lblBuscar.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblBuscar.setForeground(new java.awt.Color(5, 1, 97));
        lblBuscar.setText("Teléfono:");
        pnlPagos.add(lblBuscar, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 320, 100, -1));

        lblNombre.setBackground(new java.awt.Color(255, 255, 255));
        lblNombre.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblNombre.setForeground(new java.awt.Color(5, 1, 97));
        lblNombre.setText("Nombre:");
        pnlPagos.add(lblNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 370, -1, -1));

        lblFechaPago.setBackground(new java.awt.Color(255, 255, 255));
        lblFechaPago.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblFechaPago.setForeground(new java.awt.Color(5, 1, 97));
        lblFechaPago.setText("Fecha de Pago:");
        pnlPagos.add(lblFechaPago, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 580, -1, -1));

        lblMembresia.setBackground(new java.awt.Color(255, 255, 255));
        lblMembresia.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblMembresia.setForeground(new java.awt.Color(5, 1, 97));
        lblMembresia.setText("Membresía:");
        pnlPagos.add(lblMembresia, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 420, -1, -1));

        lblMonto.setBackground(new java.awt.Color(255, 255, 255));
        lblMonto.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblMonto.setForeground(new java.awt.Color(5, 1, 97));
        lblMonto.setText("Precio:");
        pnlPagos.add(lblMonto, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 530, -1, -1));

        lblFecha.setBackground(new java.awt.Color(255, 255, 255));
        lblFecha.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblFecha.setForeground(new java.awt.Color(5, 1, 97));
        lblFecha.setText("Fecha Fin:");
        pnlPagos.add(lblFecha, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 630, 120, -1));

        lblMembresia1.setBackground(new java.awt.Color(255, 255, 255));
        lblMembresia1.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblMembresia1.setForeground(new java.awt.Color(5, 1, 97));
        lblMembresia1.setText("Categoría:");
        pnlPagos.add(lblMembresia1, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 480, 110, -1));
        pnlPagos.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(304, 192, -1, -1));

        txtBuscar.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        pnlPagos.add(txtBuscar, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 320, 262, 35));

        txtNombreClienteEncontrado.setEditable(false);
        txtNombreClienteEncontrado.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        pnlPagos.add(txtNombreClienteEncontrado, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 370, 262, 35));

        cmbMembresia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cmbMembresia.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Mensual", "Bimestral", "Trimestral", "Semestral", "Visita" }));
        pnlPagos.add(cmbMembresia, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 420, 262, 35));

        cmbTipoMembresia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cmbTipoMembresia.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Público General", "Estudiante" }));
        cmbTipoMembresia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTipoMembresiaActionPerformed(evt);
            }
        });
        pnlPagos.add(cmbTipoMembresia, new org.netbeans.lib.awtextra.AbsoluteConstraints(739, 480, 262, 35));

        txtMonto.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtMonto.setEnabled(false);
        pnlPagos.add(txtMonto, new org.netbeans.lib.awtextra.AbsoluteConstraints(739, 531, 262, 35));

        txtFechaPago.setEditable(false);
        txtFechaPago.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtFechaPago.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFechaPagoActionPerformed(evt);
            }
        });
        pnlPagos.add(txtFechaPago, new org.netbeans.lib.awtextra.AbsoluteConstraints(739, 581, 262, 35));

        txtFechaFin.setEditable(false);
        txtFechaFin.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        pnlPagos.add(txtFechaFin, new org.netbeans.lib.awtextra.AbsoluteConstraints(739, 634, 262, 35));

        btnRegistrarPago.setBackground(new java.awt.Color(0, 118, 195));
        btnRegistrarPago.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnRegistrarPago.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarPago.setText("REGISTRAR PAGO");
        btnRegistrarPago.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarPagoActionPerformed(evt);
            }
        });
        pnlPagos.add(btnRegistrarPago, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 702, 250, -1));

        btnRegresar.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnRegresar.setForeground(new java.awt.Color(5, 1, 97));
        btnRegresar.setText("REGRESAR");
        btnRegresar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegresarActionPerformed(evt);
            }
        });
        pnlPagos.add(btnRegresar, new org.netbeans.lib.awtextra.AbsoluteConstraints(870, 702, 160, -1));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/logochetrain.png"))); // NOI18N
        pnlPagos.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        getContentPane().add(pnlPagos);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRegresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegresarActionPerformed
        // TODO add your handling code here:
    NavegacionManager.manejarNavegacionPorRol(this, "btnRegresar");
    }//GEN-LAST:event_btnRegresarActionPerformed

    private void btnRegistrarPagoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarPagoActionPerformed
        // TODO add your handling code here:
       registrarPago();
    }//GEN-LAST:event_btnRegistrarPagoActionPerformed

    private void cmbTipoMembresiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoMembresiaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbTipoMembresiaActionPerformed

    private void txtFechaPagoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFechaPagoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaPagoActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(RegistrarPagos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(RegistrarPagos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(RegistrarPagos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(RegistrarPagos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new RegistrarPagos().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRegistrarPago;
    private javax.swing.JButton btnRegresar;
    private javax.swing.JComboBox<String> cmbMembresia;
    private javax.swing.JComboBox<String> cmbTipoMembresia;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private java.awt.Label lblBuscar;
    private java.awt.Label lblFecha;
    private java.awt.Label lblFechaPago;
    private java.awt.Label lblMembresia;
    private java.awt.Label lblMembresia1;
    private java.awt.Label lblMonto;
    private java.awt.Label lblNombre;
    private java.awt.Label lblTitulo;
    private javax.swing.JPanel pnlPagos;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtFechaFin;
    private javax.swing.JTextField txtFechaPago;
    private javax.swing.JTextField txtMonto;
    private javax.swing.JTextField txtNombreClienteEncontrado;
    // End of variables declaration//GEN-END:variables

}
