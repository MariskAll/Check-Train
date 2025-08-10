/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.checktrain;
import javax.swing.JFrame;
import com.mycompany.checktrain.util.NavegacionManager;
// File handling
import java.io.File;
import java.io.FileWriter;

// Swing components
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;

// JDBC
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.time.LocalDate;
import java.sql.*;

// JSON (assuming org.json)
import org.json.JSONObject;
import org.json.JSONArray;
import com.mycompany.checktrain.conexionDB.ConexionBase;


/**
 *
 * @author saman
 */
public class Ventana2 extends javax.swing.JFrame {

    /**
     * Creates new form Ventana2
     */
    public Ventana2() {
        initComponents();
        pack();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
       getContentPane().setBackground(new java.awt.Color(255,255,255));
        
    }
    // Método mejorado para respaldo específico de gym
private void respaldarDatosGym() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Guardar respaldo del Gimnasio");
    fileChooser.setSelectedFile(new File("respaldo_gym_" + LocalDate.now() + ".json"));
    
    if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
        File archivoDestino = fileChooser.getSelectedFile();
        int tablasProcesadas = 0;
        StringBuilder reporte = new StringBuilder();
        
        try (Connection conn = ConexionBase.getConnection()) {
            JSONObject jsonCompleto = new JSONObject();
            
            // Lista exacta de tablas según tu esquema
            String[] tablasGym = {
                "Cliente", "TIPO_MEMBRESIA", "MEMBRESIA", 
                "PAGO", "USUARIO_SISTEMA", "attendance"
            };
            
            for (String tabla : tablasGym) {
                try {
                    JSONArray datosTabla = new JSONArray();
                    
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT * FROM " + tabla)) {
                        
                        ResultSetMetaData meta = rs.getMetaData();
                        while (rs.next()) {
                            JSONObject fila = new JSONObject();
                            for (int i = 1; i <= meta.getColumnCount(); i++) {
                                // Manejo especial para fechas y valores nulos
                                Object valor = rs.getObject(i);
                                fila.put(meta.getColumnName(i), valor != null ? valor : JSONObject.NULL);
                            }
                            datosTabla.put(fila);
                        }
                    }
                    
                    jsonCompleto.put(tabla, datosTabla);
                    tablasProcesadas++;
                    reporte.append("✓ ").append(tabla).append("\n");
                    
                } catch (SQLException e) {
                    reporte.append("✗ ").append(tabla).append(": ").append(e.getMessage()).append("\n");
                    continue;
                }
            }
            
            // Escribir archivo JSON
            try (FileWriter fw = new FileWriter(archivoDestino)) {
                fw.write(jsonCompleto.toString(2)); // Formato legible
            }
            
            // Mostrar reporte de respaldo
            String mensajeExito = "<html><b>Respaldo completado:</b><br>" +
                tablasProcesadas + "/" + tablasGym.length + " tablas procesadas<br><br>" +
                "<pre>" + reporte.toString() + "</pre></html>";
            
            JOptionPane.showMessageDialog(this, mensajeExito, 
                "Respaldo Exitoso", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error durante el respaldo:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}

private void mostrarVersionGym() {
    String versionInfo = "<html><div style='width: 300px;'>" +
        "<h2 style='color: #0066cc;'>CheckTrain Gym System</h2>" +
        "<p><b>Versión:</b> 1.0</p>" +
        "<p><b>Base de datos:</b> PruebaMunecos_gym</p>" +
        "<p><b>Tablas:</b> Cliente, Membresías, Pagos, etc.</p>" +
        "<p><b>© 2025</b> SoftNamic</p>" +
        "</div></html>";
    
    JOptionPane.showMessageDialog(this, versionInfo, 
        "Versión del Sistema", JOptionPane.INFORMATION_MESSAGE);
}

private void mostrarAyudaGym() {
    String ayuda = "<html><div style='width: 350px;'>" +
         "<h2 style='color: #0066cc;'>Ayuda del Gimnasio</h2>" +
        "<p><b>Respaldar Datos:</b> Crea copia de seguridad en formato JSON</p>" +
        "<p><b>Soporte Técnico:</b></p>" +
        "<ul>" +
        "<li><b>Teléfono:</b>+52 221 956 4856 </li>" +
        "<li><b>Email:</b> checkandtrainssuport@gmail.com </li>" +
        "</ul>" +
        "<p><b>Horario de atención:</b> 16:00 - 20:00</p>" +
        "</div></html>";
    
    JOptionPane.showMessageDialog(this, ayuda, 
        "Ayuda del Sistema", JOptionPane.PLAIN_MESSAGE);
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMenuGerente = new javax.swing.JPanel();
        btnRegistrarCli = new javax.swing.JButton();
        btnListaCli = new javax.swing.JButton();
        btnRegistrarPago = new javax.swing.JButton();
        btnTokenAcceso = new javax.swing.JButton();
        btnReportes = new javax.swing.JButton();
        txtIcono = new javax.swing.JLabel();
        btnListaUsuarios = new javax.swing.JButton();
        btnMembresias = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        btnCerrarSesion = new javax.swing.JButton();
        btnAcercaDe = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new javax.swing.BoxLayout(getContentPane(), javax.swing.BoxLayout.LINE_AXIS));

