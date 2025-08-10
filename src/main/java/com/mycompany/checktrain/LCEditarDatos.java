/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.checktrain;
import com.mycompany.checktrain.dto.ClienteFormDTO;
import com.mycompany.checktrain.util.DigitsDocumentFilter;
import com.mycompany.checktrain.util.FormularioUtils;
import com.mycompany.checktrain.util.ValidacionGeneral;
import static com.mycompany.checktrain.util.ValidacionGeneral.obtenerMensajeErrorCorreo;
import com.mycompany.dao.ClienteDAO;
import com.mycompany.dao.MembresiaDAO;
import com.mycompany.dao.TipoMembresiaDAO;
import com.mycompany.dao.impl.ClienteDAOImpl;
import com.mycompany.dao.impl.MembresiaDAOImpl;
import com.mycompany.dao.impl.TipoMembresiaDAOImpl;
import com.mycompany.modelo.Cliente;
import java.awt.Component;
import java.sql.SQLException;
import java.text.ParseException;

import java.text.SimpleDateFormat;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import com.mycompany.modelo.Membresia; 
import com.mycompany.modelo.TipoMembresia;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import javax.swing.DefaultComboBoxModel;

/**
 *
 * @author saman
 */
public class LCEditarDatos extends javax.swing.JFrame {
   
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final ListaClientes listaClientesFrame;
    private final MembresiaDAO membresiaDAO = new MembresiaDAOImpl(); 
    private final TipoMembresiaDAO tipoMembresiaDAO = new TipoMembresiaDAOImpl();
    private Cliente clienteAEditar;
    // Lista fija de categorías
private final List<String> categorias = Arrays.asList(
    "Seleccione categoría", "Estudiante", "Público General"
);

// Se llenará en cargarComboDuraciones()
private List<TipoMembresia> listaMembresias = new ArrayList<>();
    /**
     * Creates new form LCEditarDatos
     * @param cliente
     * @param listaClientes
     */
    public LCEditarDatos(Cliente cliente, ListaClientes listaClientes) {
        initComponents();
        // 1. Recargar cliente desde BD para obtener el tipoMembresia actualizado
try {
    this.clienteAEditar = clienteDAO.obtenerPorId(cliente.getIdCliente());
} catch (SQLException ex) {
    JOptionPane.showMessageDialog(
        this,
        "Error al recargar datos del cliente: " + ex.getMessage(),
        "Error SQL",
        JOptionPane.ERROR_MESSAGE
    );
    this.clienteAEditar = cliente; 
}
        this.listaClientesFrame = listaClientes; 
        bloquearCamposNoEditables();
        configurarValidaciones();
        cargarComboCategorias();
        cargarComboDuraciones();
        cargarDatosCliente();
        pack();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(new java.awt.Color(255,255,255));
        configurarEnterEntreCampos();
        txtCorreo.requestFocusInWindow();

        }

    
    
     private void configurarValidaciones() {
        // Aplicar filtro de dígitos al teléfono (10 caracteres)
        ((AbstractDocument) txtTelefono.getDocument()).setDocumentFilter(
            new DigitsDocumentFilter(10));
        
        // Aplicar filtro de dígitos al código postal (5 caracteres)
        ((AbstractDocument) txtCodigoPostal.getDocument()).setDocumentFilter(
            new DigitsDocumentFilter(5));
        
        // Configurar tooltips
        txtTelefono.setToolTipText("10 dígitos");
        txtCodigoPostal.setToolTipText("5 dígitos");
        ((AbstractDocument) txtTelEmergencia.getDocument()).setDocumentFilter(new DigitsDocumentFilter(10));
        
        
    }
     /** Llena cmbTMembresia con las categorías fijas */
private void cargarComboCategorias() {
    DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
    for (String cat : categorias) {
        model.addElement(cat);
    }
    cmbTMembresia.setModel(model);
}

/** Lee de la BD todos los tipos y llena cmbDuracionMmembresia */
private void cargarComboDuraciones() {
    DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
    model.addElement("Seleccione duración");
    try {
        listaMembresias = tipoMembresiaDAO.obtenerTodas();
        for (TipoMembresia tm : listaMembresias) {
            model.addElement(tm.getTipo());
        }
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Error al cargar duraciones: " + ex.getMessage(),
            "Error SQL",
            JOptionPane.ERROR_MESSAGE
        );
    }
    cmbDuracionMmembresia.setModel(model);
    cmbDuracionMmembresia.setEnabled(false);
}

    /**
 * Carga todos los datos del cliente en los campos de texto y selecciona
 * la categoría y la duración actuales en sus respectivos JComboBox.
 */
