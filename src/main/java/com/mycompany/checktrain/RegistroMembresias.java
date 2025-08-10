/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.checktrain;

import com.mycompany.checktrain.util.FormularioUtils;
import com.mycompany.checktrain.util.NavegacionManager;
import com.mycompany.dao.TipoMembresiaDAO;
import com.mycompany.dao.impl.TipoMembresiaDAOImpl;
import com.mycompany.modelo.TipoMembresia;
import com.mycompany.checktrain.util.NumericDocumentFilter;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLIntegrityConstraintViolationException;

import javax.swing.text.AbstractDocument;
import java.awt.Color;
import javax.swing.SwingUtilities;
import javax.swing.DefaultComboBoxModel;
import java.sql.SQLException;
import java.util.List;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.JTable;
import java.awt.Font;
import java.awt.Component;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 *
 * @author aiman
 */
public class RegistroMembresias extends javax.swing.JFrame {

    private final TipoMembresiaDAO dao = new TipoMembresiaDAOImpl();
    private DefaultTableModel model;
    private int selectedId = -1;
    private boolean estaCargando = false;  


    public RegistroMembresias() {
        initComponents();
        pack(); 
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(new Color(255, 255, 255));
        
        txtDuracion.setEditable(false);
        FuncionesEsteticas();
        configurarTabla();
        configurarFiltros();
        inicializarCombos();
        configurarDuracionAutomatica();
        configurarFormatoPrecio();
        cargarTabla();
        inicializarListeners();
        
    }
    
    private void FuncionesEsteticas() {
        FormularioUtils.configurarAvanceConEnter(
            new Component[]{cmbTipoMembresia, cmbMembresia, txtPrecio},
            btnGuardarMembresia
        );
    }
    
    private void configurarTabla() {
    model = new DefaultTableModel(
        new String[]{"ID", "Tipo", "Duración", "Precio"},
        0
    ) {
        @Override 
        public boolean isCellEditable(int r, int c) { return false; }
        
        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0 ? Integer.class : Object.class;
        }
    };
    
    tblMembresiasCambios.setModel(model);
    tblMembresiasCambios.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            // Resaltar filas de categoría
            if (value != null && value.toString().startsWith("<html><b>")) {
                c.setBackground(new Color(230, 230, 230)); // Fondo gris claro
                c.setFont(c.getFont().deriveFont(Font.BOLD));
                c.setForeground(new Color(5, 1, 97)); // Color azul oscuro
            } else {
                c.setBackground(isSelected ? new Color(200, 220, 255) : Color.WHITE);
            }
            
