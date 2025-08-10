/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;
import com.mycompany.checktrain.Ventana1; 
import com.mycompany.checktrain.Ventana2; 
import com.mycompany.checktrain.MenuRecepcionista; 
import com.mycompany.checktrain.RegistrarCliente;
import com.mycompany.checktrain.RegistrarPagos;
import com.mycompany.checktrain.TokenAcceso;
import com.mycompany.checktrain.ListaClientes;
import com.mycompany.checktrain.DesactivarUsuarioSistema;          
import com.mycompany.checktrain.LCEditarDatos;  
import com.mycompany.checktrain.NuevoUsuario;       
import com.mycompany.checktrain.RCTokenGenerado;
import com.mycompany.checktrain.ReportesPDF;
import com.mycompany.checktrain.ListaClientesRecepcionista;
import com.mycompany.checktrain.RegistroMembresias;
import com.mycompany.checktrain.ValidarRol;
import com.mycompany.checktrain.session.SesionUsuario;
import com.mycompany.modelo.Cliente;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JFrame; 
import javax.swing.JOptionPane;
/**
 *
 * @author aiman
 */
public class NavegacionManager {
    // Mapa que define los permisos por rol y las acciones asociadas a los botones.
    private static final Map<String, Map<String, String>> PERMISOS_POR_ROL = new HashMap<>();
    
    static {
    // Permisos para Gerente
    Map<String, String> permisosGerente = new HashMap<>();
    permisosGerente.put("btnRegistrarCli",      "ACCION_REGISTRAR_CLIENTE");
    permisosGerente.put("btnRegistrarPago",     "ACCION_REGISTRAR_PAGO");
    permisosGerente.put("btnTokenDeAcceso",     "ACCION_TOKEN_ACCESO");
    permisosGerente.put("btnListaCli",          "ACCION_LISTA_CLIENTES");
    permisosGerente.put("btnCerrarSesion",      "ACCION_CERRAR_SESION");
    permisosGerente.put("btnListaUsuarios",     "ACCION_DESACTIVAR_USUARIO");
    permisosGerente.put("btnLCEditarDatos",     "ACCION_LC_EDITAR_DATOS");
    permisosGerente.put("btnNuevoUsuario",      "ACCION_NUEVO_USUARIO");
    permisosGerente.put("btnRCTokenGenerado",   "ACCION_RC_TOKEN_GENERADO");
    permisosGerente.put("btnRegresar",          "ACCION_VOLVER_MENU_PRINCIPAL");
    permisosGerente.put("btnMembresias",        "ACCION_REGISTRO_MEMBRESIAS");
    
    // Aquí añadimos el permiso solo para Gerente
    permisosGerente.put("btnReportes",          "ACCION_REPORTES_PDF");
    
    PERMISOS_POR_ROL.put("Gerente", permisosGerente);

    // Permisos para Recepcionista (sin reportes)
    Map<String, String> permisosRecepcionista = new HashMap<>();
    permisosRecepcionista.put("btnRegistrarCli",      "ACCION_REGISTRAR_CLIENTE");
    permisosRecepcionista.put("btnRegistrarPago",     "ACCION_REGISTRAR_PAGO");
    permisosRecepcionista.put("btnListaCli",          "ACCION_LISTA_CLIENTES");
    permisosRecepcionista.put("btnTokenDeAcceso",     "ACCION_TOKEN_ACCESO");
    permisosRecepcionista.put("btnCerrarSesion",      "ACCION_CERRAR_SESION");
    permisosRecepcionista.put("btnLCEditarDatos",     "ACCION_LC_EDITAR_DATOS");
    permisosRecepcionista.put("btnRCTokenGenerado",   "ACCION_RC_TOKEN_GENERADO");
    permisosRecepcionista.put("btnListaClientesRecepcionista", "ACCION_LISTA_CLIENTES_RECEPCIONISTA");
    permisosRecepcionista.put("btnRegresar",          "ACCION_VOLVER_MENU_PRINCIPAL");
    PERMISOS_POR_ROL.put("Recepcionista", permisosRecepcionista);
}

    
   
    private static void mostrarNuevaVentana(JFrame ventanaAnterior, JFrame nuevaVentana){
        if (ventanaAnterior !=null){
            ventanaAnterior.dispose();
        }
        nuevaVentana.setVisible(true);
    }
    
