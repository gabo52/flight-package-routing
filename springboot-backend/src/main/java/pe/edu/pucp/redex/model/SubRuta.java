package pe.edu.pucp.redex.model;

public class SubRuta {
    private int idSubRuta;
    private Aeropuerto aeropuertoOrigen;
    private Aeropuerto aeropuertoDestino;
    private boolean activo;


    public SubRuta() {
        this.idSubRuta = -1;
        this.aeropuertoOrigen = null;
        this.aeropuertoDestino = null;
        this.activo = true;
    }
    public SubRuta(int idSubRuta, Aeropuerto aeropuertoOrigen, Aeropuerto aeropuertoDestino, boolean activo) {
        this.idSubRuta = idSubRuta;
        this.aeropuertoOrigen = aeropuertoOrigen;
        this.aeropuertoDestino = aeropuertoDestino;
        this.activo = activo;
    }

    public int getIdSubRuta() {
        return idSubRuta;
    }

    public Aeropuerto getAeropuertoOrigen() {
        return aeropuertoOrigen;
    }

    public Aeropuerto getAeropuertoDestino() {
        return aeropuertoDestino;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setIdSubRuta(int idSubRuta) {
        this.idSubRuta = idSubRuta;
    }

    public void setAeropuertoOrigen(Aeropuerto aeropuertoOrigen) {
        this.aeropuertoOrigen = aeropuertoOrigen;
    }

    public void setAeropuertoDestino(Aeropuerto aeropuertoDestino) {
        this.aeropuertoDestino = aeropuertoDestino;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
