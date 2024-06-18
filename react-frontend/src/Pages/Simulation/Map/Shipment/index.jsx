import React, { useEffect, useState } from 'react'
import './index.css'
import {formatDate} from '@utils/Date'
import Arrow from '@assets/Icons/flecha.png'

function index({envio}) {
  const [visible, setVisible] = useState(false);

  useEffect(() => {
    setVisible(true);
  }, []);

  return (
    <div className={`main-row--shipment fade-in ${visible ? 'visible' : ''}`}>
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