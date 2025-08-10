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
import com.mycompany.dao.UsuarioDAO;
import com.mycompany.modelo.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import com.mycompany.checktrain.util.ContrasenaHasher;

public class UsuarioDAOImpl implements UsuarioDAO {

    @Override
    public boolean validar(Usuario usuario) {
        String sql = "SELECT contrasenaUS, activo FROM usuario_sistema WHERE BINARY nombreUsuarioSistema = ?";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, usuario.getNombreUsuarioSistema());
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hashedPasswordFromDB = rs.getString("contrasenaUS");
                    int estado = rs.getInt("activo"); 
   
                    if (ContrasenaHasher.checkPassword(usuario.getContrasenaUS(), hashedPasswordFromDB)) {
                        // Si la contraseña coincide, también verificamos si está activo
                        return estado == 1;
                    }
                }
                return false; 
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean registrarNuevoUsuario(Usuario usuario) {
        String sql = "INSERT INTO usuario_sistema (nombreUsuarioSistema, contrasenaUS, rol, activo) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBase.getConnection(); // Usar ConexionBase.getConnection()
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, usuario.getNombreUsuarioSistema());
            ps.setString(2, usuario.getContrasenaUS());
            ps.setString(3, usuario.getRol());
            ps.setInt(4, 1); // 1 = activo
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public String obtenerRolPorCredenciales(String nombreUsuario, String contrasenaPlana) {
        // Este método necesita verificar la contraseña hasheada
        String sql = "SELECT rol, contrasenaUS FROM usuario_sistema WHERE BINARY nombreUsuarioSistema = ?";
        try (Connection con = ConexionBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, nombreUsuario);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hashedPasswordFromDB = rs.getString("contrasenaUS");
                    // Compara la contraseña plana con el hash de la BD
                    if (ContrasenaHasher.checkPassword(contrasenaPlana, hashedPasswordFromDB)) {
                        return rs.getString("rol"); 
                    }
                }
                return null; 
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    @Override
     public List<Usuario> obtenerTodosLosUsuarios() {
         List<Usuario> usuarios = new ArrayList<>();
         String sql = "SELECT id_UsuarioSistema, nombreUsuarioSistema, rol, activo FROM usuario_sistema";

         try (Connection con = ConexionBase.getConnection();
              PreparedStatement ps = con.prepareStatement(sql);
              ResultSet rs = ps.executeQuery()) {

             while (rs.next()) {
                 Usuario usuario = new Usuario();
                 usuario.setIdUsuario(rs.getInt("id_UsuarioSistema"));
                 usuario.setNombreUsuarioSistema(rs.getString("nombreUsuarioSistema"));
                 usuario.setRol(rs.getString("rol"));
                 usuario.setActivo(rs.getInt("activo"));
                 usuarios.add(usuario);
             }
         } catch (SQLException e) {
             System.err.println("❌ Error al obtener usuarios: " + e.getMessage());
             JOptionPane.showMessageDialog(null, 
                 "Error al cargar usuarios: " + e.getMessage(),
                 "Error de BD", 
                 JOptionPane.ERROR_MESSAGE);
         }
         return usuarios;
     }


    @Override
    public boolean actualizarEstadoUsuario(int idUsuario, int nuevoEstado) {
        String sql = "UPDATE usuario_sistema SET activo = ? WHERE id_UsuarioSistema = ?";
        try (Connection con = ConexionBase.getConnection(); // Usar ConexionBase.getConnection()
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, nuevoEstado);
            ps.setInt(2, idUsuario);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Usuario obtenerUsuarioPorId(int idUsuario) {
        String sql = "SELECT id_UsuarioSistema, nombreUsuarioSistema, rol, activo FROM usuario_sistema WHERE id_UsuarioSistema = ?";
        try (Connection con = ConexionBase.getConnection(); // Usar ConexionBase.getConnection()
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, idUsuario);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("id_UsuarioSistema"));
                    u.setNombreUsuarioSistema(rs.getString("nombreUsuarioSistema"));
                    u.setRol(rs.getString("rol"));
                    u.setActivo(rs.getInt("activo"));
                    return u;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String validarEstadoUsuario(String nombreUsuario, String contrasenaPlana) {
       // Este método también necesita verificar la contraseña hasheada
       String sql = "SELECT activo, contrasenaUS FROM usuario_sistema WHERE BINARY nombreUsuarioSistema = ?";
    try (Connection con = ConexionBase.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        
        ps.setString(1, nombreUsuario);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String hashedPasswordFromDB = rs.getString("contrasenaUS");
                int estado = rs.getInt("activo");
                
                // Compara la contraseña plana con el hash de la BD
                if (ContrasenaHasher.checkPassword(contrasenaPlana, hashedPasswordFromDB)) {
                    return estado == 1 ? "valido" : "inactivo";
                } else {
                    return "incorrecto"; 
                }
            }
            return "incorrecto";
        }
    } catch (SQLException e) {
        System.err.println("Error en validarEstadoUsuario: " + e.getMessage());
        return "error: " + e.getMessage();
        }
    }
    
    public int contarGerentesActivos() {
    String sql = "SELECT COUNT(*) FROM usuario_sistema WHERE rol = 'Gerente' AND activo = 1";
    try (Connection con = ConexionBase.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
            return rs.getInt(1);
        }
    } catch (SQLException e) {
        System.err.println("Error al contar gerentes activos: " + e.getMessage());
    }
    return 0;
}
    @Override
public boolean actualizarNombreYContrasena(int idUsuario, String nuevoNombre, String nuevaContrasenaHasheada) {
    String sql = "UPDATE usuario_sistema SET contrasenaUS = ? WHERE id_UsuarioSistema = ?";
    try (Connection con = ConexionBase.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, nuevaContrasenaHasheada); 
        ps.setInt(2, idUsuario);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        System.err.println("❌ Error al actualizar contraseña: " + e.getMessage());
        return false;
    }
}
  
    
}