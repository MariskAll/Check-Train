/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.modelo;

/**
 *
 * @author oscar
 */

public class TipoMembresia {
    private int    idTipoMembresia;
    private String tipo;
    private int    duracion;
    private double precio;

    public TipoMembresia() {}

    public int getIdTipoMembresia() { return idTipoMembresia; }
    public void setIdTipoMembresia(int id) { this.idTipoMembresia = id; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public int getDuracion() { return duracion; }
    public void setDuracion(int duracion) { this.duracion = duracion; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
}
