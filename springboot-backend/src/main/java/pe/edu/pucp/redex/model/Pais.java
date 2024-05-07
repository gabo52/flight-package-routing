package pe.edu.pucp.redex.model;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Pais {
    @Id
    private int idPais;
    private String nombre;
    @ManyToOne
    @JoinColumn(name = "id_continente")
    private Continente continente;
    private boolean activo;

    public Pais() {

    }

    public void setContinente(Continente continente) {
        this.continente = continente;
    }

    public Pais(int idPais, String nombre, Continente continente, boolean activo) {
        this.idPais = idPais;
        this.nombre = nombre;
        this.continente = continente;
        this.activo = activo;
    }

    public int getIdPais() {
        return idPais;
    }

    public String getNombre() {
        return nombre;
    }

    public Continente getContinente() {
        return continente;
    }

    public boolean isActivo() {
        return activo;
    }
}
