/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.dao;

/**
 *
 * @author oscar
 */
// src/main/java/com/mycompany/dao/AsistenciaDAO.java
import com.mycompany.modelo.Cliente;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Date;
import java.time.LocalDateTime;
import java.util.List;

public interface AsistenciaDAO {
    List<Date> obtenerFechasAsistencia(int idCliente, YearMonth mes)
        throws SQLException;
    List<Cliente> obtenerClientesRango(LocalDate desde, LocalDate hasta)
        throws SQLException;
    int registrarAsistencia(int idCliente, LocalDateTime timestamp) throws SQLException;
}
