/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.checktrain;

import javax.swing.JOptionPane;
import com.mycompany.checktrain.dto.ClienteFormDTO;
import com.mycompany.checktrain.util.ValidacionGeneral;
import com.mycompany.checktrain.util.FormularioUtils;
import com.mycompany.checktrain.util.GeneradorToken;
import java.awt.Component;
import javax.swing.JTextField;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.text.ParseException;
import javax.swing.JFrame;
import javax.swing.text.AbstractDocument;
import com.mycompany.checktrain.util.DigitsDocumentFilter; 
import com.toedter.calendar.JDateChooser;
import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.modelo.Cliente;
import com.mycompany.dao.ClienteDAO;
import com.mycompany.dao.impl.ClienteDAOImpl;

/**
 *
 * @author saman
 */
public class RegistrarCliente extends javax.swing.JFrame {
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    private void guardarDatos() {
        // 1. Validar campos básicos
        Component[] camposAntesDeFecha = {
            txtNombre, txtApPaterno, txtApMaterno, txtTelefono, txtCorreo,txtTelEmergencia, txtContactoEmergencia, txtCiudad,txtCalle, txtColonia, txtCodigoPostal
        };
        String campoFaltante = ValidacionGeneral.validarCampos(camposAntesDeFecha);
        if (campoFaltante != null) {
            JOptionPane.showMessageDialog(this,
                "❗ El campo \"" + campoFaltante + "\" es obligatorio.",
                "Campo Obligatorio",
                JOptionPane.WARNING_MESSAGE);
            for (Component c : camposAntesDeFecha) {
                if (c instanceof JTextField campo
                    && campo.getName().equals(campoFaltante)) {
                    campo.requestFocus();
                    break;
                }
            }
            return;
        }

        // 2. Validar fecha de nacimiento
        String errorFecha = ValidacionGeneral.validarFechaNacimiento(
            dateNacimiento.getDate(), 15, 70);
        if (errorFecha != null) {
            JOptionPane.showMessageDialog(this, errorFecha);
            dateNacimiento.requestFocus();
            return;
        }

        // 3. Validar dirección
        Component[] camposDireccion = {
            txtCiudad, txtCalle, txtColonia, txtCodigoPostal
        };
        String campoDireccion = ValidacionGeneral.validarCampos(camposDireccion);
        if (campoDireccion != null) {
            JOptionPane.showMessageDialog(this,
                "❗ El campo \"" + campoDireccion + "\" es obligatorio.",
                "Campo Obligatorio", JOptionPane.WARNING_MESSAGE);
            for (Component c : camposDireccion) {
                if (c instanceof JTextField campo
                    && campo.getName().equals(campoDireccion)) {
                    campo.requestFocus();
                    break;
                }
            }
            return;
        }

        // 4. Validar datos de emergencia
        Component[] camposEmergencia = {
            txtContactoEmergencia, txtTelEmergencia
        };
        String campoEmergencia = ValidacionGeneral.validarCampos(camposEmergencia);
        if (campoEmergencia != null) {
            JOptionPane.showMessageDialog(this,
                "❗ El campo \"" + campoEmergencia + "\" es obligatorio.",
                "Campo Obligatorio", JOptionPane.WARNING_MESSAGE);
            for (Component c : camposEmergencia) {
                if (c instanceof JTextField campo
                    && campo.getName().equals(campoEmergencia)) {
                    campo.requestFocus();
                    break;
                }
            }
            return;
        }

        // 5. Leer DTO y validaciones de negocio
        ClienteFormDTO dto = getDatosFormulario();
        if (dto == null) return;

        String errorValidacion = ValidacionGeneral.validarCliente(dto);
        if (errorValidacion != null) {
            JOptionPane.showMessageDialog(this, errorValidacion);
            return;
        }

        // 6. Mapear DTO a entidad
        Cliente cliente = new Cliente();
        cliente.setNombre(dto.nombre);
        cliente.setApellidoPaterno(dto.apPaterno);
        cliente.setApellidoMaterno(dto.apMaterno);
        cliente.setTelefonoMovil(dto.telefono);
        cliente.setCorreoElectronico(dto.correo);
        cliente.setFechaNacimiento(dto.nacimiento);
        cliente.setFechaRegistro(dto.fechaRegistro);
        cliente.setCiudad(dto.ciudad);
        cliente.setCalle(dto.calle);
        cliente.setColonia(dto.colonia);
        cliente.setCodigoPostal(dto.codigoPostal);
        // Nuevos campos de emergencia
        cliente.setContactoEmergencia(dto.contactoEmergencia);
        cliente.setTelefonoEmergencia(dto.telefonoEmergencia);

        // 7. Valores por defecto
        cliente.setToken(GeneradorToken.generarTokenSeguro());
        cliente.setTipoMembresia("Pendiente");

        // 8. Validar duplicados
        String errorDuplicado = ValidacionGeneral.validarCamposUnicos(cliente);
        if (errorDuplicado != null) {
            JOptionPane.showMessageDialog(this,
                errorDuplicado, "Dato duplicado",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 9. Registrar en la BD
        boolean ok = clienteDAO.registrarCliente(cliente);
        if (!ok) {
            JOptionPane.showMessageDialog(this,
                "Error al registrar cliente.", "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 10. Mensaje de éxito y navegar a RegistrarPagos
        JOptionPane.showMessageDialog(this,
            "Cliente registrado correctamente.\nAhora procede a Registrar Pagos.",
            "Éxito", JOptionPane.INFORMATION_MESSAGE);

        RegistrarPagos pagoFrame = new RegistrarPagos();
        pagoFrame.setClienteActual(cliente);
        pagoFrame.setVisible(true);
        this.dispose();
    }

    /**
     * Creates new form RegistrarCliente
     */
    public RegistrarCliente() {
        initComponents();
        pack();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(new java.awt.Color(255, 255, 255));
         
        configurarFechaRegistro();
        configurarEnterEntreCampos();
        nombrarCampos();
        aplicarFiltrosCampos();
    }

    private void configurarFechaRegistro() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        txtFechaRegistro.setText(sdf.format(new Date()));
        txtFechaRegistro.setEditable(false);
        txtFechaRegistro.setFocusable(false);
    }

    private void nombrarCampos() {
        txtNombre.setName("Nombre");
        txtApPaterno.setName("Apellido Paterno");
        txtApMaterno.setName("Apellido Materno");
        txtTelefono.setName("Teléfono");
        txtCorreo.setName("Correo");
        txtCiudad.setName("Ciudad");
        txtCalle.setName("Calle");
        txtColonia.setName("Colonia");
        txtCodigoPostal.setName("Código Postal");
        txtContactoEmergencia.setName("Contacto de Emergencia");
        txtTelEmergencia.setName("Teléfono de Emergencia");
        txtFechaRegistro.setName("Fecha de registro");
    }

    private void configurarEnterEntreCampos() {
    FormularioUtils.configurarAvanceConEnter(
        new Component[]{
            txtNombre,
            txtApPaterno,
            txtApMaterno,
            txtTelefono,
            txtCorreo,
            // Ahora los dos campos de emergencia
            
            txtTelEmergencia,
            txtContactoEmergencia,
            // Después los campos de dirección
            txtCiudad,
            txtCalle,
            txtColonia,
            txtCodigoPostal,
            // Y al final, la fecha de nacimiento
            dateNacimiento
        },
        btnGuardar
    );
}

    private void aplicarFiltrosCampos() {
        ((AbstractDocument) txtTelefono.getDocument())
            .setDocumentFilter(new DigitsDocumentFilter(10));
        ((AbstractDocument) txtCodigoPostal.getDocument())
            .setDocumentFilter(new DigitsDocumentFilter(5));
        ((AbstractDocument) txtTelEmergencia.getDocument())
            .setDocumentFilter(new DigitsDocumentFilter(10));
    }

    public ClienteFormDTO getDatosFormulario() {
        ClienteFormDTO dto = new ClienteFormDTO();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        dto.nombre               = txtNombre.getText().trim();
        dto.apPaterno            = txtApPaterno.getText().trim();
        dto.apMaterno            = txtApMaterno.getText().trim();
        dto.telefono             = txtTelefono.getText().trim();
        dto.correo               = txtCorreo.getText().trim();
        dto.ciudad               = txtCiudad.getText().trim();
        dto.calle                = txtCalle.getText().trim();
        dto.colonia              = txtColonia.getText().trim();
        dto.codigoPostal         = txtCodigoPostal.getText().trim();
        dto.contactoEmergencia   = txtContactoEmergencia.getText().trim();
        dto.telefonoEmergencia   = txtTelEmergencia.getText().trim();
        dto.nacimiento           = dateNacimiento.getDate();
        try {
            dto.fechaRegistro    = sdf.parse(txtFechaRegistro.getText().trim());
        } catch (ParseException e) {
            dto.fechaRegistro    = new Date();
        }
        return dto;
    }

    public void limpiarCampos() {
        txtNombre.setText("");
        txtApMaterno.setText("");
        txtApPaterno.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtCiudad.setText("");
        txtColonia.setText("");
        txtCalle.setText("");
        txtCodigoPostal.setText("");
        txtContactoEmergencia.setText("");
        txtTelEmergencia.setText("");
        txtFechaRegistro.setText("");
        dateNacimiento.setDate(null);
    }



    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRegistroCliente = new javax.swing.JPanel();
        lblTitulo = new java.awt.Label();
        lblCodigoPostal = new java.awt.Label();
        lblTelefono = new java.awt.Label();
        lblCorreo = new java.awt.Label();
        lblNacimiento = new java.awt.Label();
        txtApPaterno = new javax.swing.JTextField();
        txtTelefono = new javax.swing.JTextField();
        txtCorreo = new javax.swing.JTextField();
        btnGuardar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        lblFechaRegistro = new javax.swing.JLabel();
        txtFechaRegistro = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        txtApMaterno = new javax.swing.JTextField();
        lblNombre = new java.awt.Label();
        lblApMaterno = new java.awt.Label();
        lblApPaterno = new java.awt.Label();
        lblCiudad = new java.awt.Label();
        lblCalle = new java.awt.Label();
        lblColonia = new java.awt.Label();
        txtCiudad = new javax.swing.JTextField();
        txtCodigoPostal = new javax.swing.JTextField();
        txtColonia = new javax.swing.JTextField();
        txtCalle = new javax.swing.JTextField();
        dateNacimiento = new com.toedter.calendar.JDateChooser();
        lblTelEmergencia = new javax.swing.JLabel();
        txtTelEmergencia = new javax.swing.JTextField();
        lblContactoEmergencia = new javax.swing.JLabel();
        txtContactoEmergencia = new javax.swing.JTextField();
        txtIcono = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMaximumSize(null);
        setPreferredSize(null);
        getContentPane().setLayout(new javax.swing.BoxLayout(getContentPane(), javax.swing.BoxLayout.LINE_AXIS));

        pnlRegistroCliente.setBackground(new java.awt.Color(255, 255, 255));
        pnlRegistroCliente.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitulo.setBackground(new java.awt.Color(255, 255, 255));
        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 70)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(5, 1, 97));
        lblTitulo.setText("Registrar Cliente");
        pnlRegistroCliente.add(lblTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 180, -1, 100));

