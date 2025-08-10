/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;
import com.mycompany.checktrain.conexionDB.ConexionBase;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;
/**
 *
 * @author oscar
 */
public class QueryExecutor {
    public static boolean ejecutar(String query) {
        try (Connection con = ConexionBase.getConnection();
             Statement stmt = con.createStatement()) {
            stmt.executeUpdate(query);
            System.out.println("✅ Consulta ejecutada con éxito");
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error ejecutando consulta: " + e.getMessage());
            return false;
        }
    }

    
}
