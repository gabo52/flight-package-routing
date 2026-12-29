package pe.edu.pucp.redex.model;

/** Por qué no se pudo planificar un envío. Solo la falta de espacio es un colapso. */
public enum MotivoRechazo {
    /** Hay vuelos que llegarían a tiempo, pero ellos o los almacenes están llenos. */
    SIN_ESPACIO,
    /** Ningún vuelo cargado llega a tiempo, aunque todos fueran vacíos. */
    SIN_VUELOS
}
