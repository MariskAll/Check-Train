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
public class Pago {
   private int idPago;
    private int idMembresia; // Foreign key to MEMBRESIA table
    private double monto;
    private boolean confirmado;
    private LocalDate fechaPago; // New column from previous turn

    public Pago() {}

    // Constructor para insertar (sin idPago)
    public Pago(int idMembresia, double monto, boolean confirmado, LocalDate fechaPago) {
        this.idMembresia = idMembresia;
        this.monto = monto;
        this.confirmado = confirmado;
        this.fechaPago = fechaPago;
    }

    // Constructor completo (para recuperar de la DB)
    public Pago(int idPago, int idMembresia, double monto, boolean confirmado, LocalDate fechaPago) {
        this.idPago = idPago;
        this.idMembresia = idMembresia;
        this.monto = monto;
        this.confirmado = confirmado;
        this.fechaPago = fechaPago;
    }

    // Getters y Setters
    public int getIdPago() { return idPago; }
    public void setIdPago(int idPago) { this.idPago = idPago; }
    public int getIdMembresia() { return idMembresia; }
    public void setIdMembresia(int idMembresia) { this.idMembresia = idMembresia; }
    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }
    public boolean isConfirmado() { return confirmado; }
    public void setConfirmado(boolean confirmado) { this.confirmado = confirmado; }
    public LocalDate getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDate fechaPago) { this.fechaPago = fechaPago; } 
}
