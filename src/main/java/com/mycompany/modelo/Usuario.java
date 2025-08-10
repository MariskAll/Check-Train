/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.modelo;
public class Usuario {
    private int id_UsuarioSistema; 
    private String nombreUsuarioSistema;
    private String contrasenaUS;
    private String rol;
    private int activo;
    
    public Usuario() {}

    public Usuario(int id_UsuarioSistema, String nombreUsuarioSistema, String contrasenaUS) {
        this.nombreUsuarioSistema = nombreUsuarioSistema;
        this.contrasenaUS = contrasenaUS;
    }
      public int getIdUsuario() {
        return id_UsuarioSistema;
    }

    public void setIdUsuario(int id) {
        this.id_UsuarioSistema = id;
    }
    public String getNombreUsuarioSistema() {
        return nombreUsuarioSistema;
    }

    public void setNombreUsuarioSistema(String nombreUsuarioSistema) {
        this.nombreUsuarioSistema = nombreUsuarioSistema;
    }

    public String getContrasenaUS() {
        return contrasenaUS;
    }

    public void setContrasenaUS(String contrasenaUS) {
        this.contrasenaUS = contrasenaUS;
    }
    public String getRol(){
    return rol;
    }
    public void setRol(String rol){
        this.rol=rol;
    }
    public int getActivo(){
        return activo;
    }
    public int setActivo(int activo){
        this.activo=activo;
        return activo;
    }
    public boolean estaActivo() {
        return activo == 1;
    }
        
}
