package pe.edu.pucp.redex.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Ciudad {
    @Id
    private int idCiudad;
    private String nombre;
    private String nombreCorto;

    @ManyToOne
    @JoinColumn(name = "id_pais")
    private Pais pais;
    @ManyToOne
    @JoinColumn(name = "id_continente")
    private Continente continente;
    private boolean activo;

    public void setContinente(Continente continente) {
        this.continente = continente;
    }

    public void setPais(Pais pais) {
        this.pais = pais;
    }

    public Ciudad(int idCiudad, String nombre, String nombreCorto, Pais pais, Continente continente, boolean activo) {
        this.idCiudad = idCiudad;
        this.nombre = nombre;
        this.nombreCorto = nombreCorto;
        this.pais = pais;
        this.continente = continente;
        this.activo = activo;
    }

    public Ciudad() {

    }

    public int getIdCiudad() {
        return idCiudad;
    }

    public String getNombre() {
        return nombre;
    }

    public String getNombreCorto() {
        return nombreCorto;
    }

    public boolean isActivo() {
        return activo;
    }

    public Continente getContinente() {
        return continente;
    }

    public Pais getPais() {
        return pais;
    }
}
