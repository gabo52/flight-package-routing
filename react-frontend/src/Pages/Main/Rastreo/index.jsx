import React from 'react'
import './index.css'

import { formatDate, extractTime } from '@utils/Date'

const ESTADOS = {
  'Pendiente': 'Todavía no tiene vuelos asignados.',
  'Rechazado': 'No se encontraron vuelos con espacio que lleguen a tiempo.',
}

const fechaHora = (iso) => `${formatDate(iso)} ${extractTime(iso)}`;

const paquetes = (cantidad) => `${cantidad} ${cantidad === 1 ? 'paquete' : 'paquetes'}`;

function index({envio}) {
  const {numeroTracking, estado, numeroPaquetes, origen, destino, salida, llegada, rutas} = envio;

  return (
    <div className='rastreo-resultado'>
      <div className='cabecera'>
        <h2>{`${origen.nombre} → ${destino.nombre}`}</h2>
        <span className={`estado ${estado === 'Rechazado' ? 'mal' : ''}`}>{estado}</span>
      </div>
      <p>{`Envío ${numeroTracking} · ${paquetes(numeroPaquetes)}`}</p>
      <p>
        {`Fecha del envío: ${fechaHora(salida)}`}
        {llegada && ` · Llegada: ${fechaHora(llegada)}`}
        {' (GMT)'}
      </p>
      {ESTADOS[estado] && <p>{ESTADOS[estado]}</p>}
      {rutas.map((ruta, i) => (
        <div className='ruta' key={i}>
          <h3>{rutas.length > 1 ? `${paquetes(ruta.paquetes)}: ${ruta.ubicacion}` : ruta.ubicacion}</h3>
          <ol>
            {ruta.vuelos.map((vuelo) => (
              <li key={vuelo.salida}>
                <span className='tramo'>{`${vuelo.origen.nombre} (${vuelo.origen.codigo}) → ${vuelo.destino.nombre} (${vuelo.destino.codigo})`}</span>
                <span>{`${fechaHora(vuelo.salida)} – ${fechaHora(vuelo.llegada)}`}</span>
              </li>
            ))}
          </ol>
        </div>
      ))}
    </div>
  )
}

export {index}