private void cargarDatosCliente() {
    if (clienteAEditar == null) {
        JOptionPane.showMessageDialog(
            this,
            "No se pudo cargar la información del cliente.",
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
        return;
    }

    // Rellenar campos
    txtNombre.setText(clienteAEditar.getNombre());
    txtApPaterno.setText(clienteAEditar.getApellidoPaterno());
    txtApMaterno.setText(clienteAEditar.getApellidoMaterno());
    txtCorreo.setText(clienteAEditar.getCorreoElectronico());
    txtTelefono.setText(clienteAEditar.getTelefonoMovil());
    txtCalle.setText(clienteAEditar.getCalle());
    txtColonia.setText(clienteAEditar.getColonia());
    txtCiudad.setText(clienteAEditar.getCiudad());
    txtCodigoPostal.setText(clienteAEditar.getCodigoPostal());

    // Campos de emergencia
    txtContactoEmergencia.setText(clienteAEditar.getContactoEmergencia() != null ? clienteAEditar.getContactoEmergencia() : "");
    txtTelEmergencia.setText(clienteAEditar.getTelefonoEmergencia() != null ? clienteAEditar.getTelefonoEmergencia() : "");

    if (clienteAEditar.getFechaNacimiento() != null) {
        txtNacimiento.setText(
            new SimpleDateFormat("dd/MM/yyyy")
                .format(clienteAEditar.getFechaNacimiento())
        );
    } else {
        txtNacimiento.setText("");
    }

    // Seleccionar categoría
    String cat = clienteAEditar.getTipoMembresia();
    cmbTMembresia.setSelectedItem(
        (cat != null && categorias.contains(cat))
            ? cat
            : categorias.get(0)
    );

    // Seleccionar duración membresía activa
    try {
        Membresia membActiva = membresiaDAO
            .obtenerMembresiaActivaPorCliente(clienteAEditar.getIdCliente());
        if (membActiva != null) {
            TipoMembresia tmAct = tipoMembresiaDAO
                .obtenerPorId(membActiva.getIdTipoMembresia());
            String dur = tmAct != null ? tmAct.getTipo() : null;

            cmbDuracionMmembresia.setSelectedItem(
                (dur != null && listaMembresias.stream()
                    .anyMatch(x -> x.getTipo().equals(dur)))
                    ? dur
                    : cmbDuracionMmembresia.getItemAt(0)
            );
        } else {
            cmbDuracionMmembresia.setSelectedIndex(0);
        }
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Error al cargar duración activa: " + ex.getMessage(),
            "Error SQL",
            JOptionPane.ERROR_MESSAGE
        );
        cmbDuracionMmembresia.setSelectedIndex(0);
    }

    cmbDuracionMmembresia.setEnabled(false);
}

    private void bloquearCamposNoEditables() {
        txtNacimiento.setEditable(false);
        txtNacimiento.setFocusable(false);
        txtNacimiento.setBackground(getBackground());
        txtNacimiento.setBorder(null);
    }
    private void configurarEnterEntreCampos() {
        FormularioUtils.configurarAvanceConEnter(
            new Component[] {
                txtCorreo,
                txtTelefono,
                txtContactoEmergencia,
                txtTelEmergencia,
                txtCiudad,
                txtCalle,
                txtColonia,
                txtCodigoPostal
            },
            btnGuardar
        );
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlEditarDatos = new javax.swing.JPanel();
        lblTitulo = new java.awt.Label();
        lblNombre = new java.awt.Label();
        lblTelefono = new java.awt.Label();
        lblNacimiento = new java.awt.Label();
        txtNombre = new javax.swing.JTextField();
        txtTelefono = new javax.swing.JTextField();
        txtNacimiento = new javax.swing.JTextField();
        lblTMembresia = new java.awt.Label();
        cmbTMembresia = new javax.swing.JComboBox<>();
        btnGuardar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        txtApPaterno = new javax.swing.JTextField();
        txtApMaterno = new javax.swing.JTextField();
        lblApMaterno = new java.awt.Label();
        lblApPaterno = new java.awt.Label();
        lblCodigoPostal = new java.awt.Label();
        lblColonia = new java.awt.Label();
        lblCalle = new java.awt.Label();
        txtCodigoPostal = new javax.swing.JTextField();
        txtColonia = new javax.swing.JTextField();
        txtCalle = new javax.swing.JTextField();
        lblCorreo = new java.awt.Label();
        txtCorreo = new javax.swing.JTextField();
        lblTelEmergencia = new java.awt.Label();
        txtCiudad = new javax.swing.JTextField();
        lblMembresia = new java.awt.Label();
        cmbDuracionMmembresia = new javax.swing.JComboBox<>();
        txtIconos = new javax.swing.JLabel();
        txtContactoEmergencia = new javax.swing.JTextField();
        txtTelEmergencia = new javax.swing.JTextField();
        lblCiudad = new java.awt.Label();
        jLabel1 = new javax.swing.JLabel();
        lblContacto = new java.awt.Label();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMaximumSize(null);
        setPreferredSize(null);
        getContentPane().setLayout(new javax.swing.BoxLayout(getContentPane(), javax.swing.BoxLayout.LINE_AXIS));

        pnlEditarDatos.setBackground(new java.awt.Color(255, 255, 255));
        pnlEditarDatos.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitulo.setBackground(new java.awt.Color(255, 255, 255));
        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 70)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(5, 1, 97));
        lblTitulo.setText("Editar Datos");
        pnlEditarDatos.add(lblTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 140, -1, -1));

        lblNombre.setBackground(new java.awt.Color(255, 255, 255));
        lblNombre.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblNombre.setForeground(new java.awt.Color(5, 1, 97));
        lblNombre.setText("Nombre:");
        pnlEditarDatos.add(lblNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 290, -1, -1));

        lblTelefono.setBackground(new java.awt.Color(255, 255, 255));
        lblTelefono.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblTelefono.setForeground(new java.awt.Color(5, 1, 97));
        lblTelefono.setText("Télefono:");
        pnlEditarDatos.add(lblTelefono, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 620, -1, -1));

        lblNacimiento.setBackground(new java.awt.Color(255, 255, 255));
        lblNacimiento.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblNacimiento.setForeground(new java.awt.Color(5, 1, 97));
        lblNacimiento.setText("Fecha de Nacimiento:");
        pnlEditarDatos.add(lblNacimiento, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 580, -1, -1));

        txtNombre.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtNombre.setEnabled(false);
        txtNombre.setNextFocusableComponent(txtTelefono);
        txtNombre.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNombreActionPerformed(evt);
            }
        });
        pnlEditarDatos.add(txtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 290, 250, 35));

        txtTelefono.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtTelefono.setNextFocusableComponent(txtContactoEmergencia);
        txtTelefono.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTelefonoActionPerformed(evt);
            }
        });
        pnlEditarDatos.add(txtTelefono, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 620, 250, 35));

        txtNacimiento.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtNacimiento.setNextFocusableComponent(txtCalle);
        txtNacimiento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNacimientoActionPerformed(evt);
            }
        });
        pnlEditarDatos.add(txtNacimiento, new org.netbeans.lib.awtextra.AbsoluteConstraints(1080, 580, 250, 35));

        lblTMembresia.setBackground(new java.awt.Color(255, 255, 255));
        lblTMembresia.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblTMembresia.setForeground(new java.awt.Color(5, 1, 97));
        lblTMembresia.setText("Tipo de Membresía:");
        pnlEditarDatos.add(lblTMembresia, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 460, -1, -1));

        cmbTMembresia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cmbTMembresia.setForeground(new java.awt.Color(5, 1, 97));
        cmbTMembresia.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Público General", "Estudiantes" }));
        cmbTMembresia.setEnabled(false);
        cmbTMembresia.setNextFocusableComponent(btnGuardar);
        pnlEditarDatos.add(cmbTMembresia, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 460, 250, 35));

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
        pnlEditarDatos.add(btnGuardar, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 670, 170, -1));

        btnCancelar.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnCancelar.setForeground(new java.awt.Color(5, 1, 97));
        btnCancelar.setText("CANCELAR");
        btnCancelar.setNextFocusableComponent(txtCorreo);
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });
        pnlEditarDatos.add(btnCancelar, new org.netbeans.lib.awtextra.AbsoluteConstraints(960, 670, 180, -1));

        txtApPaterno.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtApPaterno.setEnabled(false);
        txtApPaterno.setMinimumSize(new java.awt.Dimension(64, 32));
        txtApPaterno.setNextFocusableComponent(txtTelefono);
        txtApPaterno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtApPaternoActionPerformed(evt);
            }
        });
        pnlEditarDatos.add(txtApPaterno, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 340, 250, 35));

        txtApMaterno.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtApMaterno.setEnabled(false);
        txtApMaterno.setMinimumSize(new java.awt.Dimension(64, 32));
        txtApMaterno.setNextFocusableComponent(txtTelefono);
        txtApMaterno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtApMaternoActionPerformed(evt);
            }
        });
        pnlEditarDatos.add(txtApMaterno, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 400, 250, 35));

        lblApMaterno.setBackground(new java.awt.Color(255, 255, 255));
        lblApMaterno.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblApMaterno.setForeground(new java.awt.Color(5, 1, 97));
        lblApMaterno.setText("Apellido Materno:");
        pnlEditarDatos.add(lblApMaterno, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 400, -1, 35));

        lblApPaterno.setBackground(new java.awt.Color(255, 255, 255));
        lblApPaterno.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblApPaterno.setForeground(new java.awt.Color(5, 1, 97));
        lblApPaterno.setText("Apellido Paterno:");
        pnlEditarDatos.add(lblApPaterno, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 340, -1, 35));

        lblCodigoPostal.setBackground(new java.awt.Color(255, 255, 255));
        lblCodigoPostal.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblCodigoPostal.setForeground(new java.awt.Color(5, 1, 97));
        lblCodigoPostal.setText("Codigo Postal:");
        pnlEditarDatos.add(lblCodigoPostal, new org.netbeans.lib.awtextra.AbsoluteConstraints(880, 530, -1, 35));

        lblColonia.setBackground(new java.awt.Color(255, 255, 255));
        lblColonia.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblColonia.setForeground(new java.awt.Color(5, 1, 97));
        lblColonia.setText("Colonia:");
        pnlEditarDatos.add(lblColonia, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 480, -1, 35));

        lblCalle.setBackground(new java.awt.Color(255, 255, 255));
        lblCalle.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblCalle.setForeground(new java.awt.Color(5, 1, 97));
        lblCalle.setText("Calle:");
        pnlEditarDatos.add(lblCalle, new org.netbeans.lib.awtextra.AbsoluteConstraints(970, 430, -1, 35));

        txtCodigoPostal.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCodigoPostal.setNextFocusableComponent(btnGuardar);
        txtCodigoPostal.setPreferredSize(new java.awt.Dimension(64, 32));
        txtCodigoPostal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCodigoPostalActionPerformed(evt);
            }
        });
        pnlEditarDatos.add(txtCodigoPostal, new org.netbeans.lib.awtextra.AbsoluteConstraints(1080, 530, 250, 35));

        txtColonia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtColonia.setNextFocusableComponent(txtCodigoPostal);
        txtColonia.setPreferredSize(new java.awt.Dimension(64, 32));
        txtColonia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtColoniaActionPerformed(evt);
            }
        });
        pnlEditarDatos.add(txtColonia, new org.netbeans.lib.awtextra.AbsoluteConstraints(1080, 480, 250, 35));

        txtCalle.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCalle.setNextFocusableComponent(txtColonia);
        txtCalle.setPreferredSize(new java.awt.Dimension(64, 32));
        txtCalle.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCalleActionPerformed(evt);
            }
        });
        pnlEditarDatos.add(txtCalle, new org.netbeans.lib.awtextra.AbsoluteConstraints(1080, 430, 250, 35));

        lblCorreo.setBackground(new java.awt.Color(255, 255, 255));
        lblCorreo.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblCorreo.setForeground(new java.awt.Color(5, 1, 97));
        lblCorreo.setText("Correo:");
        pnlEditarDatos.add(lblCorreo, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 560, -1, 35));

        txtCorreo.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCorreo.setToolTipText("ejemplo@gmail.com");
        txtCorreo.setMinimumSize(new java.awt.Dimension(64, 32));
        txtCorreo.setNextFocusableComponent(txtTelefono);
        txtCorreo.setOpaque(true);
        txtCorreo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCorreoActionPerformed(evt);
            }
        });
        pnlEditarDatos.add(txtCorreo, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 570, 250, 35));

        lblTelEmergencia.setBackground(new java.awt.Color(255, 255, 255));
        lblTelEmergencia.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblTelEmergencia.setForeground(new java.awt.Color(5, 1, 97));
        lblTelEmergencia.setText("Tel Emergencia:");
        pnlEditarDatos.add(lblTelEmergencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(870, 330, 180, 35));

        txtCiudad.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtCiudad.setNextFocusableComponent(txtCalle);
        txtCiudad.setPreferredSize(new java.awt.Dimension(64, 32));
        txtCiudad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCiudadActionPerformed(evt);
            }
        });
        pnlEditarDatos.add(txtCiudad, new org.netbeans.lib.awtextra.AbsoluteConstraints(1080, 380, 250, 35));

        lblMembresia.setBackground(new java.awt.Color(255, 255, 255));
        lblMembresia.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblMembresia.setForeground(new java.awt.Color(5, 1, 97));
        lblMembresia.setText("Membresía:");
        pnlEditarDatos.add(lblMembresia, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 510, -1, -1));

        cmbDuracionMmembresia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cmbDuracionMmembresia.setForeground(new java.awt.Color(5, 1, 97));
        cmbDuracionMmembresia.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Visita", "Mensual", "Bimestral", "Trimestral", "Semestral", "Anual", "Estudiante Mensual", "Estudiante Bimestral", "Estudiante Trimestral", "Estudiante Anual" }));
        cmbDuracionMmembresia.setEnabled(false);
        pnlEditarDatos.add(cmbDuracionMmembresia, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 515, 250, 35));
        pnlEditarDatos.add(txtIconos, new org.netbeans.lib.awtextra.AbsoluteConstraints(286, 210, -1, -1));

        txtContactoEmergencia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtContactoEmergencia.setNextFocusableComponent(txtTelEmergencia);
        txtContactoEmergencia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtContactoEmergenciaActionPerformed(evt);
            }
        });
        pnlEditarDatos.add(txtContactoEmergencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(1080, 280, 250, 35));

        txtTelEmergencia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtTelEmergencia.setNextFocusableComponent(txtCiudad);
        txtTelEmergencia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTelEmergenciaActionPerformed(evt);
            }
        });
        pnlEditarDatos.add(txtTelEmergencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(1080, 330, 250, 35));

        lblCiudad.setBackground(new java.awt.Color(255, 255, 255));
        lblCiudad.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblCiudad.setForeground(new java.awt.Color(5, 1, 97));
        lblCiudad.setText("Ciudad:");
        pnlEditarDatos.add(lblCiudad, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 380, 100, 35));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/logochetrain.png"))); // NOI18N
        pnlEditarDatos.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 320));

        lblContacto.setBackground(new java.awt.Color(255, 255, 255));
        lblContacto.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblContacto.setForeground(new java.awt.Color(5, 1, 97));
        lblContacto.setText("Contacto Emergencia:");
        pnlEditarDatos.add(lblContacto, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 280, 240, 35));

        getContentPane().add(pnlEditarDatos);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        // TODO add your handling code here:
       this.dispose(); // Cierra la ventana de edición
        if (listaClientesFrame != null) {
            listaClientesFrame.setVisible(true); // Vuelve a mostrar ListaClientes
        }
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        // TODO add your handling code here:
    // 1. Recopilar solo los datos editables del formulario
     ClienteFormDTO dto = new ClienteFormDTO();

    // Datos no editables
    dto.nombre = clienteAEditar.getNombre();
    dto.apPaterno = clienteAEditar.getApellidoPaterno();
    dto.apMaterno = clienteAEditar.getApellidoMaterno();
    

    // Datos editables
    dto.telefono = txtTelefono.getText().trim();
    dto.ciudad = txtCiudad.getText().trim();
    dto.calle = txtCalle.getText().trim();
    dto.colonia = txtColonia.getText().trim();
    dto.codigoPostal = txtCodigoPostal.getText().trim();
    dto.tipoMembresia = (String) cmbTMembresia.getSelectedItem();
    dto.contactoEmergencia = txtContactoEmergencia.getText().trim();
    dto.telefonoEmergencia = txtTelEmergencia.getText().trim();
    dto.correo = txtCorreo.getText().trim();

    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    try {
        dto.nacimiento = sdf.parse(txtNacimiento.getText());
    } catch (ParseException e) {
        JOptionPane.showMessageDialog(this, 
            "Formato de fecha de nacimiento inválido. Usa dd/MM/yyyy.", 
            "Error de Formato", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // Validación de campos obligatorios
    Component[] camposAValidar = {
        txtCorreo, txtTelefono, txtCiudad, txtCalle, txtColonia, txtCodigoPostal, txtContactoEmergencia, txtTelEmergencia
    };
    String campoFaltante = ValidacionGeneral.validarCampos(camposAValidar);
    if (campoFaltante != null) {
        JOptionPane.showMessageDialog(this,
                                      "❗ El campo \"" + campoFaltante + "\" es obligatorio.",
                                      "Campo Obligatorio",
                                      JOptionPane.WARNING_MESSAGE);
        return;
    }

    // Validaciones específicas
    if (!ValidacionGeneral.esTelefonoValido(dto.telefono)) {
        JOptionPane.showMessageDialog(this, "⚠️ El teléfono debe tener exactamente 10 dígitos.", "Formato Inválido", JOptionPane.WARNING_MESSAGE);
        txtTelefono.requestFocus();
        return;
    }
    if (!ValidacionGeneral.esTelefonoValido(dto.telefonoEmergencia)) {
        JOptionPane.showMessageDialog(this, "⚠️ El teléfono de emergencia debe tener exactamente 10 dígitos.", "Formato Inválido", JOptionPane.WARNING_MESSAGE);
        txtTelEmergencia.requestFocus();
        return;
    }

    if (!ValidacionGeneral.esDireccionValida(dto.ciudad) ||
        !ValidacionGeneral.esDireccionValida(dto.calle) ||
        !ValidacionGeneral.esDireccionValida(dto.colonia)) {
        JOptionPane.showMessageDialog(this, "⚠️ Verifica los campos de dirección (ciudad, calle, colonia).", "Formato Inválido", JOptionPane.WARNING_MESSAGE);
        return;
    }

    if (!ValidacionGeneral.esCodigoPostalValido(dto.codigoPostal)) {
        JOptionPane.showMessageDialog(this, "⚠️ El código postal debe ser numérico y de 5 dígitos.", "Formato Inválido", JOptionPane.WARNING_MESSAGE);
        txtCodigoPostal.requestFocus();
        return;
    }
    
    String mensajeErrorCorreo = obtenerMensajeErrorCorreo(dto.correo);
    if (mensajeErrorCorreo != null) {
        JOptionPane.showMessageDialog(this, mensajeErrorCorreo, "Correo Inválido", JOptionPane.WARNING_MESSAGE);
        txtCorreo.requestFocus();
        return;
    }


    // Validación duplicados (correo y teléfono)
    Cliente clienteModificado = new Cliente();
    clienteModificado.setCorreoElectronico(dto.correo);
    clienteModificado.setTelefonoMovil(dto.telefono);
    clienteModificado.setIdCliente(clienteAEditar.getIdCliente());

    String errorDuplicado = ValidacionGeneral.validarCamposUnicosEdicion(clienteModificado, clienteAEditar);
    if (errorDuplicado != null) {
        JOptionPane.showMessageDialog(this, errorDuplicado, "Dato duplicado", JOptionPane.WARNING_MESSAGE);
        return;
    }

    // Comparación para detectar cambios
    boolean datosModificados = 
        !dto.correo.equals(clienteAEditar.getCorreoElectronico()) ||
        !dto.telefono.equals(clienteAEditar.getTelefonoMovil()) ||
        !dto.ciudad.equals(clienteAEditar.getCiudad()) ||
        !dto.calle.equals(clienteAEditar.getCalle()) ||
        !dto.colonia.equals(clienteAEditar.getColonia()) ||
        !dto.codigoPostal.equals(clienteAEditar.getCodigoPostal()) ||
        !dto.tipoMembresia.equals(clienteAEditar.getTipoMembresia()) ||
        !dto.contactoEmergencia.equals(clienteAEditar.getContactoEmergencia()) ||
        !dto.telefonoEmergencia.equals(clienteAEditar.getTelefonoEmergencia()) ||
        ((dto.nacimiento != null && clienteAEditar.getFechaNacimiento() == null) ||
         (dto.nacimiento == null && clienteAEditar.getFechaNacimiento() != null) ||
         (dto.nacimiento != null && !dto.nacimiento.equals(clienteAEditar.getFechaNacimiento())));

    if (!datosModificados) {
        JOptionPane.showMessageDialog(this, 
            "No se detectaron cambios para guardar.", 
            "Información", JOptionPane.INFORMATION_MESSAGE);
        return;
    }

    // Actualizar objeto cliente
    clienteAEditar.setTelefonoMovil(dto.telefono);
    clienteAEditar.setCiudad(dto.ciudad);
    clienteAEditar.setCalle(dto.calle);
    clienteAEditar.setColonia(dto.colonia);
    clienteAEditar.setCodigoPostal(dto.codigoPostal);
    clienteAEditar.setFechaNacimiento(dto.nacimiento);
    clienteAEditar.setTipoMembresia(dto.tipoMembresia);
    clienteAEditar.setContactoEmergencia(dto.contactoEmergencia);
    clienteAEditar.setTelefonoEmergencia(dto.telefonoEmergencia);
    clienteAEditar.setCorreoElectronico(dto.correo);


    if (clienteDAO.actualizarCliente(clienteAEditar)) {
        JOptionPane.showMessageDialog(this, 
            "Datos actualizados exitosamente.", 
            "Éxito", JOptionPane.INFORMATION_MESSAGE);
        this.dispose();
        if (listaClientesFrame != null) {
            listaClientesFrame.actualizarTablaClientes();
            listaClientesFrame.setVisible(true);
        }
    } else {
        JOptionPane.showMessageDialog(this, 
            "Error al actualizar los datos.", 
            "Error", JOptionPane.ERROR_MESSAGE);
    }
   


    }//GEN-LAST:event_btnGuardarActionPerformed

    private void txtNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreActionPerformed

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

    private void txtTelefonoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefonoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefonoActionPerformed

    private void txtCiudadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCiudadActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCiudadActionPerformed

    private void txtNacimientoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNacimientoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNacimientoActionPerformed

    private void txtContactoEmergenciaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtContactoEmergenciaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtContactoEmergenciaActionPerformed

    private void txtTelEmergenciaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelEmergenciaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelEmergenciaActionPerformed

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
            java.util.logging.Logger.getLogger(LCEditarDatos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(LCEditarDatos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(LCEditarDatos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(LCEditarDatos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JComboBox<String> cmbDuracionMmembresia;
    private javax.swing.JComboBox<String> cmbTMembresia;
    private javax.swing.JLabel jLabel1;
    private java.awt.Label lblApMaterno;
    private java.awt.Label lblApPaterno;
    private java.awt.Label lblCalle;
    private java.awt.Label lblCiudad;
    private java.awt.Label lblCodigoPostal;
    private java.awt.Label lblColonia;
    private java.awt.Label lblContacto;
    private java.awt.Label lblCorreo;
    private java.awt.Label lblMembresia;
    private java.awt.Label lblNacimiento;
    private java.awt.Label lblNombre;
    private java.awt.Label lblTMembresia;
    private java.awt.Label lblTelEmergencia;
    private java.awt.Label lblTelefono;
    private java.awt.Label lblTitulo;
    private javax.swing.JPanel pnlEditarDatos;
    private javax.swing.JTextField txtApMaterno;
    private javax.swing.JTextField txtApPaterno;
    private javax.swing.JTextField txtCalle;
    private javax.swing.JTextField txtCiudad;
    private javax.swing.JTextField txtCodigoPostal;
    private javax.swing.JTextField txtColonia;
    private javax.swing.JTextField txtContactoEmergencia;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JLabel txtIconos;
    private javax.swing.JTextField txtNacimiento;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtTelEmergencia;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}
