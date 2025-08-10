/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.modelo;

import java.util.Date;

/**
 *
 * @author oscar
 */
public class Cliente {
    private int idCliente;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String telefonoMovil;
    private String correoElectronico;
    private Date fechaNacimiento;
    private Date fechaRegistro;
    private String token;
    private int estadoToken;
    private String ciudad;
    private String calle;
    private String colonia;
    private String codigoPostal;
    private String tipoMembresia;
    private String direccion;

    // ———> NUEVOS CAMPOS DE EMERGENCIA
    private String contactoEmergencia;
    private String telefonoEmergencia;

    public Cliente() {
    }

    public Cliente(int idCliente,
                   String nombre,
                   String apellidoPaterno,
                   String apellidoMaterno,
                   String telefonoMovil,
                   String correoElectronico,
                   Date fechaNacimiento,
                   Date fechaRegistro,
                   String token,
                   int estadoToken,
                   String ciudad,
                   String calle,
                   String colonia,
                   String codigoPostal,
                   String tipoMembresia,
                   String direccion,
                   String contactoEmergencia,
                   String telefonoEmergencia) {
        this.idCliente           = idCliente;
        this.nombre              = nombre;
        this.apellidoPaterno     = apellidoPaterno;
        this.apellidoMaterno     = apellidoMaterno;
        this.telefonoMovil       = telefonoMovil;
        this.correoElectronico   = correoElectronico;
        this.fechaNacimiento     = fechaNacimiento;
        this.fechaRegistro       = fechaRegistro;
        this.token               = token;
        this.estadoToken         = estadoToken;
        this.ciudad              = ciudad;
        this.calle               = calle;
        this.colonia             = colonia;
        this.codigoPostal        = codigoPostal;
        this.tipoMembresia       = tipoMembresia;
        this.direccion           = direccion;
        this.contactoEmergencia  = contactoEmergencia;
        this.telefonoEmergencia  = telefonoEmergencia;
    }

    public int getIdCliente() {
        return idCliente;
    }
    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }
    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }
    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }

    public String getTelefonoMovil() {
        return telefonoMovil;
    }
    public void setTelefonoMovil(String telefonoMovil) {
        this.telefonoMovil = telefonoMovil;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }
    public void setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
    }

    public Date getFechaNacimiento() {
        return fechaNacimiento;
    }
    public void setFechaNacimiento(Date fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public Date getFechaRegistro() {
        return fechaRegistro;
    }
    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public String getToken() {
        return token;
    }
    public void setToken(String token) {
        this.token = token;
    }

    public int getEstadoToken() {
        return estadoToken;
    }
    public void setEstadoToken(int estadoToken) {
        this.estadoToken = estadoToken;
    }

    public String getCiudad() {
        return ciudad;
    }
    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getCalle() {
        return calle;
    }
    public void setCalle(String calle) {
        this.calle = calle;
    }

    public String getColonia() {
        return colonia;
    }
    public void setColonia(String colonia) {
        this.colonia = colonia;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }
    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
    }

    public String getTipoMembresia() {
        return tipoMembresia;
    }
    public void setTipoMembresia(String tipoMembresia) {
        this.tipoMembresia = tipoMembresia;
    }

    public String getDireccion() {
        return direccion;
    }
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    // ———> Getters/Setters Emergencia
    public String getContactoEmergencia() {
        return contactoEmergencia;
    }
    public void setContactoEmergencia(String contactoEmergencia) {
        this.contactoEmergencia = contactoEmergencia;
    }

    public String getTelefonoEmergencia() {
        return telefonoEmergencia;
    }
    public void setTelefonoEmergencia(String telefonoEmergencia) {
        this.telefonoEmergencia = telefonoEmergencia;
    }

    @Override
    public String toString() {
        return "Cliente{" +
               "idCliente=" + idCliente +
               ", nombre='" + nombre + '\'' +
               ", apellidoPaterno='" + apellidoPaterno + '\'' +
               ", apellidoMaterno='" + apellidoMaterno + '\'' +
               ", telefonoMovil='" + telefonoMovil + '\'' +
               ", correoElectronico='" + correoElectronico + '\'' +
               ", fechaNacimiento=" + fechaNacimiento +
               ", fechaRegistro=" + fechaRegistro +
               ", token='" + token + '\'' +
               ", estadoToken=" + estadoToken +
               ", ciudad='" + ciudad + '\'' +
               ", calle='" + calle + '\'' +
               ", colonia='" + colonia + '\'' +
               ", codigoPostal='" + codigoPostal + '\'' +
               ", tipoMembresia='" + tipoMembresia + '\'' +
               ", direccion='" + direccion + '\'' +
               ", contactoEmergencia='" + contactoEmergencia + '\'' +
               ", telefonoEmergencia='" + telefonoEmergencia + '\'' +
               '}';
    }
}