/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dao.impl;
import com.mycompany.dao.MembresiaDAO;
import com.mycompany.modelo.Membresia;
import com.mycompany.checktrain.conexionDB.ConexionBase; 
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author aiman
 */
public class MembresiaDAOImpl implements MembresiaDAO {

    @Override
    public boolean insertar(Membresia membresia) throws SQLException {
        // Asegúrate de que 'activa' esté incluida en el INSERT
        String sql = "INSERT INTO MEMBRESIA (id_cliente, id_Tipomembresia, fechaInicio, fechaFin, activa) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) { // Para obtener el ID generado
            ps.setInt(1, membresia.getIdCliente());
            ps.setInt(2, membresia.getIdTipoMembresia());
            ps.setObject(3, membresia.getFechaInicio());
            ps.setObject(4, membresia.getFechaFin());
            ps.setBoolean(5, membresia.isActiva()); // <--- Añadir esto

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                // Obtener el ID auto-generado y asignarlo al objeto Membresia
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        membresia.setIdMembresia(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean actualizar(Membresia membresia) throws SQLException {
        // Asegúrate de que 'activa' esté incluida en el UPDATE si es necesario
        String sql = "UPDATE MEMBRESIA SET id_cliente = ?, id_TipoMembresia = ?, fechaInicio = ?, fechaFin = ?, activa = ? WHERE id_Membresia = ?";
        try (Connection conn = ConexionBase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, membresia.getIdCliente());
            ps.setInt(2, membresia.getIdTipoMembresia());
            ps.setObject(3, membresia.getFechaInicio());
            ps.setObject(4, membresia.getFechaFin());
            ps.setBoolean(5, membresia.isActiva()); // <--- Añadir esto
            ps.setInt(6, membresia.getIdMembresia());
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }

    @Override
    public boolean eliminar(int idMembresia) throws SQLException {
        String sql = "DELETE FROM MEMBRESIA WHERE id_Membresia = ?";
        try (Connection conn = ConexionBase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMembresia);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }

    @Override
    public Membresia obtenerPorId(int idMembresia) throws SQLException {
        String sql = "SELECT * FROM MEMBRESIA WHERE id_Membresia = ?";
        try (Connection conn = ConexionBase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMembresia);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMembresia(rs);
                }
            }
        }
        return null;
    }

    @Override
public Membresia obtenerMembresiaActivaPorCliente(int idCliente) throws SQLException {
    Membresia membresia = null;
    String sql = "SELECT * FROM MEMBRESIA WHERE id_cliente = ? AND activa = TRUE ORDER BY fechaInicio DESC LIMIT 1";
    try (Connection conn = ConexionBase.getConnection(); // Asegúrate que 'ConexionBase' sea la forma correcta de obtener tu conexión
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, idCliente);
        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                membresia = mapResultSetToMembresia(rs); // Reutiliza tu método que mapea ResultSet a Membresia
            }
        }
    }
    return membresia;
}
    
    @Override
    public Membresia obtenerMembresiaPorClienteId(int idCliente) throws SQLException {
        // Obtiene CUALQUIER membresía asociada a un cliente, útil para verificar si tiene alguna
        String sql = "SELECT * FROM MEMBRESIA WHERE id_cliente = ? ORDER BY fechaFin DESC LIMIT 1";
        try (Connection conn = ConexionBase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMembresia(rs);
                }
            }
        }
        return null;
    }

    // Método para mapear ResultSet a objeto Membresia
    private Membresia mapResultSetToMembresia(ResultSet rs) throws SQLException {
        Membresia membresia = new Membresia();
        membresia.setIdMembresia(rs.getInt("id_Membresia"));
        membresia.setIdCliente(rs.getInt("id_cliente"));
        membresia.setIdTipoMembresia(rs.getInt("id_TipoMembresia"));
        membresia.setFechaInicio(rs.getObject("fechaInicio", LocalDate.class));
        membresia.setFechaFin(rs.getObject("fechaFin", LocalDate.class));
        membresia.setActiva(rs.getBoolean("activa")); // <--- Asegúrate de leer la columna 'activa'
        return membresia;
    }

    @Override
    public List<Membresia> obtenerTodas() throws SQLException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public List<Membresia> obtenerMembresiasPorCliente(int idCliente) throws SQLException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    /** Desactiva la membresía activa actual de un cliente */
public void desactivarMembresiaActiva(int idCliente) throws SQLException {
    String sql = 
      "UPDATE MEMBRESIA " +
      "SET activa = FALSE " +
      "WHERE id_cliente = ? AND activa = TRUE";
    try (Connection conn = ConexionBase.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, idCliente);
        ps.executeUpdate();
    }
}

@Override
public List<Membresia> obtenerMembresiasActivas() throws SQLException {
    List<Membresia> membresias = new ArrayList<>();
    String sql = "SELECT * FROM Membresia WHERE activa = 1"; 
    try (PreparedStatement ps = ConexionBase.getConnection().prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            membresias.add(mapResultSetToMembresia(rs)); 
        }
    }
    return membresias;
}

}