/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.checktrain;
import com.mycompany.checktrain.util.FormularioUtils;
import com.mycompany.modelo.Usuario;
import com.mycompany.dao.UsuarioDAO;
import com.mycompany.dao.impl.UsuarioDAOImpl;
import javax.swing.JOptionPane;
import com.mycompany.checktrain.util.ValidacionGeneral;
import java.awt.Component;
import javax.swing.ImageIcon;
import com.mycompany.checktrain.util.ControlBloqueoTemporizado;
import javax.swing.JFrame;
import com.mycompany.checktrain.session.SesionUsuario;
import com.mycompany.checktrain.util.NavegacionManager;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
/**
 *
 * @author saman
 */
public class Ventana1 extends javax.swing.JFrame {
    private boolean mostrarClave = false;
    private ImageIcon iconoVer;
    private ImageIcon iconoOcultar;    

    /**
     * Creates new form Ventana1
     */
    
    
   public Ventana1() {
        initComponents();
        pack();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(new java.awt.Color(255, 255, 255));

        inicializarIconosClave();
        FuncionesEsteticas();
        nombrarCampos();

        // Validamos gerentes activos justo cuando la ventana queda visible
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
                int gerentesActivos = usuarioDAO.contarGerentesActivos();
                if (gerentesActivos == 0) {
                    JOptionPane.showMessageDialog(
                        Ventana1.this,
                        "No se encontraron gerentes activos.\n" +
                        "Por favor, registre el primer usuario gerente.",
                        "Registro de Gerente Necesario",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    new NuevoUsuario().setVisible(true);
                    dispose();
                }
            }
        });
    }

    private void nombrarCampos() {
        txtAdministracion.setName("Usuario");
        txtContrasena.setName("Contraseña");
    }
    
    private void FuncionesEsteticas() {
        FormularioUtils.configurarAvanceConEnter(
            new Component[]{txtAdministracion, txtContrasena},
            btnIniciarSesion
        );
       
    }
    private void inicializarIconosClave() {
        iconoVer = new ImageIcon(getClass().getResource("/view.png"));
        iconoOcultar = new ImageIcon(getClass().getResource("/hide.png"));
        btnVerNover.setIcon(iconoOcultar); // Oculta por defecto
    }
    
    // Método separado para validación de campos
    private boolean validarCampos(String nombre, String contraseña) {
        String campoFaltante = ValidacionGeneral.validarCampos(
            new Component[]{txtAdministracion, txtContrasena}
        );
        if (campoFaltante != null) {
            JOptionPane.showMessageDialog(this, "El campo '" + campoFaltante + "' está vacío.");
            return false;
        }

        if (!ValidacionGeneral.tieneLongitudMinima(contraseña, 8)) {
            JOptionPane.showMessageDialog(this, "La contraseña debe tener al menos 8 caracteres.");
            return false;
        }
        return true;
    }

    // Método separado para autenticación exitosa
    private void manejarAutenticacionExitosa(UsuarioDAO dao, String nombre, String contraseña) {
        String rol = dao.obtenerRolPorCredenciales(nombre, contraseña);
        if (rol != null) {
            SesionUsuario.getInstancia().iniciarSesion(nombre, rol);
            FormularioUtils.reiniciarIntentos();
            btnIniciarSesion.setEnabled(true);

            JOptionPane.showMessageDialog(this, "✅ Bienvenido " + nombre);
            NavegacionManager.redirigirDespuesDeLogin(rol, this);
        }
    }

    // Método separado para intentos fallidos (como ya lo tenías)
    private void manejarIntentoFallido() {
        boolean bloqueado = FormularioUtils.registrarIntentoFallido();
        int restantes = FormularioUtils.getMaxIntentos() - FormularioUtils.getIntentosFallidos();

        if (bloqueado) {
            ControlBloqueoTemporizado.bloquearBotonTemporalmente(
                btnIniciarSesion,
                this,
                30000,
                "🔓 Puedes volver a intentar iniciar sesión."
            );
            JOptionPane.showMessageDialog(this, 
                "⚠️ Has excedido el número máximo de intentos. El botón ha sido bloqueado por 30 segundos.");
        } else {
            JOptionPane.showMessageDialog(this, 
                "❌ Usuario o contraseña incorrectos. Intentos restantes: " + restantes);
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlLogin = new javax.swing.JPanel();
        lblUsuario = new java.awt.Label();
        txtAdministracion = new javax.swing.JTextField();
        lblContraseña = new java.awt.Label();
        txtIcono = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        btnIniciarSesion = new javax.swing.JButton();
        btnAñadirNuevoUsuario = new javax.swing.JButton();
        txtContrasena = new javax.swing.JPasswordField();
        txtIcono1 = new javax.swing.JLabel();
        btnVerNover = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));
        setMaximumSize(null);
        setPreferredSize(null);
        getContentPane().setLayout(new javax.swing.BoxLayout(getContentPane(), javax.swing.BoxLayout.LINE_AXIS));

        pnlLogin.setBackground(new java.awt.Color(255, 255, 255));
        pnlLogin.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblUsuario.setBackground(new java.awt.Color(255, 255, 255));
        lblUsuario.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblUsuario.setForeground(new java.awt.Color(5, 1, 97));
        lblUsuario.setPreferredSize(new java.awt.Dimension(99, 28));
        lblUsuario.setText("Usuario");
        pnlLogin.add(lblUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(627, 392, 131, -1));

        txtAdministracion.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtAdministracion.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        txtAdministracion.setToolTipText("");
        txtAdministracion.setMinimumSize(new java.awt.Dimension(64, 32));
        txtAdministracion.setName(""); // NOI18N
        txtAdministracion.setOpaque(true);
        txtAdministracion.setPreferredSize(new java.awt.Dimension(64, 34));
        txtAdministracion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAdministracionActionPerformed(evt);
            }
        });
        pnlLogin.add(txtAdministracion, new org.netbeans.lib.awtextra.AbsoluteConstraints(627, 432, 280, 37));

        lblContraseña.setBackground(new java.awt.Color(255, 255, 255));
        lblContraseña.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblContraseña.setForeground(new java.awt.Color(5, 1, 97));
        lblContraseña.setText("Contraseña");
        pnlLogin.add(lblContraseña, new org.netbeans.lib.awtextra.AbsoluteConstraints(627, 494, 130, -1));
        pnlLogin.add(txtIcono, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/logosoft.jpg"))); // NOI18N
        pnlLogin.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 3, 490, 150));

        btnIniciarSesion.setBackground(new java.awt.Color(0, 118, 195));
        btnIniciarSesion.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnIniciarSesion.setForeground(new java.awt.Color(255, 255, 255));
        btnIniciarSesion.setText("Iniciar sesión");
        btnIniciarSesion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIniciarSesionActionPerformed(evt);
            }
        });
        pnlLogin.add(btnIniciarSesion, new org.netbeans.lib.awtextra.AbsoluteConstraints(627, 603, 280, -1));

        btnAñadirNuevoUsuario.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnAñadirNuevoUsuario.setForeground(new java.awt.Color(0, 118, 195));
        btnAñadirNuevoUsuario.setText("Añadir nuevo usuario");
        btnAñadirNuevoUsuario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAñadirNuevoUsuarioActionPerformed(evt);
            }
        });
        pnlLogin.add(btnAñadirNuevoUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(627, 653, 280, -1));

        txtContrasena.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtContrasena.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        txtContrasena.setMinimumSize(new java.awt.Dimension(64, 32));
        txtContrasena.setNextFocusableComponent(btnIniciarSesion);
        txtContrasena.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtContrasenaActionPerformed(evt);
            }
        });
        pnlLogin.add(txtContrasena, new org.netbeans.lib.awtextra.AbsoluteConstraints(627, 534, 280, 34));

        txtIcono1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/logochetrain.png"))); // NOI18N
        pnlLogin.add(txtIcono1, new org.netbeans.lib.awtextra.AbsoluteConstraints(597, 102, -1, 290));

        btnVerNover.setForeground(new java.awt.Color(5, 1, 97));
        btnVerNover.setContentAreaFilled(false);
        btnVerNover.setFocusPainted(false);
        btnVerNover.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVerNoverActionPerformed(evt);
            }
        });
        pnlLogin.add(btnVerNover, new org.netbeans.lib.awtextra.AbsoluteConstraints(925, 534, 39, 34));

        getContentPane().add(pnlLogin);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtAdministracionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAdministracionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAdministracionActionPerformed

    private void btnIniciarSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIniciarSesionActionPerformed

    // 1. Obtener y validar datos básicos
        String nombre = txtAdministracion.getText();
        String contraseña = new String(txtContrasena.getPassword());
       /* if (nombre.startsWith(" ") || nombre.endsWith(" ")) {
    JOptionPane.showMessageDialog(this,
        "Tu nombre de usuario contiene espacios al inicio o final.\nAsegúrate de escribirlo exactamente como lo registraste.",
        "Aviso", JOptionPane.INFORMATION_MESSAGE);
}*/
    
        if (!validarCampos(nombre, contraseña)) {
             return;
        }
    
    // 2. Crear objeto Usuario con las credenciales
    Usuario usuario = new Usuario();
    usuario.setNombreUsuarioSistema(nombre);
    usuario.setContrasenaUS(contraseña);
    
    // 3. Validar con el DAO
    UsuarioDAO dao = new UsuarioDAOImpl();
    
    try {
        // Primero verificar si el usuario existe y su estado
        String estadoUsuario = ((UsuarioDAOImpl) dao).validarEstadoUsuario(nombre, contraseña);
        
        switch (estadoUsuario) {
            case "valido":
                manejarAutenticacionExitosa(dao, nombre, contraseña);
                break;
                
            case "inactivo":
                JOptionPane.showMessageDialog(this, 
                    "Cuenta inactiva\nNo puedes acceder porque tu cuenta está desactivada.\nPor favor, contacta al gerente.",
                    "Cuenta Desactivada", 
                    JOptionPane.WARNING_MESSAGE);
                break;
                
            case "incorrecto":
                manejarIntentoFallido();
                break;
                
            default:
                JOptionPane.showMessageDialog(this, 
                    "❌ Error al validar usuario: " + estadoUsuario, 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                break;
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, 
            "Error al conectar con la base de datos: " + e.getMessage(),
            "Error", 
            JOptionPane.ERROR_MESSAGE);
    }

    }//GEN-LAST:event_btnIniciarSesionActionPerformed

    private void btnAñadirNuevoUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAñadirNuevoUsuarioActionPerformed
        // TODO add your handling code here:}
    ValidarRol dialogoAdmin = new ValidarRol(this, true);
    dialogoAdmin.setLocationRelativeTo(this);
    dialogoAdmin.setVisible(true); 
    if (dialogoAdmin.isValidacionExitosa()) {
        NuevoUsuario nuevoUsuarioWindow = new NuevoUsuario(); 
        nuevoUsuarioWindow.setVisible(true); 
        this.dispose(); 
    }
    }//GEN-LAST:event_btnAñadirNuevoUsuarioActionPerformed

    private void btnVerNoverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerNoverActionPerformed
        // TODO add your handling code here:
        mostrarClave = !mostrarClave;

        if (mostrarClave) {
            txtContrasena.setEchoChar((char) 0); // Muestra la contraseña
            btnVerNover.setIcon(iconoVer);
        } else {
            txtContrasena.setEchoChar('•'); // Oculta con puntitos
            btnVerNover.setIcon(iconoOcultar);
        }
    }//GEN-LAST:event_btnVerNoverActionPerformed

    private void txtContrasenaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtContrasenaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtContrasenaActionPerformed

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
            java.util.logging.Logger.getLogger(Ventana1.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Ventana1.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Ventana1.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Ventana1.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
         try {
            FlatLightLaf.setup(); 
        }
         catch (Exception ex) { // Cambiado a Exception para capturar cualquier error de LookAndFeel
            java.util.logging.Logger.getLogger(Ventana1.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        
        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Ventana1().setVisible(true);
            }
        });
    }
        

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAñadirNuevoUsuario;
    private javax.swing.JButton btnIniciarSesion;
    private javax.swing.JButton btnVerNover;
    private javax.swing.JLabel jLabel1;
    private java.awt.Label lblContraseña;
    private java.awt.Label lblUsuario;
    private javax.swing.JPanel pnlLogin;
    private javax.swing.JTextField txtAdministracion;
    private javax.swing.JPasswordField txtContrasena;
    private javax.swing.JLabel txtIcono;
    private javax.swing.JLabel txtIcono1;
    // End of variables declaration//GEN-END:variables
}
