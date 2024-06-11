package pe.edu.pucp.redex.dto.Paquetes;

import java.time.LocalDateTime;

public class PaqueteDTO {
    private int idPaquete;
    private String numeroTracking;
    private String origen;
    private String destino;
    private String numeroTraking;
    private LocalDateTime horaCreacion;

    private int idEnvio;



    public PaqueteDTO(int idPaquete, String numeroTracking, String origen, String destino, String numeroTraking, LocalDateTime horaCreacion, int idEnvio) {
        this.idPaquete = idPaquete;
        this.numeroTracking = numeroTracking;
        this.origen = origen;
        this.destino = destino;
        this.numeroTraking = numeroTraking;
        this.horaCreacion = horaCreacion;
        this.idEnvio = idEnvio;
    }


    public int getIdPaquete() {
        return idPaquete;
    }

    public void setIdPaquete(int idPaquete) {
        this.idPaquete = idPaquete;
    }

    public String getNumeroTracking() {
        return numeroTracking;
    }

    public void setNumeroTracking(String numeroTracking) {
        this.numeroTracking = numeroTracking;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public String getNumeroTraking() {
        return numeroTraking;
    }

    public void setNumeroTraking(String numeroTraking) {
        this.numeroTraking = numeroTraking;
    }

    public LocalDateTime getHoraCreacion() {
        return horaCreacion;
    }

    public void setHoraCreacion(LocalDateTime horaCreacion) {
        this.horaCreacion = horaCreacion;
    }

    public int getIdEnvio() {
        return idEnvio;
    }

    public void setIdEnvio(int idEnvio) {
        this.idEnvio = idEnvio;
    }
}
