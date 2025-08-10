/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;
 import com.mycompany.checktrain.util.ContrasenaHasher;
/**
 *
 * @author cmart
 */
public class GeneradorHashTemporal {
    
        public static void main(String[] args) {
            // Define la contraseña que quieres usar para tu nuevo gerente
            String contrasenaPlana = "cristina123"; // CAMBIAR
    
            // Genera el hash de la contraseña
            String hashedPassword = ContrasenaHasher.hashPassword(contrasenaPlana);
    
            System.out.println("Contraseña Plana: " + contrasenaPlana);
            System.out.println("Hash Generado: " + hashedPassword);
            System.out.println("\nCopia este 'Hash Generado' para insertarlo en la base de datos.");
        }
}
