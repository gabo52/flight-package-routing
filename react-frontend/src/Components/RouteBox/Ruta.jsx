import React, { useEffect, useState } from 'react'
import { index as RouteBox } from './index'
import { index as AirportRoute } from './AirportRoute'
import { axiosGetAirports } from '@api/Airports'

/* Aeropuertos por los que pasa un paquete: a cada uno se llega con un vuelo y se sale con el siguiente */
const calcularParadas = (vuelos) => {
  const ordenados = [...vuelos].sort((a, b) => a.horaSalida.localeCompare(b.horaSalida));
  return [
    ...ordenados.map((vuelo, i) => ({
      idAeropuerto: vuelo.origen,
      llegada: ordenados[i - 1]?.horaLlegada,
      salida: vuelo.horaSalida,
      estado: vuelo.estado,
    })),
    ...ordenados.slice(-1).map((vuelo) => ({
      idAeropuerto: vuelo.destino,
      llegada: vuelo.horaLlegada,
      estado: vuelo.estado,
    })),
  ];
};

export default function Ruta({vuelos, info=false}) {
  const [aeropuertos, setAeropuertos] = useState(null);
  const [error, setError] = useState(false);

  useEffect(() => {
    axiosGetAirports()
      .then((respuesta) => setAeropuertos(respuesta.data))
      .catch((err) => {
        console.error(err);
        setError(true);
      });
  }, []);

  if (!vuelos || vuelos.length === 0) return <RouteBox><div>Sin vuelos programados</div></RouteBox>;
  if (error) return <RouteBox><div role='alert'>No se pudo consultar la ruta. Inténtalo de nuevo.</div></RouteBox>;
  if (!aeropuertos) return <RouteBox><div>Cargando…</div></RouteBox>;

  return (
    <RouteBox>
      {calcularParadas(vuelos).map((parada) => (
        <AirportRoute key={parada.idAeropuerto} info={info} {...parada}
          aeropuerto={aeropuertos.find((aeropuerto) => aeropuerto.idAeropuerto === parada.idAeropuerto)}/>
      ))}
    </RouteBox>
  )
}
