package servicio;

import com.itextpdf.text.Font;
import modelo.Registro;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.awt.*;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import javafx.stage.FileChooser;
import javafx.scene.control.Alert;
import java.io.File;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.ZoneId;




public class ReporteService {
    private final RegistroService registroService;

    public ReporteService(RegistroService registroService) {
        this.registroService = registroService;
    }

    // ------------------- EXPORTAR A EXCEL -------------------
    public void exportarEstadisticasExcel(String rutaArchivo) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Estadísticas Parqueadero");

        // Encabezado
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Indicador");
        header.createCell(1).setCellValue("Valor");

        // Datos estadísticos
        sheet.createRow(1).createCell(0).setCellValue("Espacios Ocupados");
        sheet.getRow(1).createCell(1).setCellValue(registroService.contarEspaciosOcupados());

        sheet.createRow(2).createCell(0).setCellValue("Capacidad Total");
        sheet.getRow(2).createCell(1).setCellValue(registroService.getCapacidadMaxima());

        sheet.createRow(3).createCell(0).setCellValue("Ingresos Totales");
        sheet.getRow(3).createCell(1).setCellValue(registroService.calcularIngresosTotales());

        sheet.createRow(4).createCell(0).setCellValue("Ingresos del Día");
        sheet.getRow(4).createCell(1).setCellValue(registroService.calcularIngresosDelDia());

        sheet.createRow(5).createCell(0).setCellValue("Promedio Permanencia (min)");
        sheet.getRow(5).createCell(1).setCellValue(registroService.calcularPromedioPermnanencia());

        // Guardar
        try (FileOutputStream fileOut = new FileOutputStream(rutaArchivo)) {
            workbook.write(fileOut);
        }
        workbook.close();
    }

    // ------------------- EXPORTAR A PDF -------------------
    public void exportarEstadisticasPDF(String rutaArchivo) throws Exception {
        // Crear documento PDF
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(rutaArchivo));
        document.open();

        // ===== TÍTULO =====
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.DARK_GRAY);
        Paragraph title = new Paragraph("📊 Reporte de Estadísticas del Parqueadero", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        document.add(new Paragraph(" "));

        // ===== TABLA DE ESTADÍSTICAS GENERALES =====
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);
        table.setSpacingAfter(10f);

        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.WHITE);
        Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.BLACK);

        PdfPCell cell;

        // cabecera
        cell = new PdfPCell(new Phrase("Indicador", headerFont));
        cell.setBackgroundColor(BaseColor.GRAY);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);

        cell = new PdfPCell(new Phrase("Valor", headerFont));
        cell.setBackgroundColor(BaseColor.GRAY);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);

        // Datos generales
        table.addCell(new PdfPCell(new Phrase("Espacios Ocupados", cellFont)));
        table.addCell(new PdfPCell(new Phrase(String.valueOf(registroService.contarEspaciosOcupados()), cellFont)));

        table.addCell(new PdfPCell(new Phrase("Capacidad Total", cellFont)));
        table.addCell(new PdfPCell(new Phrase(String.valueOf(registroService.getCapacidadMaxima()), cellFont)));

        table.addCell(new PdfPCell(new Phrase("Ingresos Totales", cellFont)));
        table.addCell(new PdfPCell(new Phrase(String.format("$ %.2f", registroService.calcularIngresosTotales()), cellFont)));

        table.addCell(new PdfPCell(new Phrase("Ingresos del Día", cellFont)));
        table.addCell(new PdfPCell(new Phrase(String.format("$ %.2f", registroService.calcularIngresosDelDia()), cellFont)));

        table.addCell(new PdfPCell(new Phrase("Promedio Permanencia (min)", cellFont)));
        table.addCell(new PdfPCell(new Phrase(String.format("%.2f", registroService.calcularPromedioPermnanencia()), cellFont)));

        // Agregar tabla al documento
        document.add(table);

        // ===== TEXTO ADICIONAL =====
        Font infoFont = FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.BLACK);
        document.add(new Paragraph(
                "Este reporte muestra un resumen completo del estado del parqueadero, incluyendo la ocupación actual, ingresos y tiempo promedio de permanencia de los vehículos.",
                infoFont));
        document.add(new Paragraph(" "));





        // ===== SECCIÓN DE HISTÓRICO =====
        document.add(new Paragraph(" "));
        Paragraph histTitle = new Paragraph("Vehículos Históricos", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.DARK_GRAY));
        document.add(histTitle);

        PdfPTable histTable = new PdfPTable(5);
        histTable.setWidthPercentage(100);
        histTable.setSpacingBefore(5f);
        histTable.setSpacingAfter(10f);

        String[] headers = {"Placa", "Tipo", "Propietario", "Entrada", "Salida"};
        for (String h : headers) {
            cell = new PdfPCell(new Phrase(h, headerFont));
            cell.setBackgroundColor(BaseColor.GRAY);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            histTable.addCell(cell);
        }

        List<Registro> historico = registroService.obtenerHistorico();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        for (Registro r : historico) {
            histTable.addCell(new PdfPCell(new Phrase(r.getPlaca(), cellFont)));
            histTable.addCell(new PdfPCell(new Phrase(r.getTipoVehiculo().getNombre(), cellFont)));
            histTable.addCell(new PdfPCell(new Phrase(r.getNombrePropietario(), cellFont)));
            histTable.addCell(new PdfPCell(new Phrase(r.getFechaHoraEntrada().format(formatter), cellFont)));
            histTable.addCell(new PdfPCell(new Phrase(r.getFechaHoraSalida() != null ? r.getFechaHoraSalida().format(formatter) : "--", cellFont)));
        }
        document.add(histTable);

        // Cerrar documento
        document.close();

        // ===== ABRIR PDF AUTOMÁTICAMENTE =====
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(new File(rutaArchivo));
        }
    }


}