            return c;
        }
    });
}
    private void inicializarCombos() {
    // Combo de tipo de membresía (Público General/Estudiante)
    cmbTipoMembresia.setModel(new DefaultComboBoxModel<>(
        new String[]{"Público General", "Estudiante"}
    ));
    
    // Combo de periodos de membresía
    cmbMembresia.setModel(new DefaultComboBoxModel<>(
        new String[]{"Visita", "Mensual", "Bimestral", "Trimestral", "Semestral", "Anual"}
    ));
    
    // Actualizar duración cuando cambie cualquier combo
    cmbTipoMembresia.addActionListener(e -> actualizarDuracionSegunTipo());
    cmbMembresia.addActionListener(e -> actualizarDuracionSegunTipo());
    
    // Seleccionar primer elemento por defecto
    cmbTipoMembresia.setSelectedIndex(0);
    cmbMembresia.setSelectedIndex(0);
}

    private void configurarFiltros() {
        ((AbstractDocument) txtDuracion.getDocument())
            .setDocumentFilter(new NumericDocumentFilter(4, false));
        ((AbstractDocument) txtPrecio.getDocument())
            .setDocumentFilter(new NumericDocumentFilter(10, true));
    }

    private void configurarDuracionAutomatica() {
        cmbMembresia.addActionListener(e -> {
            actualizarDuracionSegunTipo();
        });
        if (cmbMembresia.getItemCount() > 0) {
            cmbMembresia.setSelectedIndex(0);
        }
    }

    private void configurarFormatoPrecio() {
        txtPrecio.setText("$ 0.00");
        txtPrecio.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                String raw = txtPrecio.getText()
                    .replaceAll("[^\\d.]", "")
                    .trim();
                txtPrecio.setText(raw);
            }
            @Override
            public void focusLost(FocusEvent e) {
                try {
                    String input = txtPrecio.getText().trim();
                    double value = input.isEmpty() ? 0.0 : Double.parseDouble(input);
                    txtPrecio.setText(String.format("$ %.2f", value));
                } catch (NumberFormatException ex) {
                    txtPrecio.setText("$ 0.00");
                }
            }
        });
    }

    private void cargarTabla() {
    model.setRowCount(0); // Limpiar tabla
    
    try {
        List<TipoMembresia> lista = dao.obtenerTodas();
        
        // Agrupar por tipo (Público General/Estudiante)
        Map<String, List<TipoMembresia>> agrupadas = lista.stream()
            .collect(Collectors.groupingBy(t -> 
                t.getTipo().startsWith("Estudiante") ? "Estudiante" : "Público General"));
        
        // Agregar filas con separadores
        agregarGrupoATabla("Público General", agrupadas.getOrDefault("Público General", new ArrayList<>()));
        agregarGrupoATabla("Estudiante", agrupadas.getOrDefault("Estudiante", new ArrayList<>()));
        
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Error al cargar datos:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}

private void agregarGrupoATabla(String categoria, List<TipoMembresia> membresias) {
    // Agregar fila de categoría (como separador)
    model.addRow(new Object[]{
        null, // ID vacío
        "<html><b>" + categoria + "</b></html>",
        "", // Duración vacía
        ""  // Precio vacío
    });
    
    // Agregar cada membresía del grupo
    for (TipoMembresia t : membresias) {
        String tipoSimple = t.getTipo().replace("Estudiante ", "");
        model.addRow(new Object[]{
            t.getIdTipoMembresia(),
            tipoSimple,
            t.getDuracion(),
            String.format("$ %.2f", t.getPrecio())
        });
    }
}
private void limpiarFormularioCompleto() {
    estaCargando = true;
    try {
        selectedId = -1;
        cmbTipoMembresia.setSelectedIndex(0);
        cmbMembresia.setSelectedIndex(0);
        txtDuracion.setText("");
        txtPrecio.setText("");
        tblMembresiasCambios.clearSelection();
    } finally {
        estaCargando = false;
    }

    SwingUtilities.invokeLater(() -> {
        actualizarDuracionSegunTipo();
        txtPrecio.setText("$ 0.00");
        cmbTipoMembresia.requestFocusInWindow();
    });
}


    private void mostrarError(String mensaje, String titulo) {
    JOptionPane.showMessageDialog(
        this,
        mensaje,
        titulo,
        JOptionPane.ERROR_MESSAGE);
}


private void actualizarDuracionSegunTipo() {
    if (estaCargando) return;
    
    String periodo = cmbMembresia.getSelectedItem().toString();
    int valorDuracion = switch (periodo) {
        case "Visita" -> 1;
        case "Mensual" -> 1;
        case "Bimestral" -> 2;
        case "Trimestral" -> 3;
        case "Semestral" -> 6;
        case "Anual" -> 12;
        default -> 0;
    };
    txtDuracion.setText(String.valueOf(valorDuracion));
}
    
    private void inicializarListeners() {
    tblMembresiasCambios.getSelectionModel()
        .addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;

            int rowView = tblMembresiasCambios.getSelectedRow();
            if (rowView < 0) {
                selectedId = -1;
                return;
            }

            int rowModel = tblMembresiasCambios.convertRowIndexToModel(rowView);
            Object valor = tblMembresiasCambios.getModel().getValueAt(rowModel, 0);

            if (valor instanceof Integer) {
                // Fila válida: guardamos el ID
                selectedId = (Integer) valor;
                tblMembresiasCambios.setSelectionBackground(new Color(200, 220, 255));
            } else {
                // Fila “separador” u otra inválida: deseleccionamos sin alerta
                selectedId = -1;
                tblMembresiasCambios.clearSelection();
            }
        });
}

    
    private void tblMembresiasCambiosMouseClicked(java.awt.event.MouseEvent evt) {
    int rowView = tblMembresiasCambios.getSelectedRow();
    if (rowView < 0) return;

    int rowModel = tblMembresiasCambios.convertRowIndexToModel(rowView);
    Object valor = tblMembresiasCambios.getModel().getValueAt(rowModel, 0);

    if (valor instanceof Integer) {
        selectedId = (Integer) valor;
        tblMembresiasCambios.setSelectionBackground(new Color(200, 220, 255));
    } else {
        selectedId = -1;
        tblMembresiasCambios.clearSelection();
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

        pnlMembresias = new javax.swing.JPanel();
        lblTitulo = new java.awt.Label();
        lblMembresia = new java.awt.Label();
        lblMonto = new java.awt.Label();
        lblFecha = new java.awt.Label();
        txtPrecio = new javax.swing.JTextField();
        btnEditar = new javax.swing.JButton();
        btnRegresar = new javax.swing.JButton();
        cmbMembresia = new javax.swing.JComboBox<>();
        btnGuardarMembresia = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblMembresiasCambios = new javax.swing.JTable();
        txtDuracion = new javax.swing.JTextField();
        cmbTipoMembresia = new javax.swing.JComboBox<>();
        lblMembresia1 = new java.awt.Label();
        jLabel2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        setMaximumSize(null);
        setPreferredSize(null);
        getContentPane().setLayout(new javax.swing.BoxLayout(getContentPane(), javax.swing.BoxLayout.LINE_AXIS));

        pnlMembresias.setBackground(new java.awt.Color(255, 255, 255));
        pnlMembresias.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitulo.setBackground(new java.awt.Color(255, 255, 255));
        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 70)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(5, 1, 97));
        lblTitulo.setText("Membresías");
        pnlMembresias.add(lblTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(571, 184, -1, 81));

        lblMembresia.setBackground(new java.awt.Color(255, 255, 255));
        lblMembresia.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblMembresia.setForeground(new java.awt.Color(5, 1, 97));
        lblMembresia.setText("Membresía:");
        pnlMembresias.add(lblMembresia, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 390, -1, -1));

        lblMonto.setBackground(new java.awt.Color(255, 255, 255));
        lblMonto.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblMonto.setForeground(new java.awt.Color(5, 1, 97));
        lblMonto.setText("Precio:");
        pnlMembresias.add(lblMonto, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 460, -1, -1));

        lblFecha.setBackground(new java.awt.Color(255, 255, 255));
        lblFecha.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblFecha.setForeground(new java.awt.Color(5, 1, 97));
        lblFecha.setText("Duración:");
        pnlMembresias.add(lblFecha, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 530, 110, -1));

        txtPrecio.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtPrecio.setNextFocusableComponent(btnGuardarMembresia);
        txtPrecio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPrecioActionPerformed(evt);
            }
        });
        pnlMembresias.add(txtPrecio, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 460, 262, 35));

        btnEditar.setBackground(new java.awt.Color(0, 118, 195));
        btnEditar.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnEditar.setForeground(new java.awt.Color(255, 255, 255));
        btnEditar.setText("EDITAR");
        btnEditar.setMaximumSize(new java.awt.Dimension(151, 39));
        btnEditar.setMinimumSize(new java.awt.Dimension(151, 39));
        btnEditar.setNextFocusableComponent(btnRegresar);
        btnEditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarActionPerformed(evt);
            }
        });
        pnlMembresias.add(btnEditar, new org.netbeans.lib.awtextra.AbsoluteConstraints(408, 642, 160, -1));

        btnRegresar.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnRegresar.setForeground(new java.awt.Color(5, 1, 97));
        btnRegresar.setText("REGRESAR");
        btnRegresar.setNextFocusableComponent(cmbTipoMembresia);
        btnRegresar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegresarActionPerformed(evt);
            }
        });
        pnlMembresias.add(btnRegresar, new org.netbeans.lib.awtextra.AbsoluteConstraints(788, 642, 160, -1));

        cmbMembresia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cmbMembresia.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Visita", "Mensual", "Bimestral", "Trimestral", "Semestral", "Anual" }));
        cmbMembresia.setNextFocusableComponent(txtPrecio);
        pnlMembresias.add(cmbMembresia, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 390, 262, 35));

        btnGuardarMembresia.setBackground(new java.awt.Color(0, 118, 195));
        btnGuardarMembresia.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btnGuardarMembresia.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardarMembresia.setText("GUARDAR");
        btnGuardarMembresia.setMaximumSize(new java.awt.Dimension(151, 39));
        btnGuardarMembresia.setMinimumSize(new java.awt.Dimension(151, 39));
        btnGuardarMembresia.setNextFocusableComponent(btnEditar);
        btnGuardarMembresia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarMembresiaActionPerformed(evt);
            }
        });
        pnlMembresias.add(btnGuardarMembresia, new org.netbeans.lib.awtextra.AbsoluteConstraints(598, 642, 160, -1));

        tblMembresiasCambios.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Membresía", "Precio", "Duración"
            }
        ));
        jScrollPane1.setViewportView(tblMembresiasCambios);

        pnlMembresias.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 320, 440, 245));

        txtDuracion.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtDuracion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDuracionActionPerformed(evt);
            }
        });
        pnlMembresias.add(txtDuracion, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 530, 262, 35));

        cmbTipoMembresia.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cmbTipoMembresia.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Público General", "Estudiante" }));
        cmbTipoMembresia.setMinimumSize(new java.awt.Dimension(125, 31));
        cmbTipoMembresia.setNextFocusableComponent(cmbMembresia);
        cmbTipoMembresia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTipoMembresiaActionPerformed(evt);
            }
        });
        pnlMembresias.add(cmbTipoMembresia, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 320, 262, 35));

        lblMembresia1.setBackground(new java.awt.Color(255, 255, 255));
        lblMembresia1.setFont(new java.awt.Font("Dialog", 0, 24)); // NOI18N
        lblMembresia1.setForeground(new java.awt.Color(5, 1, 97));
        lblMembresia1.setText("Categoría:");
        pnlMembresias.add(lblMembresia1, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 320, 110, -1));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/logochetrain.png"))); // NOI18N
        pnlMembresias.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 320));

        getContentPane().add(pnlMembresias);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRegresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegresarActionPerformed
        // TODO add your handling code here:
        NavegacionManager.manejarNavegacionPorRol(this, "btnRegresar");
    }//GEN-LAST:event_btnRegresarActionPerformed

    private void txtPrecioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPrecioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPrecioActionPerformed

    private void txtDuracionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDuracionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDuracionActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        // TODO add your handling code here:
       // 1. Obtener fila seleccionada
    int viewRow = tblMembresiasCambios.getSelectedRow();
    if (viewRow < 0) {
        JOptionPane.showMessageDialog(this, 
            "Selecciona una membresía de la tabla primero", 
            "Error", 
            JOptionPane.WARNING_MESSAGE);
        cmbTipoMembresia.requestFocus();
        return;
    }
    
    // 2. Convertir a modelo (por si hay ordenamiento/filtrado)
    int modelRow = tblMembresiasCambios.convertRowIndexToModel(viewRow);
    
    // 3. Verificar que no sea una fila de categoría
    if (model.getValueAt(modelRow, 0) == null) {
        JOptionPane.showMessageDialog(this, 
            "No puedes editar una categoría. Selecciona una membresía específica.", 
            "Error", 
            JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    // 4. Obtener datos de la fila seleccionada
    selectedId = (int) model.getValueAt(modelRow, 0);
    String tipoCompleto = "";
    
    // Buscar hacia arriba para determinar la categoría (Público General/Estudiante)
    for (int i = modelRow; i >= 0; i--) {
        if (model.getValueAt(i, 0) == null) { // Es fila de categoría
            String categoria = model.getValueAt(i, 1).toString()
                .replace("<html><b>", "").replace("</b></html>", "");
            String tipoSimple = model.getValueAt(modelRow, 1).toString();
            tipoCompleto = categoria.equals("Público General") ? tipoSimple : "Estudiante " + tipoSimple;
            break;
        }
    }
    
    String duracion = model.getValueAt(modelRow, 2).toString();
    String precio = model.getValueAt(modelRow, 3).toString().replace("$", "").trim();

    // 5. Cargar datos en los campos del formulario
    estaCargando = true; // Bandera para evitar eventos no deseados
    
    // Determinar valores para los combos
    if (tipoCompleto.startsWith("Estudiante ")) {
        cmbTipoMembresia.setSelectedItem("Estudiante");
        cmbMembresia.setSelectedItem(tipoCompleto.substring("Estudiante ".length()));
    } else {
        cmbTipoMembresia.setSelectedItem("Público General");
        cmbMembresia.setSelectedItem(tipoCompleto);
    }
    
    txtDuracion.setText(duracion);
    txtPrecio.setText(precio);
    
    estaCargando = false;

    // 6. Feedback visual
    tblMembresiasCambios.setSelectionBackground(new Color(173, 216, 230)); // Azul claro
    tblMembresiasCambios.setSelectionForeground(Color.BLACK);
    
    // 7. Feedback al usuario
    JOptionPane.showMessageDialog(this,
        "Editando: " + tipoCompleto + "\n" +
        "Duración: " + duracion + (duracion.equals("1") ? " mes" : " meses") + "\n" +
        "Precio actual: $" + precio,
        "Modo Edición",
        JOptionPane.INFORMATION_MESSAGE);

    // 8. Enfocar campo de precio para edición
    SwingUtilities.invokeLater(() -> {
        txtPrecio.requestFocusInWindow();
        txtPrecio.selectAll();
    });

    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnGuardarMembresiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarMembresiaActionPerformed
        // TODO add your handling code here:
        if (estaCargando) return;

    try {
        // 1) Leer categoría y período
        String categoria = (String) cmbTipoMembresia.getSelectedItem();
        String periodo   = (String) cmbMembresia.getSelectedItem();
        if (categoria == null || periodo == null
            || categoria.isBlank() || periodo.isBlank()) {
            mostrarError("Selecciona categoría y periodo.", "Error");
            return;
        }

        // 2) Construir nombre único
        String tipoCompleto = categoria.equals("Estudiante")
            ? "Estudiante " + periodo
            : periodo;

        // 3) Validar duración
        String durStr = txtDuracion.getText().trim();
        if (durStr.isEmpty()) {
            mostrarError("La duración no puede estar vacía.", "Error");
            return;
        }
        int duracion;
        try {
            duracion = Integer.parseInt(durStr);
        } catch (NumberFormatException ex) {
            mostrarError("La duración debe ser un entero válido.", "Formato inválido");
            return;
        }

        // 4) Validar precio
        String rawPrecio = txtPrecio.getText()
            .replaceAll("[^0-9.]", "")
            .trim();
        if (rawPrecio.isEmpty()) {
            mostrarError("El precio no puede estar vacío.", "Error");
            return;
        }
        double precio;
        try {
            precio = Double.parseDouble(rawPrecio);
            if (precio <= 0) {
                mostrarError("El precio debe ser mayor que cero.", "Valor inválido");
                return;
            }
        } catch (NumberFormatException ex) {
            mostrarError("Precio inválido. Ej: 300 o 300.50", "Formato inválido");
            return;
        }

        // 5) Crear y poblar TipoMembresia
        TipoMembresia tm = new TipoMembresia();
        tm.setTipo(tipoCompleto);
        tm.setDuracion(duracion);
        tm.setPrecio(precio);

        // 6) Insertar o actualizar
        boolean ok;
        if (selectedId < 0) {
            ok = dao.insertar(tm);
        } else {
            tm.setIdTipoMembresia(selectedId);
            ok = dao.actualizar(tm);
        }

        // 7) Mostrar resultado
        if (ok) {
            String msg = (selectedId < 0)
                ? "Membresía creada correctamente."
                : "Membresía actualizada correctamente.";
            JOptionPane.showMessageDialog(
                this,
                msg,
                "Éxito",
                JOptionPane.INFORMATION_MESSAGE
            );
            limpiarFormularioCompleto();
            cargarTabla();
        } else {
            mostrarError("No se pudo guardar la membresía.", "Error");
        }

    } catch (SQLIntegrityConstraintViolationException dup) {
        // Mensaje amigable para clave duplicada
        JOptionPane.showMessageDialog(
            this,
            "Ya existe una membresía con ese nombre.\n" +
            "Si quieres cambiar precio o duración, utiliza el botón EDITAR.",
            "Membresía duplicada",
            JOptionPane.WARNING_MESSAGE
        );
    } catch (SQLException ex) {
        // Mensaje genérico para otros errores de BD
        JOptionPane.showMessageDialog(
            this,
            "Ha ocurrido un error al acceder a la base de datos.\n" +
            "Por favor intenta de nuevo más tarde o contacta al administrador.",
            "Error de base de datos",
            JOptionPane.ERROR_MESSAGE
        );
    } catch (Exception ex) {
        // Captura cualquier otra excepción inesperada
        JOptionPane.showMessageDialog(
            this,
            "Ha ocurrido un error inesperado.\n" +
            "Por favor contacta al soporte técnico.",
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
    }//GEN-LAST:event_btnGuardarMembresiaActionPerformed

    private void cmbTipoMembresiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoMembresiaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbTipoMembresiaActionPerformed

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
            java.util.logging.Logger.getLogger(RegistroMembresias.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(RegistroMembresias.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(RegistroMembresias.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(RegistroMembresias.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new RegistroMembresias().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnGuardarMembresia;
    private javax.swing.JButton btnRegresar;
    private javax.swing.JComboBox<String> cmbMembresia;
    private javax.swing.JComboBox<String> cmbTipoMembresia;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private java.awt.Label lblFecha;
    private java.awt.Label lblMembresia;
    private java.awt.Label lblMembresia1;
    private java.awt.Label lblMonto;
    private java.awt.Label lblTitulo;
    private javax.swing.JPanel pnlMembresias;
    private javax.swing.JTable tblMembresiasCambios;
    private javax.swing.JTextField txtDuracion;
    private javax.swing.JTextField txtPrecio;
    // End of variables declaration//GEN-END:variables
}