        pnlMenuGerente.setBackground(new java.awt.Color(255, 255, 255));
        pnlMenuGerente.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnRegistrarCli.setBackground(new java.awt.Color(0, 118, 195));
        btnRegistrarCli.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        btnRegistrarCli.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarCli.setIcon(new javax.swing.ImageIcon(getClass().getResource("/blue_user_client_person_12581.png"))); // NOI18N
        btnRegistrarCli.setText("Nuevo Cliente");
        btnRegistrarCli.setMaximumSize(new java.awt.Dimension(168, 32));
        btnRegistrarCli.setMinimumSize(new java.awt.Dimension(168, 32));
        btnRegistrarCli.setNextFocusableComponent(btnRegistrarPago);
        btnRegistrarCli.setPreferredSize(new java.awt.Dimension(168, 32));
        btnRegistrarCli.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarCliActionPerformed(evt);
            }
        });
        pnlMenuGerente.add(btnRegistrarCli, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 330, 500, 70));

        btnListaCli.setBackground(new java.awt.Color(0, 118, 195));
        btnListaCli.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        btnListaCli.setForeground(new java.awt.Color(255, 255, 255));
        btnListaCli.setIcon(new javax.swing.ImageIcon(getClass().getResource("/blue_users_customers_clients_people_12438.png"))); // NOI18N
        btnListaCli.setText("Lista de Clientes");
        btnListaCli.setNextFocusableComponent(btnListaUsuarios);
        btnListaCli.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnListaCliActionPerformed(evt);
            }
        });
        pnlMenuGerente.add(btnListaCli, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 330, 500, 70));

        btnRegistrarPago.setBackground(new java.awt.Color(0, 118, 195));
        btnRegistrarPago.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        btnRegistrarPago.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarPago.setIcon(new javax.swing.ImageIcon(getClass().getResource("/factura.png"))); // NOI18N
        btnRegistrarPago.setText("Registrar Pago");
        btnRegistrarPago.setMaximumSize(new java.awt.Dimension(168, 32));
        btnRegistrarPago.setMinimumSize(new java.awt.Dimension(168, 32));
        btnRegistrarPago.setNextFocusableComponent(btnTokenAcceso);
        btnRegistrarPago.setPreferredSize(new java.awt.Dimension(168, 32));
        btnRegistrarPago.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarPagoActionPerformed(evt);
            }
        });
        pnlMenuGerente.add(btnRegistrarPago, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 440, 500, 70));

        btnTokenAcceso.setBackground(new java.awt.Color(0, 118, 195));
        btnTokenAcceso.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        btnTokenAcceso.setForeground(new java.awt.Color(255, 255, 255));
        btnTokenAcceso.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bluearrowright_azul_flech_12476.png"))); // NOI18N
        btnTokenAcceso.setText("Código de Acceso");
        btnTokenAcceso.setHideActionText(true);
        btnTokenAcceso.setMaximumSize(new java.awt.Dimension(168, 32));
        btnTokenAcceso.setMinimumSize(new java.awt.Dimension(168, 32));
        btnTokenAcceso.setNextFocusableComponent(btnListaCli);
        btnTokenAcceso.setPreferredSize(new java.awt.Dimension(168, 32));
        btnTokenAcceso.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTokenAccesoActionPerformed(evt);
            }
        });
        pnlMenuGerente.add(btnTokenAcceso, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 550, 500, 70));

        btnReportes.setBackground(new java.awt.Color(0, 118, 195));
        btnReportes.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        btnReportes.setForeground(new java.awt.Color(255, 255, 255));
        btnReportes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/informe.png"))); // NOI18N
        btnReportes.setText("Generar Reportes");
        btnReportes.setMaximumSize(new java.awt.Dimension(168, 32));
        btnReportes.setMinimumSize(new java.awt.Dimension(168, 32));
        btnReportes.setNextFocusableComponent(btnRegistrarCli);
        btnReportes.setPreferredSize(new java.awt.Dimension(168, 32));
        btnReportes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReportesActionPerformed(evt);
            }
        });
        pnlMenuGerente.add(btnReportes, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 660, 500, 70));

        txtIcono.setIcon(new javax.swing.ImageIcon(getClass().getResource("/logochetrain.png"))); // NOI18N
        pnlMenuGerente.add(txtIcono, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 320));

        btnListaUsuarios.setBackground(new java.awt.Color(0, 118, 195));
        btnListaUsuarios.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        btnListaUsuarios.setForeground(new java.awt.Color(255, 255, 255));
        btnListaUsuarios.setIcon(new javax.swing.ImageIcon(getClass().getResource("/lista.png"))); // NOI18N
        btnListaUsuarios.setText("Lista Usuarios");
        btnListaUsuarios.setNextFocusableComponent(btnMembresias);
        btnListaUsuarios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnListaUsuariosActionPerformed(evt);
            }
        });
        pnlMenuGerente.add(btnListaUsuarios, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 440, 500, 70));

        btnMembresias.setBackground(new java.awt.Color(0, 118, 195));
        btnMembresias.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        btnMembresias.setForeground(new java.awt.Color(255, 255, 255));
        btnMembresias.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Membresia.png"))); // NOI18N
        btnMembresias.setText(" Membresías");
        btnMembresias.setMaximumSize(new java.awt.Dimension(168, 32));
        btnMembresias.setMinimumSize(new java.awt.Dimension(168, 32));
        btnMembresias.setNextFocusableComponent(btnReportes);
        btnMembresias.setPreferredSize(new java.awt.Dimension(168, 32));
        btnMembresias.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMembresiasActionPerformed(evt);
            }
        });
        pnlMenuGerente.add(btnMembresias, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 550, 500, 70));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 70)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(5, 1, 97));
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/casa.png"))); // NOI18N
        jLabel2.setText("Menú Principal");
        pnlMenuGerente.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(444, 96, 650, 120));

        btnCerrarSesion.setBackground(new java.awt.Color(0, 118, 195));
        btnCerrarSesion.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        btnCerrarSesion.setForeground(new java.awt.Color(255, 255, 255));
        btnCerrarSesion.setIcon(new javax.swing.ImageIcon(getClass().getResource("/delete.png"))); // NOI18N
        btnCerrarSesion.setText("Cerrar Sesión");
        btnCerrarSesion.setMaximumSize(new java.awt.Dimension(168, 32));
        btnCerrarSesion.setMinimumSize(new java.awt.Dimension(168, 32));
        btnCerrarSesion.setNextFocusableComponent(btnRegistrarCli);
        btnCerrarSesion.setPreferredSize(new java.awt.Dimension(168, 32));
        btnCerrarSesion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCerrarSesionActionPerformed(evt);
            }
        });
        pnlMenuGerente.add(btnCerrarSesion, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 660, 500, 70));

        btnAcercaDe.setBackground(new java.awt.Color(210, 232, 248));
        btnAcercaDe.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnAcercaDe.setForeground(new java.awt.Color(0, 118, 195));
        btnAcercaDe.setText("Acerca de...");
        btnAcercaDe.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnAcercaDe.setBorderPainted(false);
        btnAcercaDe.setNextFocusableComponent(btnRegistrarCli);
        btnAcercaDe.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAcercaDeActionPerformed(evt);
            }
        });
        pnlMenuGerente.add(btnAcercaDe, new org.netbeans.lib.awtextra.AbsoluteConstraints(1260, 0, 160, 49));

        getContentPane().add(pnlMenuGerente);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRegistrarCliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarCliActionPerformed
        // TODO add your handling code here:
        NavegacionManager.manejarNavegacionPorRol(this, "btnRegistrarCli");
    }//GEN-LAST:event_btnRegistrarCliActionPerformed

    private void btnRegistrarPagoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarPagoActionPerformed
        // TODO add your handling code here:
        NavegacionManager.manejarNavegacionPorRol(this, "btnRegistrarPago");
    }//GEN-LAST:event_btnRegistrarPagoActionPerformed

    private void btnTokenAccesoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTokenAccesoActionPerformed
        // TODO add your handling code here:
        NavegacionManager.manejarNavegacionPorRol(this, "btnTokenDeAcceso");
    }//GEN-LAST:event_btnTokenAccesoActionPerformed

    private void btnReportesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportesActionPerformed
        // TODO add your handling code here:
        NavegacionManager.manejarNavegacionPorRol(this, "btnReportes");
    }//GEN-LAST:event_btnReportesActionPerformed

    private void btnListaCliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnListaCliActionPerformed
        // TODO add your handling code here:
        NavegacionManager.manejarNavegacionPorRol(this, "btnListaCli");
    }//GEN-LAST:event_btnListaCliActionPerformed

    private void btnListaUsuariosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnListaUsuariosActionPerformed
        // TODO add your handling code here:
        NavegacionManager.manejarNavegacionPorRol(this, "btnListaUsuarios");
    }//GEN-LAST:event_btnListaUsuariosActionPerformed

    private void btnMembresiasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMembresiasActionPerformed
        // TODO add your handling code here:
        NavegacionManager.manejarNavegacionPorRol(this, "btnMembresias");
    }//GEN-LAST:event_btnMembresiasActionPerformed

    private void btnCerrarSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarSesionActionPerformed
        // TODO add your handling code here:
        NavegacionManager.manejarNavegacionPorRol(this, "btnCerrarSesion");
    }//GEN-LAST:event_btnCerrarSesionActionPerformed

    private void btnAcercaDeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAcercaDeActionPerformed
        // TODO add your handling code here:
        JPopupMenu menuAcercaDe = new JPopupMenu();
    
    // Opción de respaldo con icono
    JMenuItem itemRespaldo = new JMenuItem("Respaldar Datos");
    itemRespaldo.addActionListener(e -> respaldarDatosGym());
    menuAcercaDe.add(itemRespaldo);
    
    // Opción de versión
    JMenuItem itemVersion = new JMenuItem("Versión del Sistema");
    itemVersion.addActionListener(e -> mostrarVersionGym());
    menuAcercaDe.add(itemVersion);
    
    // Opción de ayuda
    JMenuItem itemAyuda = new JMenuItem("Ayuda y Soporte");
    itemAyuda.addActionListener(e -> mostrarAyudaGym());
    menuAcercaDe.add(itemAyuda);
    
    menuAcercaDe.show(btnAcercaDe, 0, btnAcercaDe.getHeight());
    }//GEN-LAST:event_btnAcercaDeActionPerformed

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
            java.util.logging.Logger.getLogger(Ventana2.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Ventana2.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Ventana2.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Ventana2.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Ventana2().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAcercaDe;
    private javax.swing.JButton btnCerrarSesion;
    private javax.swing.JButton btnListaCli;
    private javax.swing.JButton btnListaUsuarios;
    private javax.swing.JButton btnMembresias;
    private javax.swing.JButton btnRegistrarCli;
    private javax.swing.JButton btnRegistrarPago;
    private javax.swing.JButton btnReportes;
    private javax.swing.JButton btnTokenAcceso;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel pnlMenuGerente;
    private javax.swing.JLabel txtIcono;
    // End of variables declaration//GEN-END:variables

    private void configurarPantallaCompleta() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