    private static void mostrarVentanaSinCerrar(JFrame nuevaVentana) {
    nuevaVentana.setLocationRelativeTo(null);
    nuevaVentana.setVisible(true);
}

    
    private NavegacionManager(){
        
    }
    public static void manejarNavegacionPorRol(JFrame ventanaActual,
                                           String idBotonPresionado) {
    // 1) Obtener el rol del usuario en sesión
    String rolUsuario = SesionUsuario.getInstancia().getRol();
    if (rolUsuario == null
        || !PERMISOS_POR_ROL.containsKey(rolUsuario)) {
        System.err.println("ERROR: Rol de usuario no encontrado o inválido");
        mostrarMensajeAlUsuario(
            "Error de sesión. Por favor, inicie sesión nuevamente.");
        cerrarSesion(ventanaActual);
        return;
    }

    // 2) Buscar la acción asociada al botón en el mapa de permisos
    Map<String, String> permisosDelRol =
        PERMISOS_POR_ROL.get(rolUsuario);
    String accionAsociada = permisosDelRol.get(idBotonPresionado);

    // 3) Si existe una acción, ejecutar el switch
    if (accionAsociada != null) {
        switch (accionAsociada) {
            case "ACCION_REGISTRAR_CLIENTE":
                mostrarNuevaVentana(ventanaActual,
                                    new RegistrarCliente());
                break;

            case "ACCION_REGISTRAR_PAGO":
                mostrarNuevaVentana(ventanaActual,
                                    new RegistrarPagos());
                break;

            case "ACCION_TOKEN_ACCESO":
                mostrarVentanaSinCerrar(new TokenAcceso());
                break;

            case "ACCION_LISTA_CLIENTES":
                mostrarNuevaVentana(ventanaActual,
                                    new ListaClientes());
                break;

            case "ACCION_LC_EDITAR_DATOS":
                mostrarNuevaVentana(ventanaActual,
                                    new LCEditarDatos(null, null));
                break;

            case "ACCION_DESACTIVAR_USUARIO":
                mostrarNuevaVentana(ventanaActual,
                                    new DesactivarUsuarioSistema());
                break;

            case "ACCION_NUEVO_USUARIO":
                mostrarNuevaVentana(ventanaActual,
                                    new NuevoUsuario());
                break;

            case "ACCION_RC_TOKEN_GENERADO":
                mostrarNuevaVentana(ventanaActual,
                                    new RCTokenGenerado());
                break;

            case "ACCION_REGISTRO_MEMBRESIAS":
                mostrarNuevaVentana(ventanaActual,
                                    new RegistroMembresias());
                break;

            case "ACCION_LISTA_CLIENTES_RECEPCIONISTA":
                mostrarNuevaVentana(ventanaActual,
                                    new ListaClientesRecepcionista());
                break;

            case "ACCION_VALIDAR_ROL":
                ValidarRol dialogo =
                    new ValidarRol(ventanaActual, true);
                dialogo.setLocationRelativeTo(ventanaActual);
                dialogo.setVisible(true);
                break;

            case "ACCION_VOLVER_MENU_PRINCIPAL":
                if ("Gerente".equals(rolUsuario)) {
                    mostrarNuevaVentana(ventanaActual,
                                        new Ventana2());
                } else {
                    mostrarNuevaVentana(ventanaActual,
                                        new MenuRecepcionista());
                }
                break;

            case "ACCION_CERRAR_SESION":
                cerrarSesion(ventanaActual);
                break;

            // Si agregaste reportes en permisos:
            case "ACCION_REPORTES_PDF":
                 mostrarNuevaVentana(ventanaActual, new ReportesPDF());
                break;

            default:
                System.err.println("ADVERTENCIA: Acción '" +
                    accionAsociada +
                    "' no reconocida para el botón " +
                    idBotonPresionado);
                mostrarMensajeAlUsuario(
                    "Operación no definida. Contacte al administrador.");
                break;
        }
    }
    // 4) Si no hay acción asignada, acceso denegado
    else {
        System.out.println("ACCESO DENEGADO: El rol \"" +
            rolUsuario +
            "\" no tiene permiso para la acción asociada al botón \"" +
            idBotonPresionado + "\".");
        mostrarMensajeAlUsuario(
            "No tienes permiso para acceder a esta función.");
    }
}

    /**
     * Redirige al usuario a la ventana principal correspondiente
     * después de un inicio de sesión exitoso, basado en su rol.
     * @param rolUsuario El rol del usuario autenticado (ej. "Gerente", "Recepcionista").
     * @param ventanaLogin La instancia de la ventana de login actual para cerrarla.
     */
    public static void redirigirDespuesDeLogin(String rolUsuario, JFrame ventanaLogin) {
        if ("Gerente".equals(rolUsuario)) {
            mostrarNuevaVentana(ventanaLogin, new Ventana2()); 
        } else if ("Recepcionista".equals(rolUsuario)) {
            mostrarNuevaVentana(ventanaLogin, new MenuRecepcionista()); 
        } else {
            // Manejar otros roles o un rol desconocido si aplica
            JOptionPane.showMessageDialog(ventanaLogin, "Rol de usuario no reconocido. Contacte al administrador.", "Error de Rol", JOptionPane.WARNING_MESSAGE);
            ventanaLogin.dispose(); 
        }
    }
    
    private static void cerrarSesion(JFrame ventanaActual){
        SesionUsuario.getInstancia().cerrarSesion();
        System.out.println("Sesion del usuario cerrada.");
        mostrarMensajeAlUsuario("Su sesión ha sido cerrada");
        
        if(ventanaActual !=null){
            ventanaActual.dispose();
        }
        new Ventana1().setVisible(true);
        System.out.println("Redirigiendo a la pantalla de Login");
    }
    
    private static void mostrarMensajeAlUsuario(String mensaje){
        JOptionPane.showMessageDialog(null, mensaje, "Información del Sistema", JOptionPane.INFORMATION_MESSAGE);
    }
    
    public static void irAEditarCliente(JFrame ventanaActual, Cliente clienteAEditar, ListaClientes listaClientes) {
    if (ventanaActual != null) {
        ventanaActual.dispose();
    }
    if (clienteAEditar != null) {
        new LCEditarDatos(clienteAEditar, listaClientes).setVisible(true);
    } else {
        JOptionPane.showMessageDialog(null, 
            "No se proporcionó información del cliente para editar.", 
            "Error", JOptionPane.ERROR_MESSAGE);
        new ListaClientes().setVisible(true);
    }
}

    // Método para regresar a ListaClientes desde LCVerDatosCliente o LCEditarDatos
    public static void irAListaClientes(JFrame ventanaActual) {
        if (ventanaActual != null) {
            ventanaActual.dispose(); // Cierra la ventana actual
        }
        new ListaClientes().setVisible(true); // Abre la ventana ListaClientes
    }
}
