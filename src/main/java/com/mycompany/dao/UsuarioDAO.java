/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.dao;

/**
 *
 * @author oscar
 */

import com.mycompany.modelo.Usuario;
import java.util.List;

public interface UsuarioDAO {
    boolean validar(Usuario usuario);
    boolean registrarNuevoUsuario(Usuario usuario);
    String obtenerRolPorCredenciales(String nombreUsuario, String contrasena);
    List<Usuario> obtenerTodosLosUsuarios(); // Para cargar todos los usuarios
    boolean actualizarEstadoUsuario(int idUsuario, int nuevoEstado); // Para activar/desactivar
    Usuario obtenerUsuarioPorId(int idUsuario);
    public boolean actualizarNombreYContrasena(int idUsuario,String nuevoNombre, String nuevaContrasena);
    int contarGerentesActivos();

}
