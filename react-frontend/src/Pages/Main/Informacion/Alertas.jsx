import React, { useEffect, useState } from 'react'

import { axiosGetCapacityAirportsV2 } from '@api/Airports'
import { axiosGetResumen } from '@api/Statistics'
import { ahoraGMT, formatDate } from '@utils/Date'

// El mismo límite que pinta de rojo un almacén en el mapa
const ALMACEN_LLENO = 0.7;
const DOS_DIAS_EN_MS = 2 * 24 * 60 * 60 * 1000;

const buscarAlertas = (resumen, almacenes) => {
  if (resumen.vuelos === 0) return ['No hay vuelos cargados: no se pueden planificar envíos.'];

  const alertas = almacenes
    .filter((almacen) => almacen.capacidadUsada / almacen.capacidadTotal >= ALMACEN_LLENO)
    .map((almacen) => `El almacén de ${almacen.ciudad} está al ${Math.round(almacen.capacidadUsada / almacen.capacidadTotal * 100)} % de su capacidad.`);
  if (Date.parse(`${resumen.ultimoVuelo}Z`) < Date.now() + DOS_DIAS_EN_MS) {
    alertas.push(`Los vuelos cargados terminan el ${formatDate(resumen.ultimoVuelo)}.`);
  }
  return alertas;
};

export default function Alertas() {
  const [alertas, setAlertas] = useState(null);
  const [error, setError] = useState(false);

  useEffect(() => {
    Promise.all([axiosGetResumen(), axiosGetCapacityAirportsV2(ahoraGMT())])
      .then(([resumen, almacenes]) => setAlertas(buscarAlertas(resumen.data, almacenes.data)))
      .catch((err) => {
        console.error(err);
        setError(true);
      });
  }, []);

  if (error) return <p role='alert'>No se pudo consultar el estado del servicio. Inténtalo de nuevo.</p>;
  if (!alertas) return <p>Cargando…</p>;
  if (alertas.length === 0) return <p>Sin alertas: hay vuelos cargados y sitio en todos los almacenes.</p>;
  return <ul>{alertas.map((alerta) => <li key={alerta}>{alerta}</li>)}</ul>;
}
