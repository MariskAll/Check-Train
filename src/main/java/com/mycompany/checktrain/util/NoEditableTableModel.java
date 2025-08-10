/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;
import javax.swing.table.DefaultTableModel;
import java.util.Vector;
/**
 *
 * @author aiman
 */
public class NoEditableTableModel extends DefaultTableModel{
    public NoEditableTableModel() {
        super();
    }

    public NoEditableTableModel(int rowCount, int columnCount) {
        super(rowCount, columnCount);
    }
    
    public NoEditableTableModel(Vector<?> columnNames, int rowCount) {
        super(columnNames, rowCount);
    }

    public NoEditableTableModel(Object[] columnNames, int rowCount) {
        super(columnNames, rowCount);
    }

    public NoEditableTableModel(Vector<? extends Vector> data, Vector<?> columnNames) {
        super(data, columnNames);
    }

    public NoEditableTableModel(Object[][] data, Object[] columnNames) {
        super(data, columnNames);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false; // Deshabilita la edición para todas las celdas
    }
}
