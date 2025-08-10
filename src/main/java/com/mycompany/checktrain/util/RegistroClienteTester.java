/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;

/**
 *
 * @author oscar
 */
import com.mycompany.dao.ClienteDAO;
import com.mycompany.dao.impl.ClienteDAOImpl;
import com.mycompany.modelo.Cliente;

/**
 * Prueba de registro de cliente con token generado dinámicamente
 * @author oscar
 */
public class RegistroClienteTester {

    public static void main(String[] args) {
        Cliente cliente = new Cliente();

        // 🧠 Datos simulados del cliente
        cliente.setNombre("Andrea");
        cliente.setApellidoPaterno("Ramírez");
        cliente.setApellidoMaterno("Santos");
        cliente.setTelefonoMovil("5567891234");
        cliente.setCorreoElectronico("andrea.ramirez@example.com");
        cliente.setFechaNacimiento(new java.util.Date(95, 10, 28)); // 28/11/1995
        cliente.setFechaRegistro(new java.util.Date()); // Fecha actual
        cliente.setToken(GeneradorToken.generarTokenSeguro()); // 🆔 token único
        cliente.setEstadoToken(1); // activo
        cliente.setCiudad("Querétaro");
        cliente.setCalle("Av. Universidad");
        cliente.setColonia("Centro");
        cliente.setCodigoPostal("76000");

        // 🔗 Invoca DAO para guardar cliente
        ClienteDAO dao = new ClienteDAOImpl();
        boolean exito = dao.registrarCliente(cliente);

        // 🟢 Resultado en consola
        if (exito) {
            System.out.println("✔️ Registro exitoso del cliente:");
            System.out.println("🆔 Token generado: " + cliente.getToken());
            System.out.println("👤 Nombre: " + cliente.getNombre() + " " + cliente.getApellidoPaterno());
            System.out.println("📧 Correo: " + cliente.getCorreoElectronico());
        } else {
            System.out.println("❌ Registro fallido.");
        }
    }
}