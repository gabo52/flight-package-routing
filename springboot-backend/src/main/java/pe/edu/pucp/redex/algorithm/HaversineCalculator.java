package pe.edu.pucp.redex.algorithm;

public class HaversineCalculator {
    private static final double RADIO_TIERRA_KM = 6371.0; // Radio de la Tierra en kilómetro

    /**
     * Calcula la distancia entre dos puntos en la superficie de la Tierra usando la fórmula de Haversine.
     *
     * @param lat1 Latitud del primer punto en grados.
     * @param lon1 Longitud del primer punto en grados.
     * @param lat2 Latitud del segundo punto en grados.
     * @param lon2 Longitud del segundo punto en grados.
     * @return Distancia entre los dos puntos en kilómetros.
     */
    public static double calcularDistanciaHaversine(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        lat1 = Math.toRadians(lat1);
        lat2 = Math.toRadians(lat2);

        double a = haversin(dLat) + Math.cos(lat1) * Math.cos(lat2) * haversin(dLon);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return RADIO_TIERRA_KM * c;
    }

    /**
     * Implementación de la función Haversine.
     *
     * @param valor El valor para calcular el Haversine.
     * @return El resultado del cálculo Haversine.
     */
    public static double haversin(double valor) {
        return Math.pow(Math.sin(valor / 2), 2);
    }
}
