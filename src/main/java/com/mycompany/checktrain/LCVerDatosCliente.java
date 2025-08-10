/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.checktrain;

import com.mycompany.dao.ClienteDAO;
import com.mycompany.dao.MembresiaDAO;
import com.mycompany.dao.impl.ClienteDAOImpl;
import com.mycompany.dao.impl.MembresiaDAOImpl;
import com.mycompany.modelo.Cliente;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.ImageIcon;
import java.awt.BorderLayout;
import javax.swing.JFrame;
import java.awt.image.BufferedImage;
import com.mycompany.checktrain.RCTokenGenerado;
import com.mycompany.checktrain.util.QRCodeUtils;
import com.mycompany.dao.TipoMembresiaDAO;
import com.mycompany.dao.impl.TipoMembresiaDAOImpl;
import com.mycompany.modelo.TipoMembresia;
import javax.swing.JOptionPane;
import com.mycompany.modelo.Membresia;
import java.awt.Color;
import java.awt.Font;
import java.util.List;

/**
 *
 * @author aiman
 */
public class LCVerDatosCliente extends javax.swing.JFrame {
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private Cliente clienteActual;
    private final ListaClientes listaClientesFrame;
    private final int idCliente;
private final TipoMembresiaDAO tipoMembresiaDAO = new TipoMembresiaDAOImpl();


     private final MembresiaDAO membresiaDAO = new MembresiaDAOImpl();
    /**
     * Creates new form LCVerDatosCliente
     * @param idCliente
     * @param listaClientesFrame
     */
    public LCVerDatosCliente(int idCliente, ListaClientes listaClientesFrame) {
        initComponents();
        this.idCliente = idCliente;
        this.listaClientesFrame = listaClientesFrame;
        pack();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(new java.awt.Color(255,255,255));
        cargarComboTipos();
        cargarDatosCliente(); 

this.addWindowFocusListener(new java.awt.event.WindowAdapter() {
    @Override
    public void windowGainedFocus(java.awt.event.WindowEvent e) {
        cargarDatosCliente();
    }
});
        habilitarCampos(false);

    }
   /* private String nombreDuracion(int duracionDias) {
    switch (duracionDias) {
        case 15: return "Visital";
        case 30: return "Mensual";
        case 60: return "Bimestral";
        case 90: return "Trimestral";
        case 180: return "Semestral";
        default: return duracionDias + " días";
    }
}*/

