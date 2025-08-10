/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.dao;

/**
 *
 * @author oscar
 */
import com.mycompany.modelo.Cliente;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.sql.Date; 

public interface ClienteDAO {
    boolean registrarCliente(Cliente cliente);
    boolean tokenExiste(String token);
    boolean existeCorreo(String correo);
    boolean existeCorreoExcepto(String correo, int idCliente);
    boolean existeTelefono(String telefono);
    boolean existeTelefonoExcepto(String telefono, int idCliente); // 🔧 Añadir esto
    List<Cliente> obtenerTodosLosClientes();
    boolean actualizarCliente(Cliente cliente);
    Cliente obtenerClientePorId(int idCliente)throws SQLException;
    List<Cliente> buscarClientesPorNombre(String nombre) throws SQLException;
    Cliente obtenerClientePorTelefono(String telefono) throws SQLException;
    Cliente obtenerPorId(int idCliente) throws SQLException;
    Cliente findByToken(String token) throws SQLException;
    int obtenerUltimoNumeroToken(int year) throws SQLException;
    Date obtenerFechaFinActivaPorToken(String token) throws SQLException;
    void actualizarEstadosPorFecha() throws SQLException;
    public LocalDate estimarFechaInicioPorToken(String token) throws SQLException;
}