/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;
import com.mycompany.checktrain.util.NoEditableTableModel;
import com.mycompany.dao.impl.ClienteDAOImpl;
import com.mycompany.modelo.Cliente;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import java.util.ArrayList;

/**
 *
 * @author aiman
 */
public class ClientTableManager {
   private final ClienteDAOImpl clienteDAO;
    private NoEditableTableModel tableModel;
    private TableRowSorter<NoEditableTableModel> sorter;
    private final JTable targetTable; // La tabla que gestionará
    private final JTextField searchField; // El campo de texto para la búsqueda
    private final JComboBox<String> statusComboBox;
    
    public ClientTableManager(JTable table, JTextField searchField, JComboBox<String> statusComboBox) {
        this.targetTable = table;
        this.searchField = searchField;
        this.statusComboBox = statusComboBox;
        this.clienteDAO = new ClienteDAOImpl();
        initializeTable();
        setupSearchListener();
        loadClientData(); // Carga inicial de datos
    }

    private void initializeTable() {
    String[] columnNames = {
        "ID",
        "Nombre",
        "Token",
        "Estado Token",
        "Con. de Emergencia",
        "Tel. de Emergencia"
    };
    tableModel = new NoEditableTableModel(columnNames, 0);
    targetTable.setModel(tableModel);

    // Ocultar columna ID
    targetTable.getColumnModel().getColumn(0).setMinWidth(0);
    targetTable.getColumnModel().getColumn(0).setMaxWidth(0);
    targetTable.getColumnModel().getColumn(0).setWidth(0);
    targetTable.getColumnModel().getColumn(0).setPreferredWidth(0);

    // Ajuste opcional de anchos
    targetTable.getColumnModel().getColumn(4).setPreferredWidth(150);
    targetTable.getColumnModel().getColumn(5).setPreferredWidth(120);

    sorter = new TableRowSorter<>(tableModel);
    targetTable.setRowSorter(sorter);
}

    private void setupSearchListener() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyClientFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyClientFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyClientFilter();
            }
        });
        statusComboBox.addActionListener(e -> applyClientFilter());
    }

    public void loadClientData() {
    tableModel.setRowCount(0); // Limpiar la tabla
    List<Cliente> clientes = clienteDAO.obtenerTodosLosClientes();
    for (Cliente cliente : clientes) {
        String estadoToken = (cliente.getEstadoToken() == 1) ? "Activo" : "Inactivo";
        tableModel.addRow(new Object[]{
            cliente.getIdCliente(),
            cliente.getNombre() + " "
                + cliente.getApellidoPaterno() + " "
                + cliente.getApellidoMaterno(),
            cliente.getToken(),
            estadoToken,
            cliente.getContactoEmergencia(),
            cliente.getTelefonoEmergencia()
        });
    }
}

    public void applyClientFilter() {
        RowFilter<NoEditableTableModel, Object> textFilter = null;
        RowFilter<NoEditableTableModel, Object> statusFilter = null;

        String textoBusqueda = searchField.getText().trim();
        if (!textoBusqueda.isEmpty()) {
            textFilter = RowFilter.regexFilter("(?i)" + textoBusqueda, 1, 2);
        }

        String estadoSeleccionado = (String) statusComboBox.getSelectedItem();
        System.out.println("Valor seleccionado en cmbEstadoToken: [" + estadoSeleccionado + "]");
        if (estadoSeleccionado != null && !estadoSeleccionado.equals("Todos")) {
            String estadoParaFiltrar = estadoSeleccionado.equals("Activos") ? "Activo" : "Inactivo";
            statusFilter = RowFilter.regexFilter("(?i)^" + estadoParaFiltrar + "$", 3);
        }

        // Combinar los filtros
        List<RowFilter<NoEditableTableModel, Object>> filters = new ArrayList<>();
        if (textFilter != null) filters.add(textFilter);
        if (statusFilter != null) filters.add(statusFilter);

        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }
    
    // Método para obtener el ID del cliente seleccionado
     public int getSelectedClientId() {
        int selectedRowInView = targetTable.getSelectedRow();
        if (selectedRowInView >= 0) {
            int modelRow = targetTable.convertRowIndexToModel(selectedRowInView);
            Object idObj = tableModel.getValueAt(modelRow, 0); // Obtener el objeto de la columna 0 (ID)

            if (idObj instanceof Integer) {
                return ((Integer) idObj); // Es un Integer, lo convertimos a int primitivo
            } else if (idObj instanceof Long) {
                return ((Long) idObj).intValue(); // Convertir Long a int
            } else if (idObj instanceof String) {
                try {
                    return Integer.parseInt((String) idObj);
                } catch (NumberFormatException e) {
                    System.err.println("Error: El ID del cliente en la tabla no es un número válido: " + idObj);
                }
            }
        }
        return -1; // No hay fila seleccionada, o el valor de ID no pudo ser convertido a int
    }
    
    // Método para recargar y reaplicar el filtro si es necesario desde fuera
    public void reloadAndFilter() {
        loadClientData();
        applyClientFilter();
    } 
}
