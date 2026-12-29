import React, { useEffect, useState } from 'react'

import { axiosGetAirports } from '@api/Airports'

// El archivo de datos los trae como "America-del-Sur"
const nombreContinente = (continente) => continente.replaceAll('-', ' ').replace('America', 'América');

export default function Sedes() {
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

  if (error) return <p role='alert'>No se pudieron consultar los aeropuertos. Inténtalo de nuevo.</p>;
  if (!aeropuertos) return <p>Cargando…</p>;
  if (aeropuertos.length === 0) return <p>Todavía no hay aeropuertos: se cargan junto con los vuelos.</p>;

  const continentes = [...new Set(aeropuertos.map((aeropuerto) => aeropuerto.continente))];
  return continentes.map((continente) => (
    <section key={continente}>
      <h3>{nombreContinente(continente)}</h3>
      <ul className='sedes'>
        {aeropuertos.filter((aeropuerto) => aeropuerto.continente === continente).map((aeropuerto) => (
          <li key={aeropuerto.idAeropuerto}>{`${aeropuerto.nombre}, ${aeropuerto.pais} (${aeropuerto.codigo})`}</li>
        ))}
      </ul>
    </section>
  ));
}
