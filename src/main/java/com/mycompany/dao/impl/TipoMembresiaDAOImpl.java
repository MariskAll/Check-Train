/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dao.impl;

/**
 *
 * @author oscar
 */

import com.mycompany.dao.TipoMembresiaDAO;
import com.mycompany.modelo.TipoMembresia;
import com.mycompany.checktrain.conexionDB.ConexionBase;
import java.sql.Connection;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TipoMembresiaDAOImpl implements TipoMembresiaDAO {

    @Override
    public List<TipoMembresia> obtenerTodas() throws SQLException {
        String sql = "SELECT * FROM TIPO_MEMBRESIA";
        List<TipoMembresia> lista = new ArrayList<>();
        try (Connection c = ConexionBase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        }
        return lista;
    }

    @Override
    public TipoMembresia obtenerPorId(int id) throws SQLException {
        String sql = "SELECT * FROM TIPO_MEMBRESIA WHERE id_TipoMembresia = ?";
        try (Connection c = ConexionBase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public TipoMembresia obtenerPorTipo(String tipo) throws SQLException {
        String sql = "SELECT * FROM TIPO_MEMBRESIA WHERE tipo = ?";
        try (Connection c = ConexionBase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tipo);
            System.out.println("DEBUG: Buscando tipo de membresía en DB: '" + tipo + "'"); // Línea de depuración
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public boolean actualizar(TipoMembresia t) throws SQLException {
        String sql =
            "UPDATE TIPO_MEMBRESIA SET duracion = ?, precio = ? " +
            "WHERE id_TipoMembresia = ?";
        try (Connection c = ConexionBase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, t.getDuracion());
            ps.setDouble(2, t.getPrecio());
            ps.setInt(3, t.getIdTipoMembresia());
            return ps.executeUpdate() > 0;
        }
    }
    @Override
public boolean insertar(TipoMembresia t) throws SQLException {
    String sql = "INSERT INTO TIPO_MEMBRESIA(tipo, duracion, precio) VALUES(?,?,?)";
    try (Connection c = ConexionBase.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setString(1, t.getTipo());
        ps.setInt   (2, t.getDuracion());
        ps.setDouble(3, t.getPrecio());
        return ps.executeUpdate() > 0;
    }
}

    private TipoMembresia mapRow(ResultSet rs) throws SQLException {
        TipoMembresia t = new TipoMembresia();
        t.setIdTipoMembresia(rs.getInt("id_TipoMembresia"));
        t.setTipo(rs.getString("tipo"));
        t.setDuracion(rs.getInt("duracion"));
        t.setPrecio(rs.getDouble("precio"));
        return t;
    }
    @Override
    public List<TipoMembresia> listarTodos() throws SQLException {
        List<TipoMembresia> lista = new ArrayList<>();
        String sql =
          "SELECT id_TipoMembresia, tipo, duracion, precio " +
          "FROM TIPO_MEMBRESIA";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TipoMembresia t = new TipoMembresia();
                t.setIdTipoMembresia(rs.getInt("id_TipoMembresia"));
                t.setTipo(rs.getString("tipo"));
                t.setDuracion(rs.getInt("duracion"));
                t.setPrecio(rs.getBigDecimal("precio").doubleValue());
                lista.add(t);
            }
        }
        return lista;
    }

}
