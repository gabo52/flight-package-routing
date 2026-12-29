import React, { useState } from 'react'

/* datos: [{nombre, valor, texto, detalle}]. Sin tope, la barra más larga ocupa todo el ancho */
export default function BarrasHorizontales({datos, tope}) {
  const [activa, setActiva] = useState(null);
  const maximo = tope ?? Math.max(1, ...datos.map((dato) => dato.valor));

  return (
    <div className='barras' onMouseLeave={() => setActiva(null)}>
      {datos.map((dato, i) => (
        <div className='fila-barra' key={dato.nombre} tabIndex={0} role='img' aria-label={`${dato.nombre}: ${dato.detalle}`}
          onMouseEnter={() => setActiva(i)} onFocus={() => setActiva(i)} onBlur={() => setActiva(null)}>
          <span className='nombre'>{dato.nombre}</span>
          <span className='pista'>
            <i style={{width: `${dato.valor / maximo * 100}%`}}/>
            <span className='valor'>{dato.texto ?? dato.valor}</span>
          </span>
          {activa === i && <div className='detalle' style={{right: 0}}><strong>{dato.detalle}</strong></div>}
        </div>
      ))}
    </div>
  )
}
