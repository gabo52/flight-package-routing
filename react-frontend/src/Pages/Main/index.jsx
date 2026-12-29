import React, { useState } from 'react'
import './index.css'

import World from '@assets/Icons/mundo.png'
import Tienda from '@assets/Icons/tienda.png'
import Alerta from '@assets/Icons/exclamacion.png'
import Devolucion from '@assets/Icons/devolucion.png'

import {index as Navbar} from './Navbar'
import {index as Rastreo} from './Rastreo'
import { axiosGetRastreo } from '@api/Shipments'

function index() {
  const [numero, setNumero] = useState('');
  const [envio, setEnvio] = useState(null);
  const [aviso, setAviso] = useState('');
  const [buscando, setBuscando] = useState(false);

  const handleSubmit = async (event) => {
    event.preventDefault();
    setEnvio(null);
    if (!numero.trim()) {
      setAviso('Escribe un número de rastreo.');
      return;
    }

    setAviso('');
    setBuscando(true);
    try {
      setEnvio((await axiosGetRastreo(numero.trim())).data);
    } catch (error) {
      if (error.response?.status === 404) {
        setAviso('No hay ningún envío con ese número. Revisa también las mayúsculas y minúsculas.');
      } else {
        console.error(error);
        setAviso('No se pudo consultar el envío. Inténtalo de nuevo.');
      }
    } finally {
      setBuscando(false);
    }
  };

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
            <form className='input-tracking' onSubmit={handleSubmit}>
              <button className='btn-search' disabled={buscando}>{buscando ? 'Buscando…' : 'Buscar'}</button>
              <div className='c-flex'>
                <label htmlFor='numero-rastreo'>N de rastreo</label>
                <input id='numero-rastreo' value={numero} autoComplete='off'
                  onChange={(event) => setNumero(event.target.value)}/>
              </div>
              <span className='aviso' role='status'>{aviso}</span>
            </form>
          </div>
          {envio && <Rastreo envio={envio}/>}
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