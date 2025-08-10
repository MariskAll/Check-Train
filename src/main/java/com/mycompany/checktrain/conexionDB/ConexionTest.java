/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.conexionDB;

import java.sql.Connection;

public class ConexionTest {
    public static void main(String[] args) {
        Connection con = null;
        try {
            con = ConexionBase.getConnection();
            if (con != null) {
                System.out.println("✅ ¡Conexión exitosa con la base de datos!");
            }
        } catch (Exception e) {
            System.err.println("❌ Error al conectar: " + e.getMessage());
        } finally {
            try {
                if (con != null) con.close();
            } catch (Exception e) {
                System.err.println("⚠️ No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}