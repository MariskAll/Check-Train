/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.awt.Component;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import com.mycompany.checktrain.dto.ClienteFormDTO;
import com.mycompany.checktrain.servicio.RegistroClienteService;
import java.util.Calendar;
import com.toedter.calendar.JDateChooser;
import javax.swing.JOptionPane;
import javax.swing.JFrame;
import com.mycompany.dao.ClienteDAO;
import com.mycompany.dao.impl.ClienteDAOImpl;
import com.mycompany.modelo.Cliente;

/**
 * Validaciones generales para el formulario de cliente
 */
public class ValidacionGeneral {

    // Campos vacíos
    public static boolean estaVacio(String campo) {
        return campo == null || campo.trim().isEmpty();
    }

    public static boolean validarCamposObligatorios(String... campos) {
        for (String campo : campos) {
            if (estaVacio(campo)) return false;
        }
        return true;
    }

    /**
     * MODIFICACIÓN: se agregaron dto.contactoEmergencia y dto.telefonoEmergencia
     * a la validación de campos obligatorios, y validaciones específicas
     * para los nuevos campos de emergencia.
     */
    public static String validarCliente(ClienteFormDTO dto) {
        // Validar campos obligatorios
        if (!validarCamposObligatorios(
            dto.nombre,
            dto.apPaterno,
            dto.apMaterno,
            dto.telefono,
            dto.correo,
            dto.ciudad,
            dto.calle,
            dto.colonia,
            dto.codigoPostal,
            // AGREGADO: campos de emergencia
            dto.contactoEmergencia,
            dto.telefonoEmergencia
        )) {
            return "❌ Todos los campos son obligatorios.";
        }

        // Validar campos específicos
        if (!contieneSoloLetrasConAcentos(dto.nombre)) {
            return "⚠️ El nombre solo debe contener letras y espacios.";
        }
        if (!contieneSoloLetrasConAcentos(dto.apPaterno)) {
            return "⚠️ El Apellido Paterno solo debe contener letras y espacios.";
        }
        if (!contieneSoloLetrasConAcentos(dto.apMaterno)) {
            return "⚠️ El Apellido Materno solo debe contener letras y espacios.";
        }
        if (!esTelefonoValido(dto.telefono)) {
            return "⚠️ El teléfono debe tener exactamente 10 dígitos.";
        }

        String mensajeErrorCorreo = obtenerMensajeErrorCorreo(dto.correo);
        if (mensajeErrorCorreo != null) {
            return mensajeErrorCorreo;
        }

        // VALIDACIONES AGREGADAS PARA CONTACTO DE EMERGENCIA
        if (!contieneSoloLetrasConAcentos(dto.contactoEmergencia)) {
            return "⚠️ El nombre de contacto de emergencia solo debe contener letras y espacios.";
        }
        if (!esTelefonoValido(dto.telefonoEmergencia)) {
            return "⚠️ El teléfono de emergencia debe tener exactamente 10 dígitos.";
        }

        // Validar fecha de nacimiento
        String errorFecha = validarFechaNacimiento(dto.nacimiento, 15, 70);
        if (errorFecha != null) return errorFecha;

        // Validar dirección
        if (!esDireccionValida(dto.ciudad)) {
            return "⚠️ La ciudad contiene caracteres inválidos.";
        }
        if (!esDireccionValida(dto.calle)) {
            return "⚠️ La calle contiene caracteres inválidos.";
        }
        if (!esDireccionValida(dto.colonia)) {
            return "⚠️ La colonia contiene caracteres inválidos.";
        }
        if (!esCodigoPostalValido(dto.codigoPostal)) {
            return "⚠️ El código postal debe ser numérico y tener 5 dígitos.";
        }

        // Validación de existencia de correo
        if (RegistroClienteService.existeClienteConCorreo(dto.correo)) {
            return "❌ Ya existe un cliente registrado con este correo electrónico.";
        }

        return null; // ✅ Datos validados correctamente
    }

    // ────────────────────────────────────────────────────────────────────────

