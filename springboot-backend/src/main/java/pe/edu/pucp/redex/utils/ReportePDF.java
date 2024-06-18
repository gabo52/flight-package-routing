package pe.edu.pucp.redex.utils;

import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.HorizontalAlignment;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.Paquete;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;

import java.io.ByteArrayOutputStream;
import java.net.MalformedURLException;

public class ReportePDF {
    public static byte[] generarReportePDF(Envio envio) throws MalformedURLException {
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
        document.add(new Paragraph("ID Envio: " + envio.getIdEnvio()));
        document.add(new Paragraph("Numero Tracking: " + envio.getNumeroTracking()));
        document.add(new Paragraph("Numero de Paquetes: " + envio.getNumeroPaquetes()));
        document.add(new Paragraph("Estado: " + envio.getEstado()));
        document.add(new Paragraph("Hora de salida: " + envio.getHoraRealSalidaOrigen()));
        document.add(new Paragraph("Hora de llegada: " + envio.getHoraRealLlegadaDestino()));

        // Agregar detalles de los aeropuertos
        document.add(new Paragraph("Aeropuerto de origen: " + envio.getAeropuertoOrigen().getNombre()));
        document.add(new Paragraph("Aeropuerto de destino: " + envio.getAeropuertoDestino().getNombre()));


        document.add(new Paragraph("Paquetes: ").setBold());
        // Agregar detalles de los paquetes
        for (Paquete paquete : envio.getPaquetes()) {
            document.add(new Paragraph("Paquete ID: " + paquete.getIdPaquete()));
            document.add(new Paragraph("Numero Tracking: " + paquete.getNumeroTracking()));
            document.add(new Paragraph("Estado: " + paquete.getEstado()));
            document.add(new Paragraph("Hora de salida " + paquete.getHoraRealSalidaOrigen()));
            document.add(new Paragraph("Hora de llegada: " + paquete.getHoraRealLlegadaDestino()));
        }
        
        document.close();

        return byteArrayOutputStream.toByteArray();
    }
}
