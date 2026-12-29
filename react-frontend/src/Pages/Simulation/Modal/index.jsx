import React from 'react'
import './index.css'

import Close from '@assets/Icons/close.png'
import { explicarRechazo } from '@utils/rechazo'

const ESTADOS = {
    SIN_ESPACIO: 'Colapso',
    SIN_VUELOS: 'Detenida, sin colapso',
    SIN_COMPROBAR: 'Sin comprobar',
};

function index({tipo='Semanal', motivoRechazo=null, lastTime, duration, entregados, setOpenModal}) {

    const handleClick = () =>{
        setOpenModal(false)
    }

  return (
    <div className='end-simulation'>
        <button className='close' onClick={handleClick}>
            <img className='x' src={Close}/>
        </button>
        <h1>DETALLE FINAL</h1>
        <div className='row'>
            <label>Tipo de simulación:</label>
            <span>{tipo.toUpperCase()}</span>
        </div>
        <div className='row'>
            <label>Estado:</label>
            <span>{ESTADOS[motivoRechazo] ?? 'Finalizado'}</span>
        </div>
        {motivoRechazo && <div className='row'>
            <label>Motivo:</label>
            <span>{motivoRechazo === 'SIN_COMPROBAR'
                ? 'El servidor no respondió: puede haber envíos sin planificar.' : explicarRechazo(motivoRechazo)}</span>
        </div>}
        <div className='row'>
            <label>Hora de finalización:</label>
            <span>{lastTime}</span>
        </div>
        <div className='row'>
            <label>Tiempo de duración:</label>
            <span>{duration}</span>
        </div>
        <div className='row'>
            <label>Envíos entregados:</label>
            <span>{entregados ?? 'No disponible'}</span>
        </div>
    </div>
  )
}

export {index}