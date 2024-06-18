package pe.edu.pucp.redex.utils;

import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.Paquete;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;

import java.io.ByteArrayOutputStream;
import java.net.MalformedURLException;
import java.time.LocalDateTime;

public class ReportePDF {
    public static byte[] generarReportePDF(Envio envio, LocalDateTime fechaIni, LocalDateTime fechaFin) throws MalformedURLException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(byteArrayOutputStream);
        Document document = new Document(new com.itextpdf.kernel.pdf.PdfDocument(writer));

        // Agregar logo al PDF
        String logoPath = "src/main/resources/img/Logo.png";  // Asegúrate de que esta ruta sea correcta
        ImageData imageData = ImageDataFactory.create(logoPath);
        Image logo = new Image(imageData);
        logo.setHorizontalAlignment(HorizontalAlignment.RIGHT);
        document.add(logo);

        // Agregar detalles del envío al PDF
        document.add(new Paragraph("Último envio planificado en la simulación").setBold().setFontSize(16));
        document.add(new Paragraph("Inicio: " + fechaIni + " - Fin: " + fechaFin).setBold());

        // Crear una tabla para los detalles del envío
        float[] pointColumnWidths = {150F, 350F}; // Ancho de las columnas
        Table table = new Table(pointColumnWidths);

        // Agregar filas con detalles del envío
        table.addCell(new Paragraph("ID Envio").setBold());
        table.addCell(new Paragraph(String.valueOf(envio.getIdEnvio())));

        table.addCell(new Paragraph("Numero Tracking").setBold());
        table.addCell(new Paragraph(envio.getNumeroTracking()));

        table.addCell(new Paragraph("Numero de Paquetes").setBold());
        table.addCell(new Paragraph(String.valueOf(envio.getNumeroPaquetes())));

        table.addCell(new Paragraph("Estado").setBold());
        table.addCell(new Paragraph(envio.getEstado()));

        table.addCell(new Paragraph("Hora de salida").setBold());
        table.addCell(new Paragraph(envio.getHoraRealSalidaOrigen().toString()));

        table.addCell(new Paragraph("Hora de llegada").setBold());
        table.addCell(new Paragraph(envio.getHoraRealLlegadaDestino().toString()));

        table.addCell(new Paragraph("Aeropuerto de origen").setBold());
        table.addCell(new Paragraph(envio.getAeropuertoOrigen().getNombre()));

        table.addCell(new Paragraph("Aeropuerto de destino").setBold());
        table.addCell(new Paragraph(envio.getAeropuertoDestino().getNombre()));

        document.add(table);

        document.add(new Paragraph("Paquetes: ").setBold());

        // Crear una tabla para los paquetes
        Table paquetesTable = new Table(new float[]{150F, 350F});

        for (Paquete paquete : envio.getPaquetes()) {
            paquetesTable.addCell(new Paragraph("Paquete ID").setBold());
            paquetesTable.addCell(new Paragraph(String.valueOf(paquete.getIdPaquete())));

            paquetesTable.addCell(new Paragraph("Numero Tracking").setBold());
            paquetesTable.addCell(new Paragraph(paquete.getNumeroTracking()));

            paquetesTable.addCell(new Paragraph("Estado").setBold());
            paquetesTable.addCell(new Paragraph(paquete.getEstado()));

            paquetesTable.addCell(new Paragraph("Hora de salida").setBold());
            paquetesTable.addCell(new Paragraph(paquete.getHoraRealSalidaOrigen().toString()));

            paquetesTable.addCell(new Paragraph("Hora de llegada").setBold());
            paquetesTable.addCell(new Paragraph(paquete.getHoraRealLlegadaDestino().toString()));
        }

        document.add(paquetesTable);

        document.close();

        return byteArrayOutputStream.toByteArray();
    }
}
