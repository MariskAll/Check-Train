/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;

/**
 *
 * @author oscar
 */
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import com.mycompany.dao.AsistenciaDAO;
import com.mycompany.dao.PagoDAO;
import com.mycompany.dao.impl.AsistenciaDAOImpl;
import com.mycompany.dao.impl.PagoDAOimpl;
import com.mycompany.modelo.Cliente;
import com.mycompany.modelo.Pago;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class ReportGenerator {

    private static final SimpleDateFormat FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final AsistenciaDAO asistenciaDAO = new AsistenciaDAOImpl();
    private final PagoDAO     pagoDAO       = new PagoDAOimpl();

    public void generarReporteMensual(Cliente cliente, YearMonth mes, String destino) throws Exception {
        // 1) Validaciones
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente no puede ser nulo.");
        }
        if (mes == null) {
            throw new IllegalArgumentException("Mes no puede ser nulo.");
        }

        // 2) Consulta
        List<Date> visitas = asistenciaDAO.obtenerFechasAsistencia(cliente.getIdCliente(), mes);
        System.out.println("Visitas encontradas (mensual): " + visitas.size());

        // 3) Inicio PDF
        PdfWriter writer = new PdfWriter(destino);
        PdfDocument pdf   = new PdfDocument(writer);
        Document doc      = new Document(pdf);

        // 4) Encabezado
        doc.add(new Paragraph("Reporte Mensual de Asistencias")
                    .setBold()
                    .setFontSize(16));
        doc.add(new Paragraph("Cliente: " +
                cliente.getNombre() + " " +
                cliente.getApellidoPaterno() + " " +
                cliente.getApellidoMaterno()));
        doc.add(new Paragraph("Mes: " + mes));
        doc.add(new Paragraph(" "));

        // 5) Si no hay datos
        if (visitas.isEmpty()) {
            doc.add(new Paragraph("No hay visitas registradas para este mes."));
            doc.close();
            return;
        }

        // 6) Tabla de visitas
        Table tabla = new Table(UnitValue.createPercentArray(new float[]{1, 3}))
                .useAllAvailableWidth();
        tabla.addHeaderCell("No.");
        tabla.addHeaderCell("Fecha y Hora");
        for (int i = 0; i < visitas.size(); i++) {
            tabla.addCell(String.valueOf(i + 1));
            tabla.addCell(FMT.format(visitas.get(i)));
        }

        doc.add(tabla);
        doc.close();
    }

    public void generarReportePeriodo(LocalDate desde, LocalDate hasta, String destino) throws Exception {
        // 1) Validaciones de rango
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Debe especificar fecha de inicio y fin.");
        }
        if (desde.isAfter(hasta)) {
            LocalDate tmp = desde;
            desde = hasta;
            hasta = tmp;
        }

        // 2) Consulta de clientes que asistieron
        List<Cliente> lista = asistenciaDAO.obtenerClientesRango(desde, hasta);
        System.out.println("Clientes encontrados (periodo): " + lista.size());

        // 3) Inicio PDF
        PdfWriter writer = new PdfWriter(destino);
        PdfDocument pdf   = new PdfDocument(writer);
        Document doc      = new Document(pdf);

        // 4) Encabezado
        doc.add(new Paragraph("Asociados que asistieron")
                    .setBold()
                    .setFontSize(16));
        doc.add(new Paragraph("Período: " + desde + " a " + hasta));
        doc.add(new Paragraph(" "));

        // 5) Si no hay datos
        if (lista.isEmpty()) {
            doc.add(new Paragraph("No hay clientes que hayan asistido en ese periodo."));
            doc.close();
            return;
        }

        // 6) Tabla de clientes/token
        Table tabla = new Table(UnitValue.createPercentArray(new float[]{1, 3, 4}))
                .useAllAvailableWidth();
        tabla.addHeaderCell("No.");
        tabla.addHeaderCell("Nombre Completo");
        tabla.addHeaderCell("Token");
        for (int i = 0; i < lista.size(); i++) {
            Cliente c = lista.get(i);
            tabla.addCell(String.valueOf(i + 1));
            tabla.addCell(c.getNombre() + " " +
                          c.getApellidoPaterno() + " " +
                          c.getApellidoMaterno());
            tabla.addCell(c.getToken());
        }

        doc.add(tabla);
        doc.close();
    }

    public void generarCorteDeCaja(LocalDateTime inicio,
                               LocalDateTime fin,
                               String destino) throws Exception {
    if (inicio == null || fin == null) {
        throw new IllegalArgumentException("Debe especificar hora de inicio y fin.");
    }

    // Asigna directamente a variables finales
    final LocalDateTime startTime;
    final LocalDateTime endTime;
    if (inicio.isAfter(fin)) {
        startTime = fin;
        endTime   = inicio;
    } else {
        startTime = inicio;
        endTime   = fin;
    }

    List<Pago> pagos = pagoDAO.obtenerTodos();
    List<Pago> filt  = pagos.stream()
        .filter(p -> {
            LocalDateTime pagoDt = p.getFechaPago().atStartOfDay();
            return !pagoDt.isBefore(startTime) && !pagoDt.isAfter(endTime);
        })
        .collect(Collectors.toList());
    System.out.println("Pagos encontrados (corte): " + filt.size());

    PdfWriter writer = new PdfWriter(destino);
    PdfDocument pdf   = new PdfDocument(writer);
    Document doc      = new Document(pdf);

    doc.add(new Paragraph("Corte de Caja").setBold().setFontSize(16));
    doc.add(new Paragraph("Periodo: " + startTime + " a " + endTime));
    doc.add(new Paragraph(" "));

    if (filt.isEmpty()) {
        doc.add(new Paragraph("No hay pagos registrados en ese periodo."));
        doc.close();
        return;
    }

    Table tabla = new Table(UnitValue.createPercentArray(new float[]{1, 3, 2}))
        .useAllAvailableWidth();
    tabla.addHeaderCell("No.");
    tabla.addHeaderCell("Fecha Pago");
    tabla.addHeaderCell("Monto");

    for (int i = 0; i < filt.size(); i++) {
        Pago p = filt.get(i);
        tabla.addCell(String.valueOf(i + 1));
        tabla.addCell(p.getFechaPago().toString());
        tabla.addCell(String.format("%.2f", p.getMonto()));
    }

    double total = filt.stream()
                       .mapToDouble(Pago::getMonto)
                       .sum();

    doc.add(tabla);
    doc.add(new Paragraph(" "));
    doc.add(new Paragraph("Total: $" + String.format("%.2f", total)));
    doc.close();
}
}