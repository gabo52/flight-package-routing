package pe.edu.pucp.redex.model;

public class SubRuta {
    private final int idSubRuta;
    private final Aeropuerto aeropuertoOrigen;
    private final Aeropuerto aeropuertoDestino;
    private final boolean activo;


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
}
