/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;
import org.mindrot.jbcrypt.BCrypt;
/**
 *
 * @author cmart
 */
public class ContrasenaHasher {
    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    /**
     * @param plainPassword La contraseña en texto plano introducida por el usuario (ej. en el login).
     * @param hashedPassword El hash de la contraseña almacenado en la base de datos.
     * @return true si la contraseña en texto plano coincide con el hash, false en caso contrario.
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
    
}
