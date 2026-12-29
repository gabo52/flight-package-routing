import React, { useRef, useState } from 'react'
import './index.css'

import World from '@assets/Icons/mundo.png'
import Tienda from '@assets/Icons/tienda.png'
import Alerta from '@assets/Icons/exclamacion.png'

import {index as Navbar} from './Navbar'
import {index as Rastreo} from './Rastreo'
import {index as Ventana} from './Ventana'
import Nosotros from './Informacion/Nosotros'
import Sedes from './Informacion/Sedes'
import Alertas from './Informacion/Alertas'
import { axiosGetRastreo } from '@api/Shipments'

const VENTANAS = {
  nosotros: {titulo: 'Nosotros', Contenido: Nosotros},
  sedes: {titulo: 'Nuestros aeropuertos', Contenido: Sedes},
  alertas: {titulo: 'Alertas de servicio', Contenido: Alertas},
};

function index() {
  const campoRastreo = useRef(null);
  const [ventana, setVentana] = useState(null);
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

  const abierta = VENTANAS[ventana];

  return (
    <div className='main-first'>
      <Navbar onRastreo={() => campoRastreo.current.focus()} onNosotros={() => setVentana('nosotros')}/>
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
                <input id='numero-rastreo' ref={campoRastreo} value={numero} autoComplete='off'
                  onChange={(event) => setNumero(event.target.value)}/>
              </div>
              <span className='aviso' role='status'>{aviso}</span>
            </form>
          </div>
          {envio && <Rastreo envio={envio}/>}
        </div>
        <div className='services'>
          <button className='item' onClick={() => setVentana('sedes')}>
            <img src={Tienda} className='locales' alt=''/>
            <span>Nuestros aeropuertos</span>
          </button>
          <button className='item' onClick={() => setVentana('alertas')}>
            <img src={Alerta} className='alertas' alt=''/>
            <span>Alertas de servicio</span>
          </button>
        </div>
      </div>
      {abierta && (
        <Ventana key={ventana} titulo={abierta.titulo} onCerrar={() => setVentana(null)}>
          <abierta.Contenido/>
        </Ventana>
      )}
    </div>
  )
}

export {index}