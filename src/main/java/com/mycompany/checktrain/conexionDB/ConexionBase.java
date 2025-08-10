package com.mycompany.checktrain.conexionDB;

import java.io.*;
import java.sql.*;

public class ConexionBase {
    private static final String DB_NAME = "pruebamunecos_gym";
    private static final String URL = "jdbc:mysql://localhost:3306/" + DB_NAME + "?" +
                                      "useSSL=false&" +
                                      "allowPublicKeyRetrieval=true&" +
                                      "autoReconnect=true&" +
                                      "serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static boolean mysqlIniciado = false;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Error al cargar el driver JDBC");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        int intentos = 0;
        final int MAX_INTENTOS = 3;

        while (intentos < MAX_INTENTOS) {
            try {
                if (!isMySQLRunning()) {
                    iniciarMySQL();
                    esperarMySQLListo();
                }

                if (!existeBaseDatos(DB_NAME)) {
                    importarScriptSQL();
                }

                Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Conexión establecida correctamente");
                return conn;

            } catch (SQLException e) {
                intentos++;
                System.err.println("Intento " + intentos + " fallido: " + e.getMessage());

                if (intentos >= MAX_INTENTOS) {
                    throw new SQLException("No se pudo conectar después de " + MAX_INTENTOS + " intentos", e);
                }

                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                throw new SQLException("Interrupción durante la conexión");
            }
        }
        throw new SQLException("Error desconocido al conectar");
    }

    private static boolean isMySQLRunning() {
        try (Connection testConn = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/", USER, PASSWORD);
             Statement stmt = testConn.createStatement()) {
            return stmt.execute("SELECT 1");
        } catch (SQLException e) {
            System.err.println("MySQL no responde: " + e.getMessage());
            return false;
        }
    }

    private static void iniciarMySQL() {
        if (mysqlIniciado) return;

        try {
            String baseDir = System.getProperty("user.dir") + "\\mysql";
            ProcessBuilder pb = new ProcessBuilder(
                baseDir + "\\bin\\mysqld.exe",
                "--skip-console",
                "--basedir=" + baseDir,
                "--datadir=" + baseDir + "\\data",
                "--port=3306"
            );
            pb.redirectErrorStream(true);
            pb.start();
            mysqlIniciado = true;
            System.out.println("MySQL iniciado desde la aplicación");
        } catch (IOException e) {
            System.err.println("Error al iniciar MySQL: " + e.getMessage());
        }
    }

    private static void esperarMySQLListo() throws InterruptedException {
        int intentos = 0;
        while (intentos < 10) {
            if (isMySQLRunning()) return;
            Thread.sleep(1000);
            intentos++;
        }
        throw new RuntimeException("MySQL no respondió después de 10 segundos");
    }

    private static boolean existeBaseDatos(String nombreBD) {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/", USER, PASSWORD);
             ResultSet rs = conn.getMetaData().getCatalogs()) {
            while (rs.next()) {
                if (rs.getString(1).equalsIgnoreCase(nombreBD)) {
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar existencia de base: " + e.getMessage());
        }
        return false;
    }

    private static void importarScriptSQL() {
        try {
            String baseDir = System.getProperty("user.dir") + "\\mysql";
            File script = new File(baseDir + "\\init_check&train.sql");
            if (!script.exists()) {
                System.err.println("Script SQL no encontrado: " + script.getAbsolutePath());
                return;
            }

            ProcessBuilder pb = new ProcessBuilder(
                baseDir + "\\bin\\mysql.exe",
                "-u", USER,
                "-e", "source " + script.getAbsolutePath()
            );
            pb.redirectErrorStream(true);
            pb.start();
            System.out.println("Script SQL ejecutado correctamente");
        } catch (IOException e) {
            System.err.println("Error al ejecutar script SQL: " + e.getMessage());
        }
    }
}
