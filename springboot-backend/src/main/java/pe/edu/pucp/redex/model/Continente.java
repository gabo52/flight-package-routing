package pe.edu.pucp.redex.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Continente {
    @Id
    private int idContinente  ;
    private String nombre ;
    private boolean activo;

    public Continente(int idContinente, String nombre, boolean activo) {
        this.idContinente = idContinente;
        this.nombre = nombre;
        this.activo = activo;
    }

    public Continente() {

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