        lblCodigoPostal.setBackground(new java.awt.Color(255, 255, 255));
        lblCodigoPostal.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblCodigoPostal.setForeground(new java.awt.Color(5, 1, 97));
        lblCodigoPostal.setText("Codigo Postal:");
        pnlRegistroCliente.add(lblCodigoPostal, new org.netbeans.lib.awtextra.AbsoluteConstraints(880, 530, -1, 35));

        lblTelefono.setBackground(new java.awt.Color(255, 255, 255));
        lblTelefono.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblTelefono.setForeground(new java.awt.Color(5, 1, 97));
        lblTelefono.setText("Télefono:");
        pnlRegistroCliente.add(lblTelefono, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 480, 100, 35));

        lblCorreo.setBackground(new java.awt.Color(255, 255, 255));
        lblCorreo.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblCorreo.setForeground(new java.awt.Color(5, 1, 97));
        lblCorreo.setText("Correo:");
        pnlRegistroCliente.add(lblCorreo, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 530, 90, 35));

        lblNacimiento.setBackground(new java.awt.Color(255, 255, 255));
        lblNacimiento.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblNacimiento.setForeground(new java.awt.Color(5, 1, 97));
        lblNacimiento.setText("Fecha de Nacimiento:");
        pnlRegistroCliente.add(lblNacimiento, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 580, 240, 35));

        txtApPaterno.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtApPaterno.setMinimumSize(new java.awt.Dimension(64, 32));
        txtApPaterno.setNextFocusableComponent(txtApMaterno);
        txtApPaterno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtApPaternoActionPerformed(evt);
            }
        });
        pnlRegistroCliente.add(txtApPaterno, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 380, 200, 35));

        txtTelefono.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtTelefono.setMinimumSize(new java.awt.Dimension(64, 32));
        txtTelefono.setNextFocusableComponent(txtCorreo);
        txtTelefono.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTelefonoActionPerformed(evt);
            }
        });
        pnlRegistroCliente.add(txtTelefono, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 480, 200, 35));

        txtCorreo.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCorreo.setToolTipText("ejemplo@gmail.com");
        txtCorreo.setMinimumSize(new java.awt.Dimension(64, 32));
        txtCorreo.setNextFocusableComponent(txtTelEmergencia);
        txtCorreo.setOpaque(true);
        txtCorreo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCorreoActionPerformed(evt);
            }
        });
        pnlRegistroCliente.add(txtCorreo, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 527, 200, 35));

        btnGuardar.setBackground(new java.awt.Color(0, 118, 195));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("GUARDAR");
        btnGuardar.setNextFocusableComponent(btnCancelar);
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        pnlRegistroCliente.add(btnGuardar, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 690, 170, -1));

        btnCancelar.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnCancelar.setForeground(new java.awt.Color(5, 1, 97));
        btnCancelar.setText("CANCELAR");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });
        pnlRegistroCliente.add(btnCancelar, new org.netbeans.lib.awtextra.AbsoluteConstraints(890, 690, 160, -1));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/logochetrain.png"))); // NOI18N
        pnlRegistroCliente.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 320));

        lblFechaRegistro.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblFechaRegistro.setForeground(new java.awt.Color(5, 1, 97));
        lblFechaRegistro.setText("Fecha Registro:");
        pnlRegistroCliente.add(lblFechaRegistro, new org.netbeans.lib.awtextra.AbsoluteConstraints(880, 330, 170, 35));

        txtFechaRegistro.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtFechaRegistro.setPreferredSize(new java.awt.Dimension(64, 32));
        txtFechaRegistro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFechaRegistroActionPerformed(evt);
            }
        });
        pnlRegistroCliente.add(txtFechaRegistro, new org.netbeans.lib.awtextra.AbsoluteConstraints(1070, 330, 200, 35));

        txtNombre.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtNombre.setNextFocusableComponent(txtApPaterno);
        txtNombre.setPreferredSize(new java.awt.Dimension(64, 32));
        txtNombre.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNombreActionPerformed(evt);
            }
        });
        pnlRegistroCliente.add(txtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 330, 200, 35));

        txtApMaterno.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtApMaterno.setMinimumSize(new java.awt.Dimension(64, 32));
        txtApMaterno.setNextFocusableComponent(txtTelefono);
        txtApMaterno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtApMaternoActionPerformed(evt);
            }
        });
        pnlRegistroCliente.add(txtApMaterno, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 430, 200, 35));

        lblNombre.setBackground(new java.awt.Color(255, 255, 255));
        lblNombre.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblNombre.setForeground(new java.awt.Color(5, 1, 97));
        lblNombre.setText("Nombre:");
        pnlRegistroCliente.add(lblNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 330, -1, 35));

        lblApMaterno.setBackground(new java.awt.Color(255, 255, 255));
        lblApMaterno.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblApMaterno.setForeground(new java.awt.Color(5, 1, 97));
        lblApMaterno.setText("Apellido Materno:");
        pnlRegistroCliente.add(lblApMaterno, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 430, -1, 35));

        lblApPaterno.setBackground(new java.awt.Color(255, 255, 255));
        lblApPaterno.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblApPaterno.setForeground(new java.awt.Color(5, 1, 97));
        lblApPaterno.setText("Apellido Paterno:");
        pnlRegistroCliente.add(lblApPaterno, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 380, -1, 35));

        lblCiudad.setBackground(new java.awt.Color(255, 255, 255));
        lblCiudad.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblCiudad.setForeground(new java.awt.Color(5, 1, 97));
        lblCiudad.setText("Ciudad:");
        pnlRegistroCliente.add(lblCiudad, new org.netbeans.lib.awtextra.AbsoluteConstraints(960, 380, -1, 35));

        lblCalle.setBackground(new java.awt.Color(255, 255, 255));
        lblCalle.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblCalle.setForeground(new java.awt.Color(5, 1, 97));
        lblCalle.setText("Calle:");
        pnlRegistroCliente.add(lblCalle, new org.netbeans.lib.awtextra.AbsoluteConstraints(980, 430, 60, 35));

        lblColonia.setBackground(new java.awt.Color(255, 255, 255));
        lblColonia.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblColonia.setForeground(new java.awt.Color(5, 1, 97));
        lblColonia.setText("Colonia:");
        pnlRegistroCliente.add(lblColonia, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 480, -1, 35));

        txtCiudad.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCiudad.setNextFocusableComponent(txtCalle);
        txtCiudad.setPreferredSize(new java.awt.Dimension(64, 32));
        txtCiudad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCiudadActionPerformed(evt);
            }
        });
        pnlRegistroCliente.add(txtCiudad, new org.netbeans.lib.awtextra.AbsoluteConstraints(1070, 380, 200, 35));

        txtCodigoPostal.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCodigoPostal.setNextFocusableComponent(dateNacimiento);
        txtCodigoPostal.setPreferredSize(new java.awt.Dimension(64, 32));
        txtCodigoPostal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCodigoPostalActionPerformed(evt);
            }
        });
        pnlRegistroCliente.add(txtCodigoPostal, new org.netbeans.lib.awtextra.AbsoluteConstraints(1070, 530, 200, 35));

        txtColonia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtColonia.setNextFocusableComponent(txtCodigoPostal);
        txtColonia.setPreferredSize(new java.awt.Dimension(64, 32));
        txtColonia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtColoniaActionPerformed(evt);
            }
        });
        pnlRegistroCliente.add(txtColonia, new org.netbeans.lib.awtextra.AbsoluteConstraints(1070, 480, 200, 35));

        txtCalle.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCalle.setNextFocusableComponent(txtColonia);
        txtCalle.setPreferredSize(new java.awt.Dimension(64, 32));
        txtCalle.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCalleActionPerformed(evt);
            }
        });
        pnlRegistroCliente.add(txtCalle, new org.netbeans.lib.awtextra.AbsoluteConstraints(1070, 430, 200, 35));

        dateNacimiento.setNextFocusableComponent(btnGuardar);
        pnlRegistroCliente.add(dateNacimiento, new org.netbeans.lib.awtextra.AbsoluteConstraints(1070, 580, 200, 60));

        lblTelEmergencia.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblTelEmergencia.setForeground(new java.awt.Color(5, 1, 97));
        lblTelEmergencia.setText("Tel. Emergencia:");
        pnlRegistroCliente.add(lblTelEmergencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 580, -1, -1));

        txtTelEmergencia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtTelEmergencia.setNextFocusableComponent(txtContactoEmergencia);
        txtTelEmergencia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTelEmergenciaActionPerformed(evt);
            }
        });
        pnlRegistroCliente.add(txtTelEmergencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 580, 200, 35));

        lblContactoEmergencia.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblContactoEmergencia.setForeground(new java.awt.Color(5, 1, 97));
        lblContactoEmergencia.setText("Nombre Contacto:");
        pnlRegistroCliente.add(lblContactoEmergencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 630, 200, -1));

        txtContactoEmergencia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtContactoEmergencia.setNextFocusableComponent(lblCiudad);
        txtContactoEmergencia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtContactoEmergenciaActionPerformed(evt);
            }
        });
        pnlRegistroCliente.add(txtContactoEmergencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 630, 200, 35));
        pnlRegistroCliente.add(txtIcono, new org.netbeans.lib.awtextra.AbsoluteConstraints(296, 192, -1, -1));

        getContentPane().add(pnlRegistroCliente);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtApPaternoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtApPaternoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtApPaternoActionPerformed

    private void txtTelefonoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefonoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefonoActionPerformed

    private void txtCorreoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCorreoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCorreoActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        // TODO add your handling code here:
    String rolUsuarioActual = com.mycompany.checktrain.session.SesionUsuario.getInstancia().getRol();

    // Usar el NavegacionManager para redirigir al menú correcto
    // y cerrar la ventana actual (RegistrarCliente)
    if ("Recepcionista".equals(rolUsuarioActual)) {
        // Si el rol es Recepcionista, redirige a MenuRecepcionista
        com.mycompany.checktrain.util.NavegacionManager.redirigirDespuesDeLogin(rolUsuarioActual, this);
    } else if ("Gerente".equals(rolUsuarioActual)) {
        // Si el rol es Gerente, redirige a Ventana2
        com.mycompany.checktrain.util.NavegacionManager.redirigirDespuesDeLogin(rolUsuarioActual, this);
    } else {
        // Manejar otros roles o un rol desconocido si aplica
        javax.swing.JOptionPane.showMessageDialog(this, "Rol de usuario no reconocido. No se puede regresar al menú.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        // Opcional: si el rol no se reconoce, simplemente cierra esta ventana
        this.dispose();
    }

    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        // TODO add your handling code here:
        guardarDatos();
        
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void txtFechaRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFechaRegistroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaRegistroActionPerformed

    private void txtNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreActionPerformed

    private void txtApMaternoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtApMaternoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtApMaternoActionPerformed

    private void txtCiudadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCiudadActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCiudadActionPerformed

    private void txtCodigoPostalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoPostalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodigoPostalActionPerformed

    private void txtColoniaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtColoniaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtColoniaActionPerformed

    private void txtCalleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCalleActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCalleActionPerformed

    private void txtTelEmergenciaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelEmergenciaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelEmergenciaActionPerformed

    private void txtContactoEmergenciaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtContactoEmergenciaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtContactoEmergenciaActionPerformed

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
            java.util.logging.Logger.getLogger(RegistrarCliente.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(RegistrarCliente.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(RegistrarCliente.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(RegistrarCliente.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        try{
            FlatLightLaf.setup();
        } catch (Exception ex){
            System.err.println("Error al inicializar el Look and Feel" + ex);
            
        }
        
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new RegistrarCliente().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnGuardar;
    private com.toedter.calendar.JDateChooser dateNacimiento;
    private javax.swing.JLabel jLabel1;
    private java.awt.Label lblApMaterno;
    private java.awt.Label lblApPaterno;
    private java.awt.Label lblCalle;
    private java.awt.Label lblCiudad;
    private java.awt.Label lblCodigoPostal;
    private java.awt.Label lblColonia;
    private javax.swing.JLabel lblContactoEmergencia;
    private java.awt.Label lblCorreo;
    private javax.swing.JLabel lblFechaRegistro;
    private java.awt.Label lblNacimiento;
    private java.awt.Label lblNombre;
    private javax.swing.JLabel lblTelEmergencia;
    private java.awt.Label lblTelefono;
    private java.awt.Label lblTitulo;
    private javax.swing.JPanel pnlRegistroCliente;
    private javax.swing.JTextField txtApMaterno;
    private javax.swing.JTextField txtApPaterno;
    private javax.swing.JTextField txtCalle;
    private javax.swing.JTextField txtCiudad;
    private javax.swing.JTextField txtCodigoPostal;
    private javax.swing.JTextField txtColonia;
    private javax.swing.JTextField txtContactoEmergencia;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtFechaRegistro;
    private javax.swing.JLabel txtIcono;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtTelEmergencia;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}
