/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 * Genera tokens únicos para clientes, validando que no existan previamente en la base de datos.
 * Ejemplo de token: "4821-2025"
 * Longitud máxima: 10 caracteres (según la estructura de la BD)
 * 
 * @author oscar
 */
// src/main/java/com/mycompany/checktrain/util/GeneradorToken.java
package com.mycompany.checktrain.util;

import com.mycompany.dao.ClienteDAO;
import com.mycompany.dao.impl.ClienteDAOImpl;
import java.time.Year;
import java.sql.SQLException;          // <— Import necesario
import java.util.concurrent.ThreadLocalRandom;

/**
 * Genera tokens únicos para clientes en formato incremental "00001 2025".
 */
public class GeneradorToken {

    /**
     * Alias para retrocompatibilidad: captura errores de BD internamente.
     * @return token secuencial de 5 dígitos + espacio + año
     */
    public static String generarTokenSeguro() {
        try {
            return generarTokenIncremental();
        } catch (SQLException ex) {
            throw new RuntimeException("Error al generar token seguro", ex);
        }
    }

    /**
     * Generación incremental de tokens: lee el último número del año y suma 1.
     * @throws SQLException en caso de error al consultar la base de datos
     */
    public static String generarTokenIncremental() throws SQLException {
        int year = Year.now().getValue();
        ClienteDAO dao = new ClienteDAOImpl();
        int ultimo = dao.obtenerUltimoNumeroToken(year);
        String numStr = String.format("%05d", ultimo + 1);
        return numStr + " " + year;  // p. ej. "00042 2025"
    }
}