/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.servicio;

/**
 *
 * @author oscar
 */
import com.mycompany.dao.impl.ClienteDAOImpl;
import com.mycompany.checktrain.RCTokenGenerado;
import com.mycompany.checktrain.RegistrarCliente;
import com.mycompany.dao.ClienteDAO;
import com.mycompany.modelo.Cliente;
import com.mycompany.checktrain.util.GeneradorToken;
import com.mycompany.checktrain.dto.ClienteFormDTO;
import javax.swing.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Servicio encargado de validar y registrar cliente desde la interfaz
 * @author oscar
 */
public class RegistroClienteService {
    private final static ClienteDAO clienteDAO = new ClienteDAOImpl();
    public static void registrar(RegistrarCliente ventana) {
        ClienteFormDTO datos = ventana.getDatosFormulario();

        if (datos == null) {
            JOptionPane.showMessageDialog(ventana, "⚠️ Datos inválidos o incompletos.");
            return;
        }

        try {
            Date fechaNacimiento = new SimpleDateFormat("dd/MM/yyyy").parse(new SimpleDateFormat("dd/MM/yyyy").format(datos.nacimiento));
            Date fechaRegistro = new Date(); // fecha actual
            String token = GeneradorToken.generarTokenSeguro();

            // Construcción limpia del objeto Cliente
            Cliente cliente = new Cliente();
            cliente.setNombre(datos.nombre);
            cliente.setApellidoPaterno(datos.apPaterno);
            cliente.setApellidoMaterno(datos.apMaterno);
            cliente.setTelefonoMovil(datos.telefono);
            cliente.setCorreoElectronico(datos.correo);
            cliente.setFechaNacimiento(fechaNacimiento);
            cliente.setFechaRegistro(fechaRegistro);
            cliente.setCiudad(datos.ciudad);
            cliente.setCalle(datos.calle);
            cliente.setColonia(datos.colonia);
            cliente.setCodigoPostal(datos.codigoPostal);
            cliente.setToken(token);
            cliente.setEstadoToken(0); // Estado activo
            cliente.setTipoMembresia(datos.tipoMembresia); 
            
            boolean registrado = clienteDAO.registrarCliente(cliente);

            if (registrado) {
    JOptionPane.showMessageDialog(ventana, "✅ Cliente registrado exitosamente.");
    ventana.limpiarCampos();

    // Abrir RCTokenGenerado pasando el token
    RCTokenGenerado tokenWindow = new RCTokenGenerado(cliente.getToken(), cliente);
    tokenWindow.setLocationRelativeTo(ventana);
    tokenWindow.setVisible(true);

    // Cerrar la ventana de registrar cliente
    ventana.dispose();
} else {
    JOptionPane.showMessageDialog(ventana, "❌ Error al registrar cliente.");
}

        } catch (Exception e) {
            JOptionPane.showMessageDialog(ventana, "⚠️ Error al procesar los datos: " + e.getMessage());
            e.printStackTrace();
        }
    }
     /**
     * Verifica si ya existe un cliente con el correo electrónico dado.
     * Esta es una consulta de negocio, no una validación de formato.
     * @param correo El correo electrónico a verificar.
     * @return true si el correo ya existe, false en caso contrario.
     */
    public static boolean existeClienteConCorreo(String correo) {
        return clienteDAO.existeCorreo(correo); // Delega la consulta al DAO
    }
}
