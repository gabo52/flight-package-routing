package pe.edu.pucp.redex.model;

public class Continente {
    private final int idContinente  ;
    private final String nombre ;
    private final boolean activo;

    public Continente(int idContinente, String nombre, boolean activo) {
        this.idContinente = idContinente;
        this.nombre = nombre;
        this.activo = activo;
    }


    public int getIdContinente() {
        return idContinente;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isActivo() {
        return activo;
    }
}