    public static boolean esNombreCompleto(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) return false;
        String[] partes = nombre.trim().split(" ");
        return partes.length >= 2 && contieneSoloLetrasConAcentos(nombre);
    }

    // 🟨 Longitudes
    public static boolean tieneLongitudMinima(String campo, int min) {
        return campo != null && campo.trim().length() >= min;
    }

    public static boolean tieneLongitudMaxima(String campo, int max) {
        return campo != null && campo.trim().length() <= max;
    }

    public static String limpiarEspacios(String campo) {
        return campo == null ? "" : campo.trim();
    }

    // 🟥 Texto permitido
    public static boolean contieneSoloLetrasConAcentos(String texto) {
        return texto != null && texto.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+");
    }

    public static boolean esAlfanumericoSinEspacios(String texto) {
        return texto != null && texto.matches("[a-zA-Z0-9]+");
    }

    // 📱 Teléfono (exactamente 10 dígitos)
    public static boolean esTelefonoValido(String telefono) {
        return telefono != null && telefono.matches("\\d{10}");
    }

    // 📧 Correo
    public static String obtenerMensajeErrorCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            return "❌ El campo de correo no puede estar vacío.\nejemplo@gmail.com";
        }
        if (!correo.contains("@")) {
            return "❌ El correo debe contener el símbolo '@'.\nejemplo@gmail.com";
        }
        String[] partes = correo.split("@");
        if (partes.length != 2 || partes[0].isEmpty() || partes[1].isEmpty()) {
            return "❌ Formato de correo incorrecto.\nejemplo@gmail.com";
        }
        String dominio = partes[1];
        if (!dominio.contains(".")) {
            return "❌ El dominio del correo debe contener al menos un punto.\nejemplo@gmail.com";
        }
        String regex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$";
        if (!correo.matches(regex)) {
            return "❌ Correo inválido. Verifica el formato general.";
        }
        return null;
    }

    public static boolean esDireccionValida(String direccion) {
        if (direccion == null || direccion.trim().isEmpty()) return false;
        boolean estructuraValida = direccion.matches("[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ #\\-\\.]+");
        int letras = direccion.replaceAll("[^a-zA-ZáéíóúÁÉÍÓÚñÑ]", "").length();
        return estructuraValida && letras >= 2;
    }

    public static boolean esMontoValido(String monto) {
        return monto != null && monto.matches("^\\d+(\\.\\d{1,2})?$");
    }

    public static boolean esFechaFormatoValido(String fechaTexto, String formato) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(formato);
            sdf.setLenient(false);
            sdf.parse(fechaTexto);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    public static boolean esFechaNacimientoValida(Date fechaNacimiento, int edadMinima) {
        if (fechaNacimiento == null) return false;
        Calendar nacimiento = Calendar.getInstance();
        nacimiento.setTime(fechaNacimiento);
        if (nacimiento.get(Calendar.YEAR) < 1920) return false;
        Calendar hoy = Calendar.getInstance();
        hoy.add(Calendar.YEAR, -edadMinima);
        return !nacimiento.after(hoy);
    }

    public static boolean esFechaFutura(Date fecha) {
        return fecha != null && fecha.after(new Date());
    }

    public static boolean esTokenFormatoValido(String token) {
        return token != null && token.matches("\\d{3}-\\d{4}");
    }

    public static boolean esCodigoPostalValido(String cp) {
        return cp != null && cp.matches("\\d{5}");
    }

    public static String validarCampos(Component[] campos) {
        for (Component c : campos) {
            if (c instanceof JTextField campo && campo.getText().trim().isEmpty()) {
                return campo.getName();
            }
            if (c instanceof JPasswordField campo && campo.getPassword().length == 0) {
                return campo.getName();
            }
        }
        return null;
    }

    public static String validarFechaNacimiento(Date fechaNacimiento, int edadMinima, int edadMaxima) {
        if (fechaNacimiento == null) {
            return "⚠️ La fecha de nacimiento es obligatoria.";
        }
        Date hoy = new Date();
        if (fechaNacimiento.after(hoy)) {
            return "⚠️ La fecha de nacimiento no puede ser futura.";
        }
        int edad = calcularEdadDesde(fechaNacimiento, hoy);
        if (edad < edadMinima) {
            return "⚠️ Debes tener al menos " + edadMinima + " años.";
        }
        if (edad > edadMaxima) {
            return "⚠️ La edad no puede superar los " + edadMaxima + " años.";
        }
        return null;
    }

    public static int calcularEdadDesde(Date nacimiento, Date referencia) {
        Calendar fechaNac = Calendar.getInstance();
        fechaNac.setTime(nacimiento);
        Calendar ref = Calendar.getInstance();
        ref.setTime(referencia);
        int edad = ref.get(Calendar.YEAR) - fechaNac.get(Calendar.YEAR);
        if (ref.get(Calendar.MONTH) < fechaNac.get(Calendar.MONTH)
         || (ref.get(Calendar.MONTH) == fechaNac.get(Calendar.MONTH)
         && ref.get(Calendar.DAY_OF_MONTH) < fechaNac.get(Calendar.DAY_OF_MONTH))) {
            edad--;
        }
        return edad;
    }

    public static boolean validarCamposRequeridos(Component[] campos, JDateChooser dateChooser, JFrame frame) {
        String campoFaltante = validarCampos(campos);
        if (campoFaltante != null) {
            JOptionPane.showMessageDialog(frame,
                "❗ El campo \"" + campoFaltante + "\" es obligatorio.",
                "Campo Obligatorio", JOptionPane.WARNING_MESSAGE);
            for (Component c : campos) {
                if (c instanceof JTextField campo && campo.getName().equals(campoFaltante)) {
                    campo.requestFocus();
                    break;
                }
            }
            return false;
        }
        String errorFecha = validarFechaNacimiento(dateChooser.getDate(), 15, 70);
        if (errorFecha != null) {
            JOptionPane.showMessageDialog(frame, errorFecha, "Campo Obligatorio", JOptionPane.WARNING_MESSAGE);
            dateChooser.requestFocus();
            return false;
        }
        return true;
    }

    public static String validarCamposUnicos(Cliente cliente) {
        ClienteDAO clienteDAO = new ClienteDAOImpl();
        if (clienteDAO.existeTelefono(cliente.getTelefonoMovil())) {
            return "❌ Ya existe un cliente registrado con este número telefónico.";
        }
        if (clienteDAO.existeCorreo(cliente.getCorreoElectronico())) {
            return "❌ Ya existe un cliente registrado con este correo electrónico.";
        }
        return null;
    }

    public static String validarCamposUnicosEdicion(Cliente clienteNuevo, Cliente clienteOriginal) {
        ClienteDAO clienteDAO = new ClienteDAOImpl();
        if (!clienteNuevo.getCorreoElectronico().equalsIgnoreCase(clienteOriginal.getCorreoElectronico())
         && clienteDAO.existeCorreoExcepto(clienteNuevo.getCorreoElectronico(), clienteOriginal.getIdCliente())) {
            return "❌ El correo electrónico ya pertenece a otro cliente.";
        }
        if (!clienteNuevo.getTelefonoMovil().equals(clienteOriginal.getTelefonoMovil())
         && clienteDAO.existeTelefonoExcepto(clienteNuevo.getTelefonoMovil(), clienteOriginal.getIdCliente())) {
            return "❌ El número telefónico ya está registrado por otro cliente.";
        }
        return null;
    }

    public static boolean validarCamposYEnfocar(Component[] campos, java.awt.Window ventana) {
        String campoFaltante = validarCampos(campos);
        if (campoFaltante != null) {
            JOptionPane.showMessageDialog(ventana,
                "❗ El campo \"" + campoFaltante + "\" es obligatorio.",
                "Campo Obligatorio", JOptionPane.WARNING_MESSAGE);
            for (Component c : campos) {
                if (c.getName() != null && c.getName().equals(campoFaltante)) {
                    c.requestFocus();
                    break;
                }
            }
            return false;
        }
        return true;
    }
}