/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dao;

/**
 *
 * @author oscar
 */

import com.mycompany.modelo.TipoMembresia;
import java.sql.SQLException;
import java.util.List;

public interface TipoMembresiaDAO {
    List<TipoMembresia> obtenerTodas() throws SQLException;
    TipoMembresia       obtenerPorId(int id) throws SQLException;
    TipoMembresia       obtenerPorTipo(String tipo) throws SQLException;
    boolean             actualizar(TipoMembresia t) throws SQLException;
    boolean insertar(TipoMembresia t) throws SQLException;
    List<TipoMembresia> listarTodos() throws SQLException;

}
