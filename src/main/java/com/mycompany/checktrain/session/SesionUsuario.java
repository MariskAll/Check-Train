/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.session;

/**
 *
 * @author aiman
 */
public class SesionUsuario {
    private static SesionUsuario instance;
    private String rol;
    private String nombreUsuarioSistema;
    private String contrasenaUS;
    
private SesionUsuario(){
    this.nombreUsuarioSistema=null;
    this.contrasenaUS=null;
    this.rol=null;
}
/**
     * Obtiene la única instancia de SesionUsuario. Si no existe, la crea.
     * @return La instancia de SesionUsuario.
     */
    public static SesionUsuario getInstancia() {
        if (instance == null) {
            instance = new SesionUsuario();
        }
        return instance;
    }
public void iniciarSesion(String nombreUsuarioSistema, String rol) {
    this.nombreUsuarioSistema = nombreUsuarioSistema;
    this.rol = rol;
    System.out.println("Sesión iniciada para: " + nombreUsuarioSistema + " con rol: " + rol);
}
public String getNombreUsuarioSistema(){
    return nombreUsuarioSistema;
}
public void setNombreUsuarioSistema(String nombreUsuarioSistema){
    this.nombreUsuarioSistema=nombreUsuarioSistema;
}
        
public String getContrasenaUS(){
    return contrasenaUS;
}
public void setContrasenaUS(String contrasenaUS){
    this.contrasenaUS=contrasenaUS;
}

public String getRol(){
    return rol;
}
public void setRol(String rol){
    this.rol=rol;
}

public void cerrarSesion(){
    this.nombreUsuarioSistema=null;
    this.contrasenaUS=null;
    this.rol=null;
    instance=null;
    System.out.println("Datos de sesión limpiados");
}
/**
     * Verifica si hay un usuario actualmente logueado.
     * @return true si el nombre de usuario no es null, false en caso contrario.
     */
    public boolean estaLogueado() {
        return this.nombreUsuarioSistema != null;
    }

}
