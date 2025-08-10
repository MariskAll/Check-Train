/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.dao;
import com.mycompany.modelo.Membresia; // Ajusta el paquete
import java.sql.SQLException;
import java.util.List;
/**
 *
 * @author aiman
 */
public interface MembresiaDAO {
   boolean insertar(Membresia membresia) throws SQLException;
    boolean actualizar(Membresia membresia) throws SQLException;
    boolean eliminar(int idMembresia) throws SQLException;
    Membresia obtenerPorId(int idMembresia) throws SQLException;
    List<Membresia> obtenerTodas() throws SQLException;
    Membresia obtenerMembresiaActivaPorCliente(int idCliente) throws SQLException;
    List<Membresia> obtenerMembresiasPorCliente(int idCliente) throws SQLException;
    Membresia obtenerMembresiaPorClienteId(int idCliente) throws SQLException;
    List<Membresia> obtenerMembresiasActivas() throws SQLException;
}
