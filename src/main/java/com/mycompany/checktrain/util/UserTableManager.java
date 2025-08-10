/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;
/**
 *
 * @author aiman
 */
import com.mycompany.dao.UsuarioDAO;
import com.mycompany.dao.impl.UsuarioDAOImpl;
import com.mycompany.modelo.Usuario;

import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;

public class UserTableManager {
    private final UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
    private final NoEditableTableModel tableModel;
    private final TableRowSorter<NoEditableTableModel> sorter;
    private final JTable targetTable;
    private final JTextField searchField;
    private final JComboBox<String> statusComboBox;

    // Listener reutilizable
    private final ActionListener comboListener = e -> applyFilters();

    public UserTableManager(JTable table, JTextField searchField, JComboBox<String> statusComboBox) {
        this.targetTable     = table;
        this.searchField     = searchField;
        this.statusComboBox  = statusComboBox;
        this.tableModel      = new NoEditableTableModel(new Object[]{"ID", "Usuario", "Rol", "Estado"}, 0);
        this.sorter          = new TableRowSorter<>(tableModel);

        initializeTable();
        setupListeners();
        loadUserData();
    }

    private void initializeTable() {
        targetTable.setModel(tableModel);
        targetTable.setRowSorter(sorter);
        targetTable.getColumnModel().getColumn(0).setMinWidth(0);
        targetTable.getColumnModel().getColumn(0).setMaxWidth(0);
        targetTable.getColumnModel().getColumn(0).setWidth(0);
    }

    private void setupListeners() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });
        statusComboBox.addActionListener(comboListener);
    }

    public void loadUserData() {
        List<Usuario> usuarios = usuarioDAO.obtenerTodosLosUsuarios();
        tableModel.setRowCount(0);

        for (Usuario u : usuarios) {
            String estado = u.getActivo() == 1 ? "Activo" : "Inactivo";
            tableModel.addRow(new Object[]{
                u.getIdUsuario(),
                u.getNombreUsuarioSistema(),
                u.getRol(),
                estado
            });
        }
        applyFilters();
    }

    private void applyFilters() {
        String texto  = searchField.getText().trim().toLowerCase();
        String estado = (String) statusComboBox.getSelectedItem();

        List<RowFilter<NoEditableTableModel, Object>> filters = new ArrayList<>();
        if (!texto.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + texto, 1, 2));
        }
        if (!"Todos".equals(estado)) {
            filters.add(RowFilter.regexFilter(estado, 3));
        }

        if (filters.isEmpty()) {
            sorter.setRowFilter(null);
        } else if (filters.size() == 1) {
            sorter.setRowFilter(filters.get(0));
        } else {
            sorter.setRowFilter(RowFilter.andFilter(filters));
        }
    }

    /** Resetea filtro, recarga datos y reactiva listener */
    public void refreshTable(boolean resetCombo) {
    if (resetCombo) {
        statusComboBox.removeActionListener(comboListener);
        statusComboBox.setSelectedItem("Todos");
        statusComboBox.addActionListener(comboListener);
    }
    loadUserData();
}

    public int getSelectedUserId() {
        int viewRow = targetTable.getSelectedRow();
        if (viewRow < 0) return -1;
        int modelRow = targetTable.convertRowIndexToModel(viewRow);
        return (int) tableModel.getValueAt(modelRow, 0);
    }
}