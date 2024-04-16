package pe.edu.pucp.redex.model;

import pe.edu.pucp.redex.model.SubRuta;

import java.util.ArrayList;

public class Cromosoma {
    private String codigoOrigen;
    private String codigoDestino;
    private double distanciaTotal;
    private ArrayList<SubRuta> subrutas ;



    public Cromosoma() {
        this.codigoOrigen = "";
        this.codigoDestino = "";
        this.distanciaTotal = 0;
        this.subrutas = new ArrayList<>();
    }
    public Cromosoma(String codigoOrigen, String codigoDestino, double distanciaTotal) {
        this.codigoOrigen = codigoOrigen;
        this.codigoDestino = codigoDestino;
        this.distanciaTotal = distanciaTotal;
        this.subrutas = new ArrayList<>();
    }

    public String getCodigoOrigen() {
        return codigoOrigen;
    }

    public String getCodigoDestino() {
        return codigoDestino;
    }

    public double getDistanciaTotal() {
        return distanciaTotal;
    }

    public ArrayList<SubRuta> getSubrutas() {
        return subrutas;
    }

    public void setCodigoOrigen(String codigoOrigen) {
        this.codigoOrigen = codigoOrigen;
    }

    public void setCodigoDestino(String codigoDestino) {
        this.codigoDestino = codigoDestino;
    }

    public void setDistanciaTotal(double distanciaTotal) {
        this.distanciaTotal = distanciaTotal;
    }

    public void setSubrutas(ArrayList<SubRuta> subrutas) {
        this.subrutas = subrutas;
    }
}
