import React from 'react'
import './index.css'
import {formatDate} from '@utils/Date'
import Arrow from '@assets/Icons/flecha.png'

function index({envio}) {
  return (
    <div className='main-row--shipment'>
      <button className='identifier'>{`${envio.codigo} - ${envio.numeroTracking.toUpperCase()}`}</button>
      <div className='f-row airports'>
        <div className='airport origin'>{envio && envio.aeropuertoOrigen?envio.aeropuertoOrigen.codigo:null}</div>
        <img className='arrow' src={Arrow}/>
        <div className='airport destination'>{envio && envio.aeropuertoDestino?envio.aeropuertoDestino.codigo:null}</div>
      </div>
      <div className='f-row info'>
        <span className='pack'>{`Paquetes: ${envio.numeroPaquetes}`}</span>
        <span className='date'>{formatDate(envio.horaCreacion)}</span>
      </div>
    </div>
  )
}

export {index}