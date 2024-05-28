import React from 'react'
import './index.css'
import {index as Scale} from './Scale'

function index() {
  return (
    <div className='main-resume-shipment'>
        <button>Regresar</button>
        <h1>Ruta de vuelo</h1>
        <div className='identifier'>AX1B0L01 - 00000001</div>
        <div className='f-row'>
            <span>Paquete</span>
            <div>1 de 10</div>
        </div>
        <div className='route'>
            <Scale/>
            <Scale/>
            <Scale/>
        </div>
    </div>
  )
}

export {index}