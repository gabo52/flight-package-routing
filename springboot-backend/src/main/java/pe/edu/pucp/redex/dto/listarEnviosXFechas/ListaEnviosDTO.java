package pe.edu.pucp.redex.dto.listarEnviosXFechas;

import pe.edu.pucp.redex.dto.AeropuertoDTO;
import pe.edu.pucp.redex.model.Paquete;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ListaEnviosDTO {
    private int idEnvio;
    private String numeroTracking;
    private String codigo;
    private int numeroPaquetes;
    private AeropuertoNombreCodigoDTO aeropuertoOrigen;
    private AeropuertoNombreCodigoDTO aeropuertoDestino;
    private LocalDateTime horaCreacion;
    private List<Paquete> paquetes;

    public int getIdEnvio() {
        return idEnvio;
    }

    public List<Paquete> getPaquetes() {
        return paquetes;
    }

    public void setPaquetes(List<Paquete> paquetes) {
        this.paquetes = paquetes;
    }

    public void setIdEnvio(int idEnvio) {
        this.idEnvio = idEnvio;
    }

    public String getNumeroTracking() {
        return numeroTracking;
    }

    public void setNumeroTracking(String numeroTracking) {
        this.numeroTracking = numeroTracking;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public int getNumeroPaquetes() {
        return numeroPaquetes;
    }

    public void setNumeroPaquetes(int numeroPaquetes) {
        this.numeroPaquetes = numeroPaquetes;
    }

    public AeropuertoNombreCodigoDTO getAeropuertoOrigen() {
        return aeropuertoOrigen;
    }

    public void setAeropuertoOrigen(AeropuertoNombreCodigoDTO aeropuertoOrigen) {
        this.aeropuertoOrigen = aeropuertoOrigen;
    }

    public AeropuertoNombreCodigoDTO getAeropuertoDestino() {
        return aeropuertoDestino;
    }

    public void setAeropuertoDestino(AeropuertoNombreCodigoDTO aeropuertoDestino) {
        this.aeropuertoDestino = aeropuertoDestino;
    }

    public LocalDateTime getHoraCreacion() {
        return horaCreacion;
    }

    public void setHoraCreacion(LocalDateTime horaCreacion) {
        this.horaCreacion = horaCreacion;
    }
}
