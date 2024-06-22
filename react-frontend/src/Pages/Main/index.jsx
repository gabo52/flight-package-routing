import React from 'react'
import './index.css'

import World from '@assets/Icons/mundo.png'
import Tienda from '@assets/Icons/tienda.png'
import Alerta from '@assets/Icons/exclamacion.png'
import Devolucion from '@assets/Icons/devolucion.png'

import {index as Navbar} from './Navbar'

function index() {
  return (
    <div className='main-first'>
      <Navbar/>
      <div className='info'>
        <div className='tracking'>
          <div className='block-tracking'>
            <div className='logo'>
              <img src={World} className='logo-world' alt='logo mundo'/>
              <span>Realiza tu seguimiento</span>
            </div>
            <div className='input-tracking'>
              <button className='btn-search'>Buscar</button>
              <div className='c-flex'>
                <label>N de rastreo</label>
                <input/>
              </div>
              <div className='c-flex'>
                <label className='cod'>Código</label>
                <input className='cod'/>
              </div>
            </div>
          </div>
        </div>
        <div className='services'>
          <div className='item'>
            <img src={Tienda} className='locales'/>
            <span>Locales y horarios de oficina</span>
          </div>
          <div className='item'>
            <img src={Alerta} className='alertas'/>
            <span>Alertas de servicio</span>
          </div>
          <div className='item'>
            <img src={Devolucion} className='locales'/>
            <span>Devolución de paquetes</span>
          </div>
        </div>
      </div>
    </div>
  )
}

export {index}