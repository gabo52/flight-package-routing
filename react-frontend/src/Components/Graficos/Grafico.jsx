import React from 'react'
import './index.css'

/* Tarjeta de un gráfico, con los mismos datos en una tabla */
export default function Grafico({titulo, subtitulo, columnas, filas, children}) {
  return (
    <figure className='grafico'>
      <h2>{titulo}</h2>
      <p className='subtitulo'>{subtitulo}</p>
      {filas.length === 0 ? <p className='vacio'>No hay datos en este periodo.</p> : (
        <>
          {children}
          <details>
            <summary>Ver como tabla</summary>
            <div className='tabla'>
              <table>
                <thead>
                  <tr>{columnas.map((columna, i) => <th key={columna} className={i ? 'numero' : ''}>{columna}</th>)}</tr>
                </thead>
                <tbody>
                  {filas.map((fila) => (
                    <tr key={fila[0]}>{fila.map((celda, i) => <td key={i} className={i ? 'numero' : ''}>{celda}</td>)}</tr>
                  ))}
                </tbody>
              </table>
            </div>
          </details>
        </>
      )}
    </figure>
  )
}
