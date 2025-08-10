/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;

/**
 *
 * @author oscar
 */
import javax.swing.*;
import java.awt.event.ActionListener;

public class ControlBloqueoTemporizado {

    /**
     * Bloquea el botón por un tiempo determinado (en milisegundos) y lo reactiva automáticamente.
     *
     * @param boton Botón a bloquear temporalmente.
     * @param ventana Ventana desde la cual se llama (para mostrar el mensaje).
     * @param milisegundos Tiempo de bloqueo en milisegundos.
     * @param mensajePostDesbloqueo Mensaje opcional al reactivar el botón.
     */
    public static void bloquearBotonTemporalmente(JButton boton, JFrame ventana, int milisegundos, String mensajePostDesbloqueo) {
        boton.setEnabled(false);
        boton.setToolTipText("Acceso bloqueado temporalmente. Espera 30 segundos...");

        ActionListener reactivar = e -> {
            boton.setEnabled(true);
            boton.setToolTipText(null);
            if (mensajePostDesbloqueo != null && !mensajePostDesbloqueo.isEmpty()) {
                JOptionPane.showMessageDialog(ventana, mensajePostDesbloqueo);
            }
            ((Timer) e.getSource()).stop();
        };

        new Timer(milisegundos, reactivar).start();
    }
}

