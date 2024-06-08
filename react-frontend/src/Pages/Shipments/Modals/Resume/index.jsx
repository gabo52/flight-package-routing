import React from 'react'
import './index.css'
import {index as BoxRoute} from '@components/RouteBox'
import {index as AirportRoute} from '@components/RouteBox/AirportRoute'

function index({setOpenModal}) {

  const handleCloseClick = () =>{
    setOpenModal(false);
  }

  return (
    <div className='main-modal-resume'>
      <button className='close' onClick={handleCloseClick}>x</button>
      <h1 className='title-pack'>Paquete #1</h1>
      <div className='detail section'>
        <div className='label-pack'>DETALLE</div>
        <div className='row'>
          <div className='title'>Número de rastreo:</div>
          <div className='info'>AX1BF5Y</div>
        </div>
        <div className='row'>
          <div className='title'>Id envío:</div>
          <div className='info'>000000000001</div>
        </div>
        <div className='row'>
          <div className='title'>Origen:</div>
          <div className='info'>Lima (GMT -5)</div>
        </div>
        <div className='row'>
          <div className='title'>Destino:</div>
          <div className='info'>Ciudad del Vaticano (GMT +2)</div>
        </div>
      </div>
      <div className='route section'>
        <BoxRoute>
          <AirportRoute/>
        </BoxRoute>
      </div>
    </div>
  )
}

export {index}