package pe.edu.pucp.redex.utils;

import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.Paquete;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;

import java.io.ByteArrayOutputStream;
import java.net.MalformedURLException;
import java.time.LocalDateTime;
import java.util.List;

public class ReportePDF {
    public static byte[] generarReportePDF(List<Envio> envios, LocalDateTime fechaIni, LocalDateTime fechaFin) throws MalformedURLException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(byteArrayOutputStream);
        Document document = new Document(new com.itextpdf.kernel.pdf.PdfDocument(writer), PageSize.A4.rotate());

        // Agregar logo al PDF
        String logoPath = "src/main/resources/img/Logo.png";  // Asegúrate de que esta ruta sea correcta
        ImageData imageData = ImageDataFactory.create(logoPath);
        Image logo = new Image(imageData);
        logo.setHorizontalAlignment(HorizontalAlignment.RIGHT);
        document.add(logo);

        // Agregar detalles del reporte al PDF
        document.add(new Paragraph("Reporte de envíos en la simulación").setBold().setFontSize(16));
        document.add(new Paragraph("Inicio: " + fechaIni + " - Fin: " + fechaFin).setBold());

        // Crear una tabla para los detalles de los envíos
        float[] pointColumnWidths = {60F, 60F, 150F, 150F, 120F, 120F, 100F}; // Ancho de las columnas
        Table table = new Table(pointColumnWidths);
        table.setWidth(UnitValue.createPercentValue(100)); // Centrar la tabla

        // Color para las celdas de la cabecera
        Color headerColor = new DeviceRgb(207, 198, 189);

        // Agregar cabecera de la tabla
        table.addHeaderCell(new Cell().add(new Paragraph("ID Envio").setBold().setVerticalAlignment(VerticalAlignment.MIDDLE).setTextAlignment(TextAlignment.CENTER)).setBackgroundColor(headerColor));
        table.addHeaderCell(new Cell().add(new Paragraph("Num. Paquetes").setBold().setVerticalAlignment(VerticalAlignment.MIDDLE).setTextAlignment(TextAlignment.CENTER)).setBackgroundColor(headerColor));
        table.addHeaderCell(new Cell().add(new Paragraph("Hora Salida").setBold().setVerticalAlignment(VerticalAlignment.MIDDLE).setTextAlignment(TextAlignment.CENTER)).setBackgroundColor(headerColor));
        table.addHeaderCell(new Cell().add(new Paragraph("Hora Llegada").setBold().setVerticalAlignment(VerticalAlignment.MIDDLE).setTextAlignment(TextAlignment.CENTER)).setBackgroundColor(headerColor));
        table.addHeaderCell(new Cell().add(new Paragraph("Aeropuerto Origen").setBold().setVerticalAlignment(VerticalAlignment.MIDDLE).setTextAlignment(TextAlignment.CENTER)).setBackgroundColor(headerColor));
        table.addHeaderCell(new Cell().add(new Paragraph("Aeropuerto Destino").setBold().setVerticalAlignment(VerticalAlignment.MIDDLE).setTextAlignment(TextAlignment.CENTER)).setBackgroundColor(headerColor));
        table.addHeaderCell(new Cell().add(new Paragraph("Estado").setBold().setVerticalAlignment(VerticalAlignment.MIDDLE).setTextAlignment(TextAlignment.CENTER)).setBackgroundColor(headerColor));

        // Agregar filas con detalles de los envíos
        for (Envio envio : envios) {
            table.addCell(new Paragraph(String.valueOf(envio.getIdEnvio())).setTextAlignment(TextAlignment.CENTER));
            table.addCell(new Paragraph(String.valueOf(envio.getNumeroPaquetes())).setTextAlignment(TextAlignment.CENTER));
            table.addCell(new Paragraph(envio.getHoraRealSalidaOrigen().toString()).setTextAlignment(TextAlignment.CENTER));
            table.addCell(new Paragraph(envio.getHoraRealLlegadaDestino().toString()).setTextAlignment(TextAlignment.CENTER));
            table.addCell(new Paragraph(envio.getAeropuertoOrigen().getNombre()).setTextAlignment(TextAlignment.CENTER));
            table.addCell(new Paragraph(envio.getAeropuertoDestino().getNombre()).setTextAlignment(TextAlignment.CENTER));

            // Determinar el estado basado en la comparación entre fechaFin y horaRealSalidaOrigen
            String estado = fechaFin.isAfter(envio.getHoraRealLlegadaDestino()) ? "Finalizado" : "Planificado";
            table.addCell(new Paragraph(estado).setBold().setTextAlignment(TextAlignment.CENTER));

        }

        document.add(table);

        document.close();

        return byteArrayOutputStream.toByteArray();
    }
}