     private void cargarComboTipos() { // Este método es para cmbMembresia (duración)
        try {
            cmbMembresia.removeAllItems(); // Limpia los ítems existentes en cmbMembresia

            // Obtener todos los tipos de membresía de la base de datos
            List<TipoMembresia> todosLosTipos = tipoMembresiaDAO.listarTodos();

            // Filtrar y añadir solo los tipos de membresía que representan duraciones
            for (TipoMembresia t : todosLosTipos) {
                // Filtra por duracionDias. Si el TipoMembresia tiene una duración en días (> 0),
                // se considera una membresía de "duración" y se añade al combo cmbMembresia.
                // Los que tienen duracionDias <= 0 (o null si lo manejas así) se asumen como categorías.
                if (t.getDuracion() > 0) { // Asume que duracionDias > 0 indica una membresía de duración
                    cmbMembresia.addItem(t.getTipo());
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "No se pudieron cargar los tipos de membresía:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    private void cargarDatosCliente() {
        try {
            
            clienteActual = clienteDAO.obtenerClientePorId(idCliente);
            if (clienteActual == null) {
                JOptionPane.showMessageDialog(this,
                    "No se encontraron los datos del cliente con el ID especificado.",
                    "Error", JOptionPane.ERROR_MESSAGE);
                this.dispose();
                return;
            }

            // Datos personales
            txtNombre.setText(clienteActual.getNombre());
            txtApPaterno.setText(clienteActual.getApellidoPaterno());
            txtApMaterno.setText(clienteActual.getApellidoMaterno());
            txtTelefono.setText(clienteActual.getTelefonoMovil());
            txtCorreo.setText(clienteActual.getCorreoElectronico());
            txtCiudad.setText(clienteActual.getCiudad());
            txtCalle.setText(clienteActual.getCalle());
            txtColonia.setText(clienteActual.getColonia());
            txtCodigoPostal.setText(clienteActual.getCodigoPostal());

            // Fechas
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            txtNacimiento.setText(clienteActual.getFechaNacimiento() != null ?
                sdf.format(clienteActual.getFechaNacimiento()) : "");
            txtRegistro.setText(clienteActual.getFechaRegistro() != null ?
                sdf.format(clienteActual.getFechaRegistro()) : "");

            // Token y estado
            txtToken.setText(clienteActual.getToken() != null ? clienteActual.getToken() : "");
            txtEstado.setText(clienteActual.getEstadoToken() == 1 ? "Activo" : "Inactivo");

            // Cargar cmbTMembresia (Tipo de Membresía: Público General, Estudiantes)
            // ESTE ES EL CÓDIGO QUE DEBES AÑADIR O ASEGURARTE DE QUE ESTÉ PRESENTE
            if (clienteActual.getTipoMembresia() != null && !clienteActual.getTipoMembresia().isEmpty()) {
                boolean encontradoTMembresia = false;
                for (int i = 0; i < cmbTMembresia.getItemCount(); i++) {
                    if (cmbTMembresia.getItemAt(i).equals(clienteActual.getTipoMembresia())) {
                        cmbTMembresia.setSelectedIndex(i);
                        encontradoTMembresia = true;
                        break;
                    }
                }
                if (!encontradoTMembresia) {
                    // Si el tipo de membresía no está en el combo (lo cual no debería pasar con los valores esperados)
                    // se agrega y se selecciona como respaldo.
                    cmbTMembresia.addItem(clienteActual.getTipoMembresia());
                    cmbTMembresia.setSelectedItem(clienteActual.getTipoMembresia());
                }
            } else {
                cmbTMembresia.setSelectedIndex(0); // Selecciona el primer ítem si no hay valor
            }

            // Membresía (duración: Mensual, Bimestral, etc.) - Lógica existente para cmbMembresia
            System.out.println(">>> DEBUG:cargarDatosCliente para ID=" + idCliente);
            Membresia memb = membresiaDAO.obtenerMembresiaActivaPorCliente(idCliente);
            System.out.println(">>> DEBUG: Membresía activa encontrada → " + memb);
            if (memb != null) {
                TipoMembresia tipo = tipoMembresiaDAO.obtenerPorId(memb.getIdTipoMembresia());
                if (tipo != null) {
                    String tipoMembresiaDuracion = tipo.getTipo(); // Usar una variable diferente para claridad
                    boolean encontradoDuracion = false;

                    // Buscar el item en el combo box cmbMembresia
                    for (int i = 0; i < cmbMembresia.getItemCount(); i++) {
                        if (cmbMembresia.getItemAt(i).equals(tipoMembresiaDuracion)) {
                            cmbMembresia.setSelectedIndex(i);
                            encontradoDuracion = true;
                            break;
                        }
                    }

                    if (!encontradoDuracion) {
                        cmbMembresia.addItem(tipoMembresiaDuracion);
                        cmbMembresia.setSelectedItem(tipoMembresiaDuracion);
                    }

                    txtEstado.setText(memb.isActiva() ? "Activa" : "Inactiva");
                }
            } else {
                cmbMembresia.setSelectedIndex(0);
                txtEstado.setText("Sin Membresía Activa");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Error de base de datos al cargar los datos del cliente: " + ex.getMessage(),
                "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
            this.dispose();
        }
    }


    /**
 * Activa o desactiva todos los campos de la ventana.
 * Null‐safe: si algún campo no fue inicializado aún, no lanza NPE.
 */
/**
 * Deja la ventana “Ver Datos” en modo solo‐lectura.
 * Solo referencia a los campos que existen en initComponents().
 */
/**
 * Activa o desactiva los campos que realmente existen en LCVerDatosCliente.
 * Deja la ventana en modo solo lectura cuando habilitar=false.
 */
private void habilitarCampos(boolean habilitar) {
    // Datos personales
    txtNombre      .setEnabled(habilitar);
    txtApPaterno   .setEnabled(habilitar);
    txtApMaterno   .setEnabled(habilitar);
    txtTelefono    .setEnabled(habilitar);
    txtCorreo      .setEnabled(habilitar);

    // Ubicación
    txtCiudad      .setEnabled(habilitar);
    txtCalle       .setEnabled(habilitar);
    txtColonia     .setEnabled(habilitar);
    txtCodigoPostal.setEnabled(habilitar);

    // Fechas
    txtNacimiento  .setEnabled(habilitar);
    txtRegistro    .setEnabled(habilitar);

    // Membresía (tipo y estado)
    cmbTMembresia  .setEnabled(habilitar);
    txtEstado      .setEnabled(habilitar);

    // Token
    txtToken       .setEnabled(habilitar);

    // Botones quedan siempre activos (no se tocan aquí)
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlVerDatosCliente = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtApPaterno = new javax.swing.JTextField();
        txtApMaterno = new javax.swing.JTextField();
        lblApMaterno = new java.awt.Label();
        lblApPaterno = new java.awt.Label();
        lblCodigoPostal = new java.awt.Label();
        lblCalle = new java.awt.Label();
        lblColonia = new java.awt.Label();
        txtCodigoPostal = new javax.swing.JTextField();
        txtColonia = new javax.swing.JTextField();
        lblTitulo = new java.awt.Label();
        lblNombre = new java.awt.Label();
        txtCalle = new javax.swing.JTextField();
        lblTelefono = new java.awt.Label();
        lblCorreo = new java.awt.Label();
        lblNacimiento = new java.awt.Label();
        txtNombre = new javax.swing.JTextField();
        txtTelefono = new javax.swing.JTextField();
        txtNacimiento = new javax.swing.JTextField();
        lblTMembresia = new java.awt.Label();
        cmbMembresia = new javax.swing.JComboBox<>();
        btnVerQR = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        lblColonia1 = new java.awt.Label();
        txtToken = new javax.swing.JTextField();
        lblCodigoPostal1 = new java.awt.Label();
        txtEstado = new javax.swing.JTextField();
        txtRegistro = new javax.swing.JTextField();
        btnEditar = new javax.swing.JButton();
        cmbTMembresia = new javax.swing.JComboBox<>();
        lblCiudad = new java.awt.Label();
        txtCorreo = new javax.swing.JTextField();
        txtCiudad = new javax.swing.JTextField();
        lblCalle1 = new java.awt.Label();
        lblFechaRegistro = new java.awt.Label();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMaximumSize(null);
        setPreferredSize(null);
        getContentPane().setLayout(new javax.swing.BoxLayout(getContentPane(), javax.swing.BoxLayout.LINE_AXIS));

        pnlVerDatosCliente.setBackground(new java.awt.Color(255, 255, 255));
        pnlVerDatosCliente.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/logochetrain.png"))); // NOI18N
        pnlVerDatosCliente.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 320));

        txtApPaterno.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtApPaterno.setEnabled(false);
        txtApPaterno.setMinimumSize(new java.awt.Dimension(64, 32));
        txtApPaterno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtApPaternoActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(txtApPaterno, new org.netbeans.lib.awtextra.AbsoluteConstraints(208, 430, 250, 35));

        txtApMaterno.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtApMaterno.setEnabled(false);
        txtApMaterno.setMinimumSize(new java.awt.Dimension(64, 32));
        txtApMaterno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtApMaternoActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(txtApMaterno, new org.netbeans.lib.awtextra.AbsoluteConstraints(208, 490, 250, 35));

        lblApMaterno.setBackground(new java.awt.Color(255, 255, 255));
        lblApMaterno.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblApMaterno.setForeground(new java.awt.Color(5, 1, 97));
        lblApMaterno.setText("Apellido Materno:");
        pnlVerDatosCliente.add(lblApMaterno, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 490, -1, 35));

        lblApPaterno.setBackground(new java.awt.Color(255, 255, 255));
        lblApPaterno.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblApPaterno.setForeground(new java.awt.Color(5, 1, 97));
        lblApPaterno.setText("Apellido Paterno:");
        pnlVerDatosCliente.add(lblApPaterno, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 430, -1, 35));

        lblCodigoPostal.setBackground(new java.awt.Color(255, 255, 255));
        lblCodigoPostal.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblCodigoPostal.setForeground(new java.awt.Color(5, 1, 97));
        lblCodigoPostal.setText("Codigo Postal:");
        pnlVerDatosCliente.add(lblCodigoPostal, new org.netbeans.lib.awtextra.AbsoluteConstraints(1056, 551, -1, 35));

        lblCalle.setBackground(new java.awt.Color(255, 255, 255));
        lblCalle.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblCalle.setForeground(new java.awt.Color(5, 1, 97));
        lblCalle.setText("Calle:");
        pnlVerDatosCliente.add(lblCalle, new org.netbeans.lib.awtextra.AbsoluteConstraints(1149, 431, -1, 35));

        lblColonia.setBackground(new java.awt.Color(255, 255, 255));
        lblColonia.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblColonia.setForeground(new java.awt.Color(5, 1, 97));
        lblColonia.setText("Colonia:");
        pnlVerDatosCliente.add(lblColonia, new org.netbeans.lib.awtextra.AbsoluteConstraints(1123, 491, -1, 35));

        txtCodigoPostal.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCodigoPostal.setEnabled(false);
        txtCodigoPostal.setPreferredSize(new java.awt.Dimension(64, 32));
        txtCodigoPostal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCodigoPostalActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(txtCodigoPostal, new org.netbeans.lib.awtextra.AbsoluteConstraints(1241, 551, 250, 35));

        txtColonia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtColonia.setEnabled(false);
        txtColonia.setPreferredSize(new java.awt.Dimension(64, 32));
        txtColonia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtColoniaActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(txtColonia, new org.netbeans.lib.awtextra.AbsoluteConstraints(1241, 491, 250, 35));

        lblTitulo.setBackground(new java.awt.Color(255, 255, 255));
        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 70)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(5, 1, 97));
        lblTitulo.setText("Ver Datos del Cliente");
        pnlVerDatosCliente.add(lblTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(507, 174, -1, -1));

        lblNombre.setBackground(new java.awt.Color(255, 255, 255));
        lblNombre.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblNombre.setForeground(new java.awt.Color(5, 1, 97));
        lblNombre.setText("Nombre:");
        pnlVerDatosCliente.add(lblNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(103, 369, -1, -1));

        txtCalle.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCalle.setEnabled(false);
        txtCalle.setPreferredSize(new java.awt.Dimension(64, 32));
        txtCalle.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCalleActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(txtCalle, new org.netbeans.lib.awtextra.AbsoluteConstraints(1241, 431, 250, 35));

        lblTelefono.setBackground(new java.awt.Color(255, 255, 255));
        lblTelefono.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblTelefono.setForeground(new java.awt.Color(5, 1, 97));
        lblTelefono.setText("Télefono:");
        pnlVerDatosCliente.add(lblTelefono, new org.netbeans.lib.awtextra.AbsoluteConstraints(96, 611, -1, -1));

        lblCorreo.setBackground(new java.awt.Color(255, 255, 255));
        lblCorreo.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblCorreo.setForeground(new java.awt.Color(5, 1, 97));
        lblCorreo.setText("Correo:");
        pnlVerDatosCliente.add(lblCorreo, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 550, -1, 35));

        lblNacimiento.setBackground(new java.awt.Color(255, 255, 255));
        lblNacimiento.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblNacimiento.setForeground(new java.awt.Color(5, 1, 97));
        lblNacimiento.setText("Fecha de Nacimiento:");
        pnlVerDatosCliente.add(lblNacimiento, new org.netbeans.lib.awtextra.AbsoluteConstraints(980, 610, -1, -1));

        txtNombre.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtNombre.setEnabled(false);
        txtNombre.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNombreActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(txtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(208, 369, 250, 35));

        txtTelefono.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtTelefono.setEnabled(false);
        txtTelefono.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTelefonoActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(txtTelefono, new org.netbeans.lib.awtextra.AbsoluteConstraints(208, 611, 250, 35));

        txtNacimiento.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtNacimiento.setEnabled(false);
        pnlVerDatosCliente.add(txtNacimiento, new org.netbeans.lib.awtextra.AbsoluteConstraints(1241, 610, 250, 35));

        lblTMembresia.setBackground(new java.awt.Color(255, 255, 255));
        lblTMembresia.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblTMembresia.setForeground(new java.awt.Color(5, 1, 97));
        lblTMembresia.setText("Tipo de Membresía:");
        pnlVerDatosCliente.add(lblTMembresia, new org.netbeans.lib.awtextra.AbsoluteConstraints(481, 551, -1, -1));

        cmbMembresia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cmbMembresia.setForeground(new java.awt.Color(5, 1, 97));
        cmbMembresia.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Mensual", "Bimestral", "Trimestral", "Semestral", "Visita", " " }));
        cmbMembresia.setEnabled(false);
        cmbMembresia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbMembresiaActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(cmbMembresia, new org.netbeans.lib.awtextra.AbsoluteConstraints(707, 611, 250, 35));

        btnVerQR.setBackground(new java.awt.Color(0, 118, 195));
        btnVerQR.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnVerQR.setForeground(new java.awt.Color(255, 255, 255));
        btnVerQR.setText("VER QR");
        btnVerQR.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVerQRActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(btnVerQR, new org.netbeans.lib.awtextra.AbsoluteConstraints(741, 714, 170, -1));

        btnCancelar.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnCancelar.setForeground(new java.awt.Color(5, 1, 97));
        btnCancelar.setText("REGRESAR");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(btnCancelar, new org.netbeans.lib.awtextra.AbsoluteConstraints(941, 714, 180, -1));

        lblColonia1.setBackground(new java.awt.Color(255, 255, 255));
        lblColonia1.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblColonia1.setForeground(new java.awt.Color(5, 1, 97));
        lblColonia1.setText("Estado:");
        pnlVerDatosCliente.add(lblColonia1, new org.netbeans.lib.awtextra.AbsoluteConstraints(613, 491, -1, 35));

        txtToken.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtToken.setEnabled(false);
        txtToken.setPreferredSize(new java.awt.Dimension(64, 32));
        txtToken.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTokenActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(txtToken, new org.netbeans.lib.awtextra.AbsoluteConstraints(707, 431, 250, 35));

        lblCodigoPostal1.setBackground(new java.awt.Color(255, 255, 255));
        lblCodigoPostal1.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblCodigoPostal1.setForeground(new java.awt.Color(5, 1, 97));
        lblCodigoPostal1.setText("Membresía:");
        pnlVerDatosCliente.add(lblCodigoPostal1, new org.netbeans.lib.awtextra.AbsoluteConstraints(567, 611, -1, 35));

        txtEstado.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtEstado.setEnabled(false);
        txtEstado.setPreferredSize(new java.awt.Dimension(64, 32));
        txtEstado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtEstadoActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(txtEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(707, 491, 250, 35));

        txtRegistro.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtRegistro.setEnabled(false);
        txtRegistro.setPreferredSize(new java.awt.Dimension(64, 32));
        txtRegistro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtRegistroActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(txtRegistro, new org.netbeans.lib.awtextra.AbsoluteConstraints(707, 370, 250, 35));

        btnEditar.setBackground(new java.awt.Color(0, 118, 195));
        btnEditar.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnEditar.setForeground(new java.awt.Color(255, 255, 255));
        btnEditar.setText("EDITAR");
        btnEditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(btnEditar, new org.netbeans.lib.awtextra.AbsoluteConstraints(541, 714, 170, -1));

        cmbTMembresia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cmbTMembresia.setForeground(new java.awt.Color(5, 1, 97));
        cmbTMembresia.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Público General", "Estudiantes" }));
        cmbTMembresia.setEnabled(false);
        cmbTMembresia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTMembresiaActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(cmbTMembresia, new org.netbeans.lib.awtextra.AbsoluteConstraints(707, 551, 250, 35));

        lblCiudad.setBackground(new java.awt.Color(255, 255, 255));
        lblCiudad.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblCiudad.setForeground(new java.awt.Color(5, 1, 97));
        lblCiudad.setText("Ciudad:");
        pnlVerDatosCliente.add(lblCiudad, new org.netbeans.lib.awtextra.AbsoluteConstraints(1127, 370, -1, 35));

        txtCorreo.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCorreo.setToolTipText("ejemplo@gmail.com");
        txtCorreo.setEnabled(false);
        txtCorreo.setMinimumSize(new java.awt.Dimension(64, 32));
        txtCorreo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCorreoActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(txtCorreo, new org.netbeans.lib.awtextra.AbsoluteConstraints(102, 550, 356, 35));

        txtCiudad.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCiudad.setEnabled(false);
        txtCiudad.setPreferredSize(new java.awt.Dimension(64, 32));
        txtCiudad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCiudadActionPerformed(evt);
            }
        });
        pnlVerDatosCliente.add(txtCiudad, new org.netbeans.lib.awtextra.AbsoluteConstraints(1241, 370, 250, 35));

        lblCalle1.setBackground(new java.awt.Color(255, 255, 255));
        lblCalle1.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblCalle1.setForeground(new java.awt.Color(5, 1, 97));
        lblCalle1.setText("Token:");
        pnlVerDatosCliente.add(lblCalle1, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 431, -1, 35));

        lblFechaRegistro.setBackground(new java.awt.Color(255, 255, 255));
        lblFechaRegistro.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblFechaRegistro.setForeground(new java.awt.Color(5, 1, 97));
        lblFechaRegistro.setText("Fecha Registro:");
        pnlVerDatosCliente.add(lblFechaRegistro, new org.netbeans.lib.awtextra.AbsoluteConstraints(526, 370, -1, -1));

        getContentPane().add(pnlVerDatosCliente);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtApPaternoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtApPaternoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtApPaternoActionPerformed

    private void txtApMaternoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtApMaternoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtApMaternoActionPerformed

    private void txtCodigoPostalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoPostalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodigoPostalActionPerformed

    private void txtColoniaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtColoniaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtColoniaActionPerformed

    private void txtCalleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCalleActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCalleActionPerformed

    private void txtCorreoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCorreoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCorreoActionPerformed

    private void txtNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreActionPerformed

    private void txtTelefonoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefonoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefonoActionPerformed

    private void btnVerQRActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerQRActionPerformed
        // TODO add your handling code here:
         if (clienteActual == null) {
        JOptionPane.showMessageDialog(
            this, "No hay datos de cliente para mostrar QR",
            "Error", JOptionPane.ERROR_MESSAGE
        );
        return;
    }

    try {
        // 1) Genera el QR
        String token = clienteActual.getToken();
        BufferedImage qr = QRCodeUtils.generateQRCodeImage(token, 300, 300);

        // 2) Crea un JDialog modal
        JDialog qrDialog = new JDialog(this, "Token QR", true);
        qrDialog.getContentPane().setLayout(new BorderLayout());

        // 3) Añade el código QR al centro
        JLabel lblQR = new JLabel(new ImageIcon(qr));
        qrDialog.add(lblQR, BorderLayout.CENTER);

        // 4) Botón "Regresar" abajo que cierra el diálogo
        JButton btnCerrar = new JButton("REGRESAR");
        btnCerrar.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnCerrar.setForeground(new Color(5, 1, 97));
        btnCerrar.setBackground(Color.WHITE);

        
        btnCerrar.addActionListener(e -> qrDialog.dispose());
        qrDialog.add(btnCerrar, BorderLayout.SOUTH);

        // 5) Ajusta tamaño y posición
        qrDialog.pack();
        qrDialog.setLocationRelativeTo(this);
        qrDialog.setVisible(true);

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(
            this,
            "Error al generar o mostrar el QR:\n" + ex.getMessage(),
            "Error QR",
            JOptionPane.ERROR_MESSAGE
        );
    }
       
    }//GEN-LAST:event_btnVerQRActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        // TODO add your handling code here:
         this.dispose(); // Cierra la ventana actual
            if (listaClientesFrame != null) {
                listaClientesFrame.setVisible(true); // Vuelve a hacer visible la ventana de ListaClientes
            }
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void txtEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEstadoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtEstadoActionPerformed

    private void txtTokenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTokenActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTokenActionPerformed

    private void txtRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtRegistroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtRegistroActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        // TODO add your handling code here:
        if (clienteActual != null) {
            // Open LCEditarDatos, passing the current Cliente object and the ListaClientes frame
            LCEditarDatos editarDatos = new LCEditarDatos(clienteActual, listaClientesFrame);
            editarDatos.setVisible(true);
            this.dispose(); // Close LCVerDatosCliente
        } else {
            JOptionPane.showMessageDialog(this, "No hay datos de cliente para editar.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnEditarActionPerformed

    private void txtCiudadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCiudadActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCiudadActionPerformed

    private void cmbTMembresiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTMembresiaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbTMembresiaActionPerformed

    private void cmbMembresiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbMembresiaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbMembresiaActionPerformed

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
            java.util.logging.Logger.getLogger(LCVerDatosCliente.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(LCVerDatosCliente.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(LCVerDatosCliente.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(LCVerDatosCliente.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                int idClienteEjemplo = 1; // o el ID que corresponda
            ListaClientes framePadre = null; // o la referencia adecuada
            new LCVerDatosCliente(idClienteEjemplo, framePadre).setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnVerQR;
    private javax.swing.JComboBox<String> cmbMembresia;
    private javax.swing.JComboBox<String> cmbTMembresia;
    private javax.swing.JLabel jLabel1;
    private java.awt.Label lblApMaterno;
    private java.awt.Label lblApPaterno;
    private java.awt.Label lblCalle;
    private java.awt.Label lblCalle1;
    private java.awt.Label lblCiudad;
    private java.awt.Label lblCodigoPostal;
    private java.awt.Label lblCodigoPostal1;
    private java.awt.Label lblColonia;
    private java.awt.Label lblColonia1;
    private java.awt.Label lblCorreo;
    private java.awt.Label lblFechaRegistro;
    private java.awt.Label lblNacimiento;
    private java.awt.Label lblNombre;
    private java.awt.Label lblTMembresia;
    private java.awt.Label lblTelefono;
    private java.awt.Label lblTitulo;
    private javax.swing.JPanel pnlVerDatosCliente;
    private javax.swing.JTextField txtApMaterno;
    private javax.swing.JTextField txtApPaterno;
    private javax.swing.JTextField txtCalle;
    private javax.swing.JTextField txtCiudad;
    private javax.swing.JTextField txtCodigoPostal;
    private javax.swing.JTextField txtColonia;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtEstado;
    private javax.swing.JTextField txtNacimiento;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtRegistro;
    private javax.swing.JTextField txtTelefono;
    private javax.swing.JTextField txtToken;
    // End of variables declaration//GEN-END:variables
}
