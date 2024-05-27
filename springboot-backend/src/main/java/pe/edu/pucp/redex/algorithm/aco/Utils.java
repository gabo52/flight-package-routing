package pe.edu.pucp.redex.algorithm.aco;

import java.time.LocalDateTime;
import java.util.List;

public class Utils {
    public static void imprimirSolucionSolicitudEnvio(SistemaVuelos sistemaVuelos, List<Vuelo> vuelos,int origen,
                                                      int destino, int numPaquetes, LocalDateTime horaDespacho){

        System.out.println("Envio desde "+ sistemaVuelos.getCodigoAeropuerto(origen-1) + " hacia " +
                sistemaVuelos.getCodigoAeropuerto(destino-1));
        System.out.println("------------------------------------------------------------");
        System.out.println("El pedido fue entregado a las oficinas de Redex el " +
                horaDespacho.getDayOfMonth() + "/"+ horaDespacho.getMonthValue() + "/" + horaDespacho.getYear() +
                " a las " + horaDespacho.getHour()+":"+horaDespacho.getMinute());
        System.out.println("------------------------------------------------------------");
        if(vuelos == null){
            System.out.println("No se encontro una solucion");
            System.out.println("============================================================");
            return;
        }



        System.out.println("Ruta de viaje:\n");
        for(Vuelo vuelo: vuelos){
            LocalDateTime horaSalida = vuelo.getHoraSalida();
            LocalDateTime horaLlegada = vuelo.getHoraLlegada();
            System.out.println("Salida: " + horaSalida.getDayOfMonth()+"/"+horaSalida.getMonthValue()+"/"+horaSalida.getYear() +
                    " a las " + horaSalida.getHour() + ":" + horaSalida.getMinute()+ " desde " + sistemaVuelos.getCodigoAeropuerto(vuelo.getOrigen()-1));
            System.out.println("Llegada: " + horaLlegada.getDayOfMonth()+"/"+horaLlegada.getMonthValue()+"/"+horaLlegada.getYear() +
                    " a las " + horaLlegada.getHour() + ":" + horaLlegada.getMinute() + " desde "+ sistemaVuelos.getCodigoAeropuerto(vuelo.getDestino()-1 ));
            System.out.println();
        }
        System.out.println("============================================================");
    }
}
