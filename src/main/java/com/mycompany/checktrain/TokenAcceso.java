/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.checktrain;
import javax.swing.JFrame;
// Swing utilities
import javax.swing.SwingUtilities;
import java.awt.Color;

// Eventos de AWT/Swing
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Tu modelo y DAO
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import javax.swing.JOptionPane;


import com.mycompany.modelo.Cliente;
import com.mycompany.dao.ClienteDAO;
import com.mycompany.dao.AsistenciaDAO;
import java.time.LocalDateTime;
import com.mycompany.dao.impl.ClienteDAOImpl;
import com.mycompany.dao.impl.AsistenciaDAOImpl;
import java.time.LocalDate;
import java.sql.Date;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

/**
 *
 * @author saman
 */
public class TokenAcceso extends javax.swing.JFrame {
    private final ClienteDAO clienteDAO;
    private final AsistenciaDAO asistenciaDAO; 
    
    private void limpiarCampos() {
    txtIngreseToken.setText("");
    txtNombre.setText("");
    txtFecha.setText("");
    txtEstado.setText("");
    txtIngreseToken.requestFocusInWindow();
}


    public TokenAcceso() {
        initComponents();
        pack();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
         
        clienteDAO = new ClienteDAOImpl();
        asistenciaDAO = new AsistenciaDAOImpl(); 
        

        // Campos de resultado solo lectura
        txtEstado.setEnabled(false);
        txtEstado.setEditable(false);
        txtFecha.setEnabled(false);
        txtFecha.setEditable(false);
        txtNombre.setEnabled(false);
        txtNombre.setEditable(false);

        getContentPane().setBackground(new Color(255, 255, 255));

        // 1) Pon foco en el campo de token al levantar la ventana
        SwingUtilities.invokeLater(() -> txtIngreseToken.requestFocusInWindow());

        // 2) Al presionar ENTER en txtIngreseToken, procesa el token
        txtIngreseToken.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                procesarTokenEscaneado();
            }
        });
    }

    /**
     * Lógica que valida el token, busca el cliente y llena los campos.
     */
    private void procesarTokenEscaneado() {
    String token = txtIngreseToken.getText().trim();
    if (token.isEmpty()) {
        JOptionPane.showMessageDialog(
            this,
            "Este campo no puede estar vacío",
            "Verificar Campo",
            JOptionPane.WARNING_MESSAGE
        );
        txtIngreseToken.requestFocusInWindow();
        return;
    }

    try {
        Cliente cliente = clienteDAO.findByToken(token);

        if (cliente != null && cliente.getEstadoToken() == 1) {
            txtNombre.setText(
                cliente.getNombre() + " "
              + cliente.getApellidoPaterno() + " "
              + cliente.getApellidoMaterno()
            );

            // Detectar si es Visita
            String tipo = cliente.getTipoMembresia();
            boolean esVisita = tipo != null && tipo.toLowerCase().contains("visita");

            if (esVisita) {
                txtEstado.setText("Acceso por Visita");

                String mensajeVisita = "<html>"
                  + "Acceso permitido. ¡Bienvenido, <b>" + cliente.getNombre() + "</b>!<br><br>"
                  + "Este acceso corresponde a una <b>visita única</b>.<br><br>"
                  + "<span style='color:blue; font-size:18pt;'>Acceso válido solo hoy</span>"
                  + "</html>";

                JOptionPane.showMessageDialog(this, mensajeVisita, "Acceso por Visita", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Obtener fecha de vencimiento
            Date fechaFinSql = clienteDAO.obtenerFechaFinActivaPorToken(token);
            LocalDate hoy = LocalDate.now();
            LocalDate fin = (fechaFinSql != null) ? fechaFinSql.toLocalDate() : null;

            String fechaFinStr = (fechaFinSql != null)
                ? new SimpleDateFormat("dd-MM-yyyy").format(fechaFinSql)
                : "—";
            txtFecha.setText(fechaFinStr);

            long diasRestantes = 0;
            String tipoDuracion = "—";

            if (fin != null) {
                // Estimar inicio y calcular duración
                LocalDate inicio = clienteDAO.estimarFechaInicioPorToken(token);
                int duracion = (int) ChronoUnit.DAYS.between(inicio, fin.plusDays(1));

                // Calcular días restantes con nueva lógica
                diasRestantes = calcularDiasRestantes(inicio, fin);

                // Deducir tipo de membresía
                switch (duracion) {
                    case 30  -> tipoDuracion = "Mensual";
                    case 60  -> tipoDuracion = "Bimestral";
                    case 90  -> tipoDuracion = "Trimestral";
                    case 180 -> tipoDuracion = "Semestral";
                    case 365 -> tipoDuracion = "Anual";
                    case 1   -> tipoDuracion = "Visita";
                    default   -> tipoDuracion = cliente.getTipoMembresia();
                }
            }

            boolean accesoVigente = (fin != null && !hoy.isAfter(fin));
            txtEstado.setText(accesoVigente ? "Activo" : "Vencido");

            if (accesoVigente) {
                // 1) Registrar asistencia en la base de datos
                int filas = asistenciaDAO.registrarAsistencia(
                    cliente.getIdCliente(),
                    LocalDateTime.now()
                );
                System.out.println("[DAO] Filas insertadas en attendance: " + filas);

                // 2) Preparar mensaje al usuario
                String mensaje;
                if (hoy.isEqual(fin)) {
                    mensaje = "<html>"
                      + "Acceso permitido. ¡Bienvenido, <b>" + cliente.getNombre() + "</b>!<br><br>"
                      + "Tu acceso es válido <b>solo hoy</b>.<br><br>"
                      + "<span style='color:orange; font-size:18pt;'>Último día de acceso</span>"
                      + "</html>";
                } else {
                    mensaje = "<html>"
                      + "Acceso permitido. ¡Bienvenido, <b>" + cliente.getNombre() + "</b>!<br><br>"
                      + "Tu membresía <b>" + tipoDuracion + "</b> vence el <b>" + fechaFinStr + "</b>.<br><br>"
                      + "<span style='color:red; font-size:20pt;'>" + diasRestantes
                      + " días restantes</span>"
                      + "</html>";
                }

                JOptionPane.showMessageDialog(this, mensaje, "Acceso Válido", JOptionPane.INFORMATION_MESSAGE);

            } else {
                String mensajeVencido = "<html>"
                  + "Lo sentimos, tu membresía ha vencido.<br><br>"
                  + "Fecha de vencimiento: <b>" + fechaFinStr + "</b><br><br>"
                  + "<span style='color:red;'>Renueva tu membresía para seguir disfrutando.</span>"
                  + "</html>";

                JOptionPane.showMessageDialog(this, mensajeVencido, "Membresía Vencida", JOptionPane.WARNING_MESSAGE);
            }
        } else {
            txtNombre.setText("");
            txtFecha.setText("");
            txtEstado.setText("Inactivo");

            JOptionPane.showMessageDialog(
                this,
                "Acceso denegado: token inválido o inactivo.",
                "Acceso DENEGADO",
                JOptionPane.ERROR_MESSAGE
            );
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Error al verificar token:\n" + ex.getMessage(),
            "Error SQL",
            JOptionPane.ERROR_MESSAGE
        );
    } finally {
        limpiarCampos();
    }
}


    
    public int calcularDiasRestantes(LocalDate inicio, LocalDate fin) {
    LocalDate hoy = LocalDate.now();

    // Si ya venció o estamos en el último día, días restantes = 0
    if (hoy.isAfter(fin)) {
        return 0;
    }

    // Incluimos el día final: es válido hasta las 23:59
    return (int) ChronoUnit.DAYS.between(hoy, fin.minusDays(1));
}


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTokenAcceso = new javax.swing.JPanel();
        lblTexto = new java.awt.Label();
        lblIngresarToken = new java.awt.Label();
        txtIngreseToken = new javax.swing.JTextField();
        lblNombre = new java.awt.Label();
        lblEstado = new java.awt.Label();
        txtNombre = new javax.swing.JTextField();
        txtEstado = new javax.swing.JTextField();
        btnNuevaConsulta = new javax.swing.JButton();
        btnRegresar = new javax.swing.JButton();
        txtIcono = new javax.swing.JLabel();
        lblFecha = new java.awt.Label();
        txtFecha = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMaximumSize(null);
        setPreferredSize(null);
        getContentPane().setLayout(new javax.swing.BoxLayout(getContentPane(), javax.swing.BoxLayout.LINE_AXIS));

        pnlTokenAcceso.setBackground(new java.awt.Color(255, 255, 255));
        pnlTokenAcceso.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTexto.setBackground(new java.awt.Color(255, 255, 255));
        lblTexto.setFont(new java.awt.Font("Dialog", 1, 70)); // NOI18N
        lblTexto.setForeground(new java.awt.Color(5, 1, 97));
        lblTexto.setText("Código de Acceso");
        pnlTokenAcceso.add(lblTexto, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 186, -1, 100));

        lblIngresarToken.setBackground(new java.awt.Color(255, 255, 255));
        lblIngresarToken.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblIngresarToken.setForeground(new java.awt.Color(5, 1, 97));
        lblIngresarToken.setText("Ingresar Token:");
        pnlTokenAcceso.add(lblIngresarToken, new org.netbeans.lib.awtextra.AbsoluteConstraints(509, 347, -1, -1));

        txtIngreseToken.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtIngreseToken.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtIngreseTokenActionPerformed(evt);
            }
        });
        pnlTokenAcceso.add(txtIngreseToken, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 350, 262, 35));

        lblNombre.setBackground(new java.awt.Color(255, 255, 255));
        lblNombre.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblNombre.setForeground(new java.awt.Color(5, 1, 97));
        lblNombre.setText("Nombre:");
        pnlTokenAcceso.add(lblNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(579, 416, 100, -1));

        lblEstado.setBackground(new java.awt.Color(255, 255, 255));
        lblEstado.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblEstado.setForeground(new java.awt.Color(5, 1, 97));
        lblEstado.setText("Estado:");
        pnlTokenAcceso.add(lblEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(598, 486, 90, -1));

        txtNombre.setEditable(false);
        txtNombre.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        pnlTokenAcceso.add(txtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 420, 262, 35));

        txtEstado.setEditable(false);
        txtEstado.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtEstado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtEstadoActionPerformed(evt);
            }
        });
        pnlTokenAcceso.add(txtEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(718, 486, 262, 35));

        btnNuevaConsulta.setBackground(new java.awt.Color(0, 118, 195));
        btnNuevaConsulta.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnNuevaConsulta.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevaConsulta.setText("NUEVA CONSULTA");
        btnNuevaConsulta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevaConsultaActionPerformed(evt);
            }
        });
        pnlTokenAcceso.add(btnNuevaConsulta, new org.netbeans.lib.awtextra.AbsoluteConstraints(494, 639, -1, -1));

        btnRegresar.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnRegresar.setForeground(new java.awt.Color(5, 1, 97));
        btnRegresar.setText("REGRESAR");
        btnRegresar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegresarActionPerformed(evt);
            }
        });
        pnlTokenAcceso.add(btnRegresar, new org.netbeans.lib.awtextra.AbsoluteConstraints(927, 639, 160, -1));
        pnlTokenAcceso.add(txtIcono, new org.netbeans.lib.awtextra.AbsoluteConstraints(296, 192, -1, -1));

        lblFecha.setBackground(new java.awt.Color(255, 255, 255));
        lblFecha.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblFecha.setForeground(new java.awt.Color(5, 1, 97));
        lblFecha.setText("Fecha:");
        pnlTokenAcceso.add(lblFecha, new org.netbeans.lib.awtextra.AbsoluteConstraints(608, 556, 80, -1));

        txtFecha.setEditable(false);
        txtFecha.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtFecha.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFechaActionPerformed(evt);
            }
        });
        pnlTokenAcceso.add(txtFecha, new org.netbeans.lib.awtextra.AbsoluteConstraints(718, 556, 262, 35));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/logochetrain.png"))); // NOI18N
        pnlTokenAcceso.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 320));

        getContentPane().add(pnlTokenAcceso);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtIngreseTokenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIngreseTokenActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIngreseTokenActionPerformed

    private void txtEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEstadoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtEstadoActionPerformed

    private void btnNuevaConsultaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaConsultaActionPerformed
        // TODO add your handling code here:
        int respuesta = JOptionPane.showConfirmDialog(
            this,
            "¿Estás seguro que deseas realizar una nueva consulta?" ,
            "Advertencia",
            JOptionPane.YES_NO_OPTION
        );
         if (respuesta == JOptionPane.YES_OPTION){ 
        txtNombre.setText("");
        txtFecha.setText("");
        txtEstado.setText("");}
    }//GEN-LAST:event_btnNuevaConsultaActionPerformed

    private void btnRegresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegresarActionPerformed
        // TODO add your handling code here:
    String rolUsuarioActual = com.mycompany.checktrain.session.SesionUsuario.getInstancia().getRol();
        if ("Recepcionista".equals(rolUsuarioActual)) {
        // Si el rol es Recepcionista, redirige a MenuRecepcionista
        com.mycompany.checktrain.util.NavegacionManager.redirigirDespuesDeLogin(rolUsuarioActual, this);
    } else if ("Gerente".equals(rolUsuarioActual)) {
        // Si el rol es Gerente, redirige a Ventana2
        com.mycompany.checktrain.util.NavegacionManager.redirigirDespuesDeLogin(rolUsuarioActual, this);
    } else {
        // Manejar otros roles o un rol desconocido si aplica
        javax.swing.JOptionPane.showMessageDialog(this, "Rol de usuario no reconocido. No se puede regresar al menú.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        this.dispose();
    }

    }//GEN-LAST:event_btnRegresarActionPerformed

    private void txtFechaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFechaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaActionPerformed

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
            java.util.logging.Logger.getLogger(TokenAcceso.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(TokenAcceso.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(TokenAcceso.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(TokenAcceso.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new TokenAcceso().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnNuevaConsulta;
    private javax.swing.JButton btnRegresar;
    private javax.swing.JLabel jLabel1;
    private java.awt.Label lblEstado;
    private java.awt.Label lblFecha;
    private java.awt.Label lblIngresarToken;
    private java.awt.Label lblNombre;
    private java.awt.Label lblTexto;
    private javax.swing.JPanel pnlTokenAcceso;
    private javax.swing.JTextField txtEstado;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JLabel txtIcono;
    private javax.swing.JTextField txtIngreseToken;
    private javax.swing.JTextField txtNombre;
    // End of variables declaration//GEN-END:variables
}
