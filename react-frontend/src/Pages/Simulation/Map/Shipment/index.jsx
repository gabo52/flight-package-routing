import React from 'react'
import './index.css'

function index() {
  return (
    <div className='main-row--shipment'>
      <button className='identifier'>AX1B0L01 - 00000001</button>
      <div className='f-row airports'>
        <div className='airport origin'>LIMA</div>
        <div>{'->'}</div>
        <div className='airport destination'>SDCH</div>
      </div>
      <div className='f-row info'>
        <span className='pack'>Paquetes: 10</span>
        <span className='date'>10/04/2024</span>
      </div>
    </div>
  )
}

export {index}