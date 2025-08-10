/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.modelo;

import java.time.LocalDate;

/**
 *
 * @author aiman
 */
public class Membresia {
    private int idMembresia;
    private int idCliente;
    private int idTipoMembresia;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private boolean activa;
    
    public Membresia() {}

    // Constructor para insertar (sin idMembresia, ya que es auto_increment)
    public Membresia(int idCliente, int idTipoMembresia, LocalDate fechaInicio, LocalDate fechaFin) {
        this.idCliente = idCliente;
        this.idTipoMembresia = idTipoMembresia;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.activa = activa;
    }
    
    
    // Constructor completo (para recuperar de la DB)
    public Membresia(int idMembresia, int idCliente, int idTipoMembresia, LocalDate fechaInicio, LocalDate fechaFin) {
        this.idMembresia = idMembresia;
        this.idCliente = idCliente;
        this.idTipoMembresia = idTipoMembresia;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    // Getters y Setters
    public int getIdMembresia() { return idMembresia; }
    public void setIdMembresia(int idMembresia) { this.idMembresia = idMembresia; }
    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    public int getIdTipoMembresia() { return idTipoMembresia; }
    public void setIdTipoMembresia(int idTipoMembresia) { this.idTipoMembresia = idTipoMembresia; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }
    public boolean isActiva() {return activa;}
    public void setActiva(boolean activa) { this.activa = activa; }
    
}
