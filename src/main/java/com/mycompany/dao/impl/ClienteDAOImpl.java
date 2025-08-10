/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dao.impl;

/**
 *
 * @author oscar
 */
import com.mycompany.checktrain.conexionDB.ConexionBase;
import com.mycompany.dao.ClienteDAO;
import com.mycompany.modelo.Cliente;
import java.time.LocalDate;
import java.sql.*;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {
    

    @Override
    public boolean registrarCliente(Cliente cliente) {
        String sql = "INSERT INTO Cliente "
                   + "(nombre, apellidoPaterno, apellidoMaterno, telefonoMovil, "
                   + "correoElectronico, fechaNacimiento, fechaRegistro, ciudad, calle, "
                   + "colonia, codigoPostal, token, estadotoken, tipo_membresia, "
                   + "contactoEmergencia, telefonoEmergencia) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Datos básicos
            ps.setString(1,  cliente.getNombre());
            ps.setString(2,  cliente.getApellidoPaterno());
            ps.setString(3,  cliente.getApellidoMaterno());
            ps.setString(4,  cliente.getTelefonoMovil());
            ps.setString(5,  cliente.getCorreoElectronico());

            // Fechas
            ps.setDate(6, Date.valueOf(
                    cliente.getFechaNacimiento()
                           .toInstant()
                           .atZone(ZoneId.systemDefault())
                           .toLocalDate()));
            ps.setDate(7, Date.valueOf(
                    cliente.getFechaRegistro()
                           .toInstant()
                           .atZone(ZoneId.systemDefault())
                           .toLocalDate()));

            // Dirección y token
            ps.setString(8,  cliente.getCiudad());
            ps.setString(9,  cliente.getCalle());
            ps.setString(10, cliente.getColonia());
            ps.setString(11, cliente.getCodigoPostal());
            ps.setString(12, cliente.getToken());
            ps.setInt(13,    cliente.getEstadoToken());
            ps.setString(14, cliente.getTipoMembresia());

            // Campos de emergencia
            ps.setString(15, cliente.getContactoEmergencia());
            ps.setString(16, cliente.getTelefonoEmergencia());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                return false;
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    cliente.setIdCliente(rs.getInt(1));
                }
            }
            return true;

        } catch (SQLException ex) {
            System.err.println("Error al registrar cliente: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean tokenExiste(String token) {
        String sql = "SELECT COUNT(*) FROM Cliente WHERE token = ?";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar token: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean existeCorreo(String correo) {
        String sql = "SELECT COUNT(*) FROM Cliente WHERE correoElectronico = ?";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar correo existente: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean existeCorreoExcepto(String correo, int idCliente) {
        if (correo == null || correo.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM Cliente WHERE correoElectronico = ? AND id_cliente != ?";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo.trim().toLowerCase());
            ps.setInt(2, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar correo (excepto): " + e.getMessage());
            return true;
        }
    }

    @Override
    public boolean existeTelefono(String telefono) {
        String sql = "SELECT COUNT(*) FROM Cliente WHERE telefonoMovil = ?";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, telefono);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar teléfono existente: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean existeTelefonoExcepto(String telefono, int idCliente) {
        if (telefono == null || telefono.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM Cliente WHERE telefonoMovil = ? AND id_cliente != ?";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, telefono.trim());
            ps.setInt(2, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar teléfono (excepto): " + e.getMessage());
            return true;
        }
    }

    @Override
    public List<Cliente> obtenerTodosLosClientes() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id_cliente, nombre, apellidoPaterno, apellidoMaterno, "
                   + "telefonoMovil, correoElectronico, fechaNacimiento, fechaRegistro, "
                   + "token, estadotoken, ciudad, calle, colonia, codigoPostal, "
                   + "tipo_membresia, contactoEmergencia, telefonoEmergencia "
                   + "FROM cliente";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente c = mapRow(rs);
                clientes.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todos los clientes: " + e.getMessage());
        }
        return clientes;
    }

    @Override
    public boolean actualizarCliente(Cliente cliente) {
        String sql = "UPDATE Cliente SET "
                   + "telefonoMovil = ?, correoElectronico = ?, "
                   + "ciudad = ?, calle = ?, colonia = ?, codigoPostal = ?, "
                   + "estadotoken = ?, tipo_membresia = ?, "
                   + "contactoEmergencia = ?, telefonoEmergencia = ? "
                   + "WHERE id_cliente = ?";

        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int i = 1;

            ps.setString(i++, cliente.getTelefonoMovil());
            ps.setString(i++, cliente.getCorreoElectronico());

            ps.setString(i++, cliente.getCiudad());
            ps.setString(i++, cliente.getCalle());
            ps.setString(i++, cliente.getColonia());
            ps.setString(i++, cliente.getCodigoPostal());
            ps.setInt(i++,    cliente.getEstadoToken());
            ps.setString(i++, cliente.getTipoMembresia());

            // Emergencia
            ps.setString(i++, cliente.getContactoEmergencia());
            ps.setString(i++, cliente.getTelefonoEmergencia());

            ps.setInt(i, cliente.getIdCliente());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            System.err.println("Error al actualizar cliente: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public Cliente obtenerClientePorId(int idCliente) {
        String sql = "SELECT id_cliente, nombre, apellidoPaterno, apellidoMaterno, "
                   + "telefonoMovil, correoElectronico, fechaNacimiento, fechaRegistro, "
                   + "token, estadotoken, ciudad, calle, colonia, codigoPostal, "
                   + "tipo_membresia, contactoEmergencia, telefonoEmergencia "
                   + "FROM Cliente WHERE id_cliente = ?";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener cliente por ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Cliente obtenerPorId(int idCliente) throws SQLException {
        String sql = "SELECT * FROM Cliente WHERE id_cliente = ?";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Cliente> buscarClientesPorNombre(String nombre) throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id_cliente, nombre, apellidoPaterno, apellidoMaterno, "
                   + "telefonoMovil, correoElectronico, fechaNacimiento, fechaRegistro, "
                   + "token, estadotoken, ciudad, calle, colonia, codigoPostal, "
                   + "tipo_membresia, contactoEmergencia, telefonoEmergencia "
                   + "FROM Cliente "
                   + "WHERE UPPER(nombre) LIKE ? "
                   + "   OR UPPER(apellidoPaterno) LIKE ? "
                   + "   OR UPPER(apellidoMaterno) LIKE ? "
                   + "ORDER BY nombre";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String pattern = "%" + nombre.trim().toUpperCase() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clientes.add(mapRow(rs));
                }
            }
        }
        return clientes;
    }

    @Override
    public Cliente obtenerClientePorTelefono(String telefono) throws SQLException {
        String sql = "SELECT * FROM Cliente WHERE telefonoMovil = ?";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, telefono);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Cliente findByToken(String token) throws SQLException {
        String sql = "SELECT * FROM Cliente WHERE token = ?";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public int obtenerUltimoNumeroToken(int year) throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING_INDEX(token, ' ', 1) AS UNSIGNED)) "
                   + "FROM Cliente WHERE token LIKE ?";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "% " + year);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    /**
     * Mapea un ResultSet a un Cliente, incluyendo datos de emergencia.
     */
    private Cliente mapRow(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setNombre(rs.getString("nombre"));
        c.setApellidoPaterno(rs.getString("apellidoPaterno"));
        c.setApellidoMaterno(rs.getString("apellidoMaterno"));
        c.setTelefonoMovil(rs.getString("telefonoMovil"));
        c.setCorreoElectronico(rs.getString("correoElectronico"));

        Date fn = rs.getDate("fechaNacimiento");
        if (fn != null) {
            c.setFechaNacimiento(fn);
        }
        Timestamp fr = rs.getTimestamp("fechaRegistro");
        if (fr != null) {
            c.setFechaRegistro(fr);
        }

        c.setToken(rs.getString("token"));
        c.setEstadoToken(rs.getInt("estadotoken"));
        c.setCiudad(rs.getString("ciudad"));
        c.setCalle(rs.getString("calle"));
        c.setColonia(rs.getString("colonia"));
        c.setCodigoPostal(rs.getString("codigoPostal"));
        c.setTipoMembresia(rs.getString("tipo_membresia"));

        // Emergencia
        c.setContactoEmergencia(rs.getString("contactoEmergencia"));
        c.setTelefonoEmergencia(rs.getString("telefonoEmergencia"));

        return c;
    }
    @Override
public java.sql.Date obtenerFechaFinActivaPorToken(String token) throws SQLException {
    String sql = """
        SELECT m.fechaFin
          FROM MEMBRESIA m
          JOIN CLIENTE c
            ON m.id_cliente = c.id_cliente
         WHERE c.token  = ?
           AND m.activa = 1
        """;

    try (Connection conn = ConexionBase.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, token);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDate("fechaFin");
            }
        }
    }
    return null;
}
public void actualizarEstadosPorFecha() throws SQLException {
    String sql = """
        UPDATE cliente c
        JOIN membresia m ON c.id_cliente = m.id_cliente
        SET c.estadotoken = 0, m.activa = false
        WHERE m.fechaFin < CURDATE() AND m.activa = true
    """;

    try (Connection conn = ConexionBase.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.executeUpdate();
    }
}

public LocalDate estimarFechaInicioPorToken(String token) throws SQLException {
    String sql = """
        SELECT m.fechaFin,
               DATEDIFF(m.fechaFin, m.fechaInicio) AS duracion
          FROM MEMBRESIA m
          JOIN CLIENTE c
            ON m.id_cliente = c.id_cliente
         WHERE c.token  = ?
           AND m.activa = 1
        """;

    try (Connection conn = ConexionBase.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, token);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                Date fechaFinSql = rs.getDate("fechaFin");
                int duracion = rs.getInt("duracion");

                if (fechaFinSql != null) {
                    LocalDate fin = fechaFinSql.toLocalDate();
                    return fin.minusDays(duracion);
                }
            }
        }
    }
    return null;
}

} 