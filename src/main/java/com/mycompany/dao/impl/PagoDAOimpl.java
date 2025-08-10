/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dao.impl;
import com.mycompany.dao.PagoDAO;
import com.mycompany.modelo.Pago;
import com.mycompany.checktrain.conexionDB.ConexionBase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author aiman
 */
public class PagoDAOimpl implements PagoDAO {
    @Override
    public boolean insertar(Pago pago) throws SQLException {
        String sql = "INSERT INTO PAGO (id_membresia, monto, confirmado, fecha_pago) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionBase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pago.getIdMembresia());
            ps.setDouble(2, pago.getMonto());
            ps.setBoolean(3, pago.isConfirmado());
            ps.setObject(4, pago.getFechaPago());
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }

    @Override
    public boolean actualizar(Pago pago) throws SQLException {
        String sql = "UPDATE PAGO SET id_membresia = ?, monto = ?, confirmado = ?, fecha_pago = ? WHERE id_pago = ?";
        try (Connection conn = ConexionBase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pago.getIdMembresia());
            ps.setDouble(2, pago.getMonto());
            ps.setBoolean(3, pago.isConfirmado());
            ps.setObject(4, pago.getFechaPago());
            ps.setInt(5, pago.getIdPago());
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }

    @Override
    public boolean eliminar(int idPago) throws SQLException {
        String sql = "DELETE FROM PAGO WHERE id_pago = ?";
        try (Connection conn = ConexionBase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPago);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }

    @Override
    public Pago obtenerPorId(int idPago) throws SQLException {
        String sql = "SELECT * FROM PAGO WHERE id_pago = ?";
        try (Connection conn = ConexionBase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPago);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearPagoDesdeResultSet(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Pago> obtenerTodos() throws SQLException {
        List<Pago> pagos = new ArrayList<>();
        String sql = "SELECT * FROM PAGO";
        try (Connection conn = ConexionBase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pagos.add(crearPagoDesdeResultSet(rs));
            }
        }
        return pagos;
    }

    @Override
    public List<Pago> obtenerPagosPorMembresia(int idMembresia) throws SQLException {
        List<Pago> pagos = new ArrayList<>();
        String sql = "SELECT * FROM PAGO WHERE id_membresia = ? ORDER BY fecha_pago DESC";
        try (Connection conn = ConexionBase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMembresia);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pagos.add(crearPagoDesdeResultSet(rs));
                }
            }
        }
        return pagos;
    }

    private Pago crearPagoDesdeResultSet(ResultSet rs) throws SQLException {
        Pago pago = new Pago();
        pago.setIdPago(rs.getInt("id_pago"));
        pago.setIdMembresia(rs.getInt("id_membresia"));
        pago.setMonto(rs.getDouble("monto"));
        pago.setConfirmado(rs.getBoolean("confirmado"));
        pago.setFechaPago(rs.getObject("fecha_pago", LocalDate.class));
        return pago;
    }
    @Override
public int getNumeroPagosPorCliente(int idCliente) throws SQLException {
    String sql = """
        SELECT COUNT(*)
        FROM PAGO p
        INNER JOIN MEMBRESIA m
            ON p.id_Membresia = m.id_Membresia
        WHERE m.id_Cliente = ?
    """;

    try (Connection conn = ConexionBase.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, idCliente);
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}

}
