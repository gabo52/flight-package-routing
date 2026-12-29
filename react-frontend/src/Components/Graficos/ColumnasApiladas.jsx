import React, { useState } from 'react'

const ALTO = 200;
const MAXIMO_ETIQUETAS = 8;

// Marcas del eje en números redondos: 0, 5, 10... o 0, 200, 400...
const calcularMarcas = (maximo) => {
  const minimo = Math.max(1, maximo / 5);
  const base = 10 ** Math.floor(Math.log10(minimo));
  const paso = [1, 2, 5, 10].map((n) => n * base).find((n) => n >= minimo);
  return Array.from({ length: Math.ceil(maximo / paso) + 1 }, (_, i) => i * paso);
};

/* series: [{clave, nombre, color}], de abajo arriba. datos: [{etiqueta, detalle, [clave]: número}] */
export default function ColumnasApiladas({series, datos}) {
  const [activa, setActiva] = useState(null);

  const total = (dato) => series.reduce((suma, serie) => suma + dato[serie.clave], 0);
  const marcas = calcularMarcas(Math.max(1, ...datos.map(total)));
  const tope = marcas[marcas.length - 1];
  const cadaCuantas = Math.ceil(datos.length / MAXIMO_ETIQUETAS);

  return (
    <>
      <div className='leyenda'>
        {series.map((serie) => (
          <span key={serie.clave}><i style={{backgroundColor: serie.color}}/>{serie.nombre}</span>
        ))}
      </div>
      <div className='columnas'>
        {marcas.map((marca) => (
          <div className='marca' key={marca} style={{bottom: marca / tope * ALTO}}><span>{marca}</span></div>
        ))}
        <div className='grupo' onMouseLeave={() => setActiva(null)}>
          {datos.map((dato, i) => (
            <div className='columna' key={dato.etiqueta} tabIndex={0} role='img'
              aria-label={`${dato.detalle}: ${series.map((serie) => `${dato[serie.clave]} ${serie.nombre.toLowerCase()}`).join(', ')}`}
              onMouseEnter={() => setActiva(i)} onFocus={() => setActiva(i)} onBlur={() => setActiva(null)}>
              {series.filter((serie) => dato[serie.clave] > 0).map((serie) => (
                <i key={serie.clave} style={{height: Math.max(1, dato[serie.clave] / tope * ALTO), backgroundColor: serie.color}}/>
              ))}
              {i % cadaCuantas === 0 && <span className='etiqueta'>{dato.etiqueta}</span>}
            </div>
          ))}
        </div>
        {activa !== null && datos[activa] && (
          <div className='detalle' style={{
            bottom: Math.min(ALTO - 60, total(datos[activa]) / tope * ALTO) + 8,
            // Se abre hacia el lado con más sitio
            ...(activa < datos.length / 2
              ? {left: `${(activa + 1) / datos.length * 100}%`}
              : {right: `${(datos.length - activa) / datos.length * 100}%`}),
          }}>
            {datos[activa].detalle}
            {series.map((serie) => (
              <div className='fila' key={serie.clave}>
                <span className='trazo' style={{backgroundColor: serie.color}}/>
                <strong>{datos[activa][serie.clave]}</strong>{serie.nombre.toLowerCase()}
              </div>
            ))}
          </div>
        )}
      </div>
    </>
  )
}
