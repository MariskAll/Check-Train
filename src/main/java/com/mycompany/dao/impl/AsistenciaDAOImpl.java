/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dao.impl;

/**
 *
 * @author oscar
 */
// src/main/java/com/mycompany/dao/impl/AsistenciaDAOImpl.java
import com.mycompany.dao.AsistenciaDAO;
import com.mycompany.modelo.Cliente;
import com.mycompany.checktrain.conexionDB.ConexionBase;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Date;
import java.time.LocalDateTime;
import java.sql.Timestamp;
import java.sql.SQLException;
import java.util.List;

public class AsistenciaDAOImpl implements AsistenciaDAO {
    private final Connection conn;
    public AsistenciaDAOImpl() {
        try {
            this.conn = ConexionBase.getConnection();
        } catch (SQLException ex) {
            throw new RuntimeException("No se pudo obtener conexión para AsistenciaDAO", ex);
        }
    }
    @Override
    public List<Date> obtenerFechasAsistencia(int idCliente, YearMonth mes) throws SQLException {
        String sql = """
            SELECT entry_time
              FROM attendance
             WHERE id_cliente = ?
               AND entry_time BETWEEN ? AND ?
             ORDER BY entry_time
        """;
        // Usa java.sql.Date para valueOf
        Date sqlInicio = java.sql.Date.valueOf(mes.atDay(1));
        Date sqlFin    = java.sql.Date.valueOf(mes.atEndOfMonth());

        List<Date> lista = new ArrayList<>();
        try (Connection c = ConexionBase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            ps.setDate(2, (java.sql.Date) sqlInicio);
            ps.setDate(3, (java.sql.Date) sqlFin);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                // Obtenemos el timestamp y lo convertimos a java.util.Date
                Timestamp ts = rs.getTimestamp("entry_time");
                lista.add(new Date(ts.getTime()));
            }
        }
        return lista;
    }

    @Override
    public List<Cliente> obtenerClientesRango(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = """
            SELECT DISTINCT c.id_cliente, c.nombre, c.apellidoPaterno,
                            c.apellidoMaterno, c.telefonoMovil,
                            c.correoElectronico, c.fechaNacimiento,
                            c.fechaRegistro, c.token,
                            c.estadotoken, c.ciudad, c.calle,
                            c.colonia, c.codigoPostal,
                            c.tipo_membresia,
                            c.contactoEmergencia,
                            c.telefonoEmergencia
              FROM Cliente c
             JOIN attendance a
               ON c.id_cliente = a.id_cliente
             WHERE a.entry_time BETWEEN ? AND ?
             ORDER BY c.nombre, c.apellidoPaterno
        """;

        List<Cliente> lista = new ArrayList<>();
        try (Connection c = ConexionBase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(desde.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(hasta.atTime(23,59,59)));

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cliente cl = new Cliente();
                cl.setIdCliente(rs.getInt("id_cliente"));
                cl.setNombre(rs.getString("nombre"));
                cl.setApellidoPaterno(rs.getString("apellidoPaterno"));
                cl.setApellidoMaterno(rs.getString("apellidoMaterno"));
                cl.setTelefonoMovil(rs.getString("telefonoMovil"));
                cl.setCorreoElectronico(rs.getString("correoElectronico"));
                cl.setFechaNacimiento(rs.getDate("fechaNacimiento"));
                cl.setFechaRegistro(rs.getDate("fechaRegistro"));
                cl.setToken(rs.getString("token"));
                cl.setEstadoToken(rs.getInt("estadotoken"));
                cl.setCiudad(rs.getString("ciudad"));
                cl.setCalle(rs.getString("calle"));
                cl.setColonia(rs.getString("colonia"));
                cl.setCodigoPostal(rs.getString("codigoPostal"));
                cl.setTipoMembresia(rs.getString("tipo_membresia"));
                cl.setContactoEmergencia(rs.getString("contactoEmergencia"));
                cl.setTelefonoEmergencia(rs.getString("telefonoEmergencia"));
                lista.add(cl);
            }
        }
        return lista;
    }
      @Override
    public int registrarAsistencia(int idCliente, LocalDateTime timestamp) throws SQLException {
        String sql = "INSERT INTO attendance (id_cliente, entry_time) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            ps.setTimestamp(2, Timestamp.valueOf(timestamp));
            return ps.executeUpdate();
        }
    }


}
