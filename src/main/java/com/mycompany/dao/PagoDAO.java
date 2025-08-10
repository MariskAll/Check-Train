/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.dao;
import com.mycompany.modelo.Pago;
import java.sql.SQLException;
import java.util.List;
/**
 *
 * @author aiman
 */
public interface PagoDAO {
    boolean insertar(Pago pago) throws SQLException;
    boolean actualizar(Pago pago) throws SQLException;
    boolean eliminar(int idPago) throws SQLException;
    Pago obtenerPorId(int idPago) throws SQLException;
    List<Pago> obtenerTodos() throws SQLException;
    List<Pago> obtenerPagosPorMembresia(int idMembresia) throws SQLException;
    int getNumeroPagosPorCliente(int idCliente) throws SQLException;

    
}
