/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;
import com.mycompany.dao.MembresiaDAO;
import com.mycompany.dao.impl.MembresiaDAOImpl;
import com.mycompany.modelo.Membresia;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 *
 * @author aiman
 */
public class MembresiaExpiracionScheduler {
    private final MembresiaDAO membresiaDAO;
    
     public MembresiaExpiracionScheduler() {
        this.membresiaDAO = new MembresiaDAOImpl();
    }

/**
     * Este método busca y desactiva las membresías cuya fecha de fin ya ha pasado.
     */
    public void desactivarMembresiasExpiradas() {
        System.out.println("Iniciando verificación de membresías expiradas..."); //
        try {
            List<Membresia> membresiasActivas = membresiaDAO.obtenerMembresiasActivas(); //
            LocalDate hoy = LocalDate.now(); //

            for (Membresia memb : membresiasActivas) { //
                // Comprueba si la membresía está activa y su fecha de fin es anterior o igual a hoy
                if (memb.isActiva() && memb.getFechaFin() != null && (memb.getFechaFin().isBefore(hoy) || memb.getFechaFin().isEqual(hoy))) { //
                    memb.setActiva(false); //
                    membresiaDAO.actualizar(memb); //
                    System.out.println("Membresía ID: " + memb.getIdMembresia() + " del cliente ID: " + memb.getIdCliente() + " desactivada por expiración."); //
                }
            }
            System.out.println("Verificación de membresías expiradas finalizada."); //
        } catch (SQLException ex) { //
            System.err.println("Error de base de datos al desactivar membresías expiradas: " + ex.getMessage()); //
            ex.printStackTrace(); //
        } catch (Exception ex) { //
            System.err.println("Error inesperado al desactivar membresías expiradas: " + ex.getMessage()); //
            ex.printStackTrace(); //
        }
    }

    /**
     * Inicia el programador para ejecutar la tarea regularmente.
     * @param delay El retraso en milisegundos antes de la primera ejecución.
     * @param period El período en milisegundos entre ejecuciones sucesivas.
     */
    public void startScheduler(long delay, long period) {
        Timer timer = new Timer(true); // El 'true' hace que sea un daemon thread
        timer.scheduleAtFixedRate(new TimerTask() { //
            @Override
            public void run() { //
                desactivarMembresiasExpiradas(); //
            }
        }, delay, period); //
        System.out.println("Scheduler de expiración de membresías iniciado. Ejecutándose cada " + (period / 1000 / 60) + " minutos."); //
    }
}