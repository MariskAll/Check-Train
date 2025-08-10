/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.modelo;

/**
 *
 * @author oscar
 */
// src/main/java/com/mycompany/modelo/Attendance.java
import java.time.LocalDateTime;

public class Attendance {
    private long id;
    private int idCliente;
    private LocalDateTime entryTime;

    public Attendance() {}

    public Attendance(int idCliente, LocalDateTime entryTime) {
        this.idCliente = idCliente;
        this.entryTime  = entryTime;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    public LocalDateTime getEntryTime() { return entryTime; }
    public void setEntryTime(LocalDateTime entryTime) { this.entryTime = entryTime; }
}
