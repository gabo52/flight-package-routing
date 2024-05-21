package pe.edu.pucp.redex.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="Continente")
public class Continente {
    @Id
    @Column(name="id_continente")
    private int idContinente  ;
    @Column(name="nombre")
    private String nombre ;
    @Column(name="activo")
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
