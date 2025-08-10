/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.checktrain;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import com.mycompany.checktrain.util.MembresiaExpiracionScheduler;
import java.util.Timer;
import com.mycompany.dao.impl.MembresiaDAOImpl;
import com.mycompany.dao.MembresiaDAO;
import com.mycompany.modelo.Membresia;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author saman
 */
public class CheckTrain {

    public static void main(String[] args) {
        // Manejador global para excepciones no capturadas
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                null, 
                "Error inesperado:\n" + e,
                "ERROR",
                JOptionPane.ERROR_MESSAGE
            );
        });

        System.out.println("Iniciando aplicación CheckTrain...");

        // 1. Iniciar el sistema de verificación de membresías (sin modificar el DAO)
        iniciarSistemaMembresias();

        // 2. Iniciar la interfaz gráfica
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                Ventana1 v = new Ventana1();
                v.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                v.pack();
                v.setLocationRelativeTo(null);
                v.setVisible(true);
                
                System.out.println("Interfaz gráfica iniciada correctamente");
            } catch (Throwable e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(
                    null,
                    "No se pudo arrancar la UI:\n" + e,
                    "Error de arranque",
                    JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        });
    }

    private static void iniciarSistemaMembresias() {
        try {
            // Usamos el DAO existente sin modificaciones
            MembresiaDAO membresiaDAO = new MembresiaDAOImpl();
            
            // Creamos un Timer para verificaciones periódicas
            Timer timer = new Timer(true);
            
            // Configuración: primera ejecución inmediata, luego cada 24 horas
            long delayInicial = 0;
            long intervalo = 24 * 60 * 60 * 1000; // 24 horas
            
            // Tarea programada que verifica membresías
            timer.scheduleAtFixedRate(new java.util.TimerTask() {
                @Override
                public void run() {
                    try {
                        System.out.println("Ejecutando verificación de membresías...");
                        List<Membresia> membresiasActivas = membresiaDAO.obtenerMembresiasActivas();
                        LocalDate hoy = LocalDate.now();
                        
                        for (Membresia memb : membresiasActivas) {
                            // Lógica de verificación sin modificar el DAO:
                            // 1. Obtener visitas usadas (necesitarías implementar esto)
                            int visitasUsadas = obtenerVisitasUsadas(memb.getIdMembresia());
                            int visitasPermitidas = obtenerVisitasPermitidas(memb.getIdTipoMembresia());
                            
                            // 2. Verificar si debe expirar
                            boolean sinVisitas = (visitasPermitidas - visitasUsadas) <= 0;
                            boolean fechaExpirada = memb.getFechaFin() != null && 
                                                  memb.getFechaFin().isBefore(hoy);
                            
                            if (memb.isActiva() && (sinVisitas || fechaExpirada)) {
                                memb.setActiva(false);
                                membresiaDAO.actualizar(memb);
                                System.out.println("Membresía ID: " + memb.getIdMembresia() + 
                                                 " desactivada. Motivo: " + 
                                                 (sinVisitas ? "Visitas agotadas" : "Período expirado"));
                            }
                        }
                    } catch (SQLException ex) {
                        System.err.println("Error al verificar membresías: " + ex.getMessage());
                    }
                }
                
                // Métodos auxiliares (deberías implementarlos según tu modelo)
                private int obtenerVisitasUsadas(int idMembresia) {
                    // Implementa cómo obtienes las visitas usadas para esta membresía
                    return 0; // Ejemplo
                }
                
                private int obtenerVisitasPermitidas(int idTipoMembresia) {
                    // Implementa cómo obtienes el límite de visitas para este tipo
                    return 10; // Ejemplo
                }
            }, delayInicial, intervalo);
            
            System.out.println("Sistema de verificación de membresías iniciado correctamente");
            
        } catch (Exception e) {
            System.err.println("Error al iniciar el sistema de membresías: " + e.getMessage());
            JOptionPane.showMessageDialog(
                null,
                "Advertencia: El sistema de verificación automática de membresías no pudo iniciarse.\n" +
                "Las membresías no se desactivarán automáticamente al expirar.",
                "Advertencia del sistema",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }
}