/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;

/**
 *
 * @author oscar
 */
import java.awt.Component;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.*;



public class FormularioUtils {
    

    /**
     * Asigna comportamiento al presionar Enter en un campo: enfocar el siguiente componente.
     * @param actual
     * @param siguiente
     */
    public static void avanzarConEnter(JComponent actual, Component siguiente) {
        actual.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    siguiente.requestFocus();
                }
            }
        });
    }
    

   private static int intentosFallidos = 0;
    private static final int MAX_INTENTOS = 3;

    public static boolean registrarIntentoFallido() {
        intentosFallidos++;
        return intentosFallidos >= MAX_INTENTOS;
    }

    public static int getIntentosFallidos() {
        return intentosFallidos;
    }

    public static int getMaxIntentos() {
        return MAX_INTENTOS;
    }

    public static void reiniciarIntentos() {
        intentosFallidos = 0;
    }



    /**
     * Asigna comportamiento al presionar Enter en un campo: ejecutar acción.
     */
    public static void ejecutarConEnter(JComponent campo, Runnable accion) {
        campo.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    accion.run();
                }
            }
        });
    }

    /**
     * Configura navegación por Enter entre campos, y ejecuta botón al final.
     */
    public static void configurarAvanceConEnter(Component[] campos, JButton botonFinal) {
        for (int i = 0; i < campos.length - 1; i++) {
            if (campos[i] instanceof JComponent actual && campos[i + 1] instanceof Component siguiente) {
                avanzarConEnter(actual, siguiente);
            }
        }

        Component ultimo = campos[campos.length - 1];
        if (ultimo instanceof JComponent comp) {
            ejecutarConEnter(comp, () -> botonFinal.doClick());
        }
    }
    /**public static void prepararCalendarioEmergente(JTextField campoAnterior, com.toedter.calendar.JDateChooser dateChooser) {
    // Abrir calendario al presionar Enter en el campo anterior
    campoAnterior.addKeyListener(new KeyAdapter() {
        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                dateChooser.getCalendarButton().doClick();
                dateChooser.getDateEditor().getUiComponent().requestFocus();
            }
        }
    });

    // Abrir calendario automáticamente al enfocar el campo de fecha
    dateChooser.getDateEditor().getUiComponent().addFocusListener(new FocusAdapter() {
        @Override
        public void focusGained(FocusEvent e) {
            SwingUtilities.invokeLater(() -> dateChooser.getCalendarButton().doClick());
        }
    });

    // Al seleccionar una fecha, pasar el foco al siguiente campo
    dateChooser.getDateEditor().addPropertyChangeListener("date", evt -> {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().focusNextComponent();
    });
}*/

}
