import React from 'react'
import './index.css'

function index() {
  return (
    <div className='main-simulation--map'>
      <h2 className='subtitle'>Mapa de simulación</h2>
      <div className='first-detail'>
        <div className='col'>
          <div className='row'>
            <label>Tipo:</label>
            <span>Colapso logístico</span>
          </div>
          <div className='row'>
            <label>Fecha y hora simulada:</label>
            <span>14/04/2024 - 10:20 pm</span>
          </div>
        </div>
        <div className='col'>
          <div className='row'>
            <label className='custom'>Capacidad total:</label>
            <div className='info-cap'>
              <span className='point green'>.</span>
              <span>[0 - 35%]</span>
            </div>
            <div className='info-cap'>
              <span className='point yellow'>.</span>
              <span>[36% - 75%]</span>
            </div>
            <div className='info-cap'>
              <span className='point red'>.</span>
              <span>[76% - 100%]</span>
            </div>
          </div>
        </div>
      </div>
      <div className='content-simulation'>
        <div className='map'>Soy el mapa</div>
        <div className='second-detail'>Información</div>
      </div>
    </div>
  )
}

export {index}