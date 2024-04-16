package pe.edu.pucp.redex.model;

public class Continente {
    private int idContinente  ;
    private String nombre ;
    private boolean activo;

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
