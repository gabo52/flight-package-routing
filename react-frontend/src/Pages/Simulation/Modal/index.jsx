import React from 'react'
import './index.css'

import Close from '@assets/Icons/close.png'

function index({tipo='Semanal', colapsado=false, lastTime, duration, pedidos, setOpenModal}) {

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
            <span>{colapsado?'Colapso':'Finalizado'}</span>
        </div>
        <div className='row'>
            <label>Hora de finalización:</label>
            <span>{lastTime}</span>
        </div>
        <div className='row'>
            <label>Tiempo de duración:</label>
            <span>{duration}</span>
        </div>
        <div className='row'>
            <label>Pedidos finalizados:</label>
            <span>{pedidos}</span>
        </div>
    </div>
  )
}

export {index}