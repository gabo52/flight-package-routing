package pe.edu.pucp.redex.algorithm.model;

import pe.edu.pucp.redex.model.SubRuta;

import java.util.ArrayList;

public class Cromosoma {
    private final String codigoOrigen;
    private final String codigoDestino;
    private final double distanciaTotal;
    private final ArrayList<SubRuta> subrutas ;


    public Cromosoma(String codigoOrigen, String codigoDestino, double distanciaTotal) {
        this.codigoOrigen = codigoOrigen;
        this.codigoDestino = codigoDestino;
        this.distanciaTotal = distanciaTotal;
        this.subrutas = new ArrayList<>();
    }
}
