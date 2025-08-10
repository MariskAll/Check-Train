/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
// Swing y AWT
package com.mycompany.checktrain.util;

import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;

// JDBC y utilidades
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

// Modelo y DAO
import com.mycompany.modelo.Cliente;
import com.mycompany.dao.impl.ClienteDAOImpl;

// Tu TableModel personalizado (si aplica)
import com.mycompany.checktrain.util.NoEditableTableModel;

/**
 *
 * @author oscar
 */
public class ClientTableManagerRecepcionista {
    private final ClienteDAOImpl clienteDAO;
    private NoEditableTableModel tableModel;
    private TableRowSorter<NoEditableTableModel> sorter;
    private final JTable targetTable;
    private final JTextField searchField;

    public ClientTableManagerRecepcionista(JTable table, JTextField searchField) {
        this.targetTable = table;
        this.searchField = searchField;
        this.clienteDAO = new ClienteDAOImpl();
        initializeTable();
        setupSearchListener();
        loadClientData();
    }

    private void initializeTable() {
        String[] columnNames = {
            "ID",
            "Nombre Completo",
            "Contacto Emergencia",
            "Teléfono Emergencia"
        };
        tableModel = new NoEditableTableModel(columnNames, 0);
        targetTable.setModel(tableModel);

        // Ocultar ID
        targetTable.getColumnModel().getColumn(0).setMinWidth(0);
        targetTable.getColumnModel().getColumn(0).setMaxWidth(0);
        targetTable.getColumnModel().getColumn(0).setWidth(0);
        targetTable.getColumnModel().getColumn(0).setPreferredWidth(0);

        sorter = new TableRowSorter<>(tableModel);
        targetTable.setRowSorter(sorter);
    }

    private void setupSearchListener() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
    }

    public void loadClientData() {
        tableModel.setRowCount(0);
        List<Cliente> clientes = clienteDAO.obtenerTodosLosClientes();
        for (Cliente c : clientes) {
            tableModel.addRow(new Object[]{
                c.getIdCliente(),
                c.getNombre() + " " + c.getApellidoPaterno() + " " + c.getApellidoMaterno(),
                c.getContactoEmergencia(),
                c.getTelefonoEmergencia()
            });
        }
    }

    public void applyFilter() {
        String texto = searchField.getText().trim();
        if (texto.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + texto, 1)); // busca solo en la columna de nombre completo
        }
    }

    public int getSelectedClientId() {
        int selectedRowInView = targetTable.getSelectedRow();
        if (selectedRowInView >= 0) {
            int modelRow = targetTable.convertRowIndexToModel(selectedRowInView);
            Object idObj = tableModel.getValueAt(modelRow, 0);
            if (idObj instanceof Integer) return (Integer) idObj;
            if (idObj instanceof Long) return ((Long) idObj).intValue();
            if (idObj instanceof String) {
                try { return Integer.parseInt((String) idObj); } catch (NumberFormatException e) { }
            }
        }
        return -1;
    }
}

