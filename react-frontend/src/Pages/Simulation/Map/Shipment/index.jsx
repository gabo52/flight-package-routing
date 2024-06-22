import React, { useEffect, useState } from 'react'
import './index.css'
import {formatDate} from '@utils/Date'
import Arrow from '@assets/Icons/flecha.png'

function index({envio, isNew}) {
  const [visible, setVisible] = useState(false);

  useEffect(() => {
    if (isNew) {
      setVisible(true);
      setTimeout(() => setVisible(false), 1000); // Duración de la animación
    }
  }, [isNew]);

  return (
    <div className={`main-row--shipment ${isNew && visible ? 'visible' : ''}`}>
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