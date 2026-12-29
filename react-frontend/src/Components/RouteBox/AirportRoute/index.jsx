import React from 'react'
import './index.css'
import PointCheck from '@assets/Icons/circulo-status-check.png'
import PointCheckGray from '@assets/Icons/circulo-gris.png'
import { extractTimeGMT } from '@utils/Date'

/* Una parada de la ruta, con sus horas locales. La primera no tiene llegada y la última no tiene salida */
function index({aeropuerto, llegada, salida, estado, info=false}) {
  const iniciado = estado === 'En Curso' || estado === 'finalizado';
  // Un aeropuerto desactivado no viene en la lista
  const nombre = aeropuerto ? `${aeropuerto.nombre} (GMT ${aeropuerto.horario})` : 'Aeropuerto desactivado (GMT)';
  const horario = aeropuerto?.horario ?? 0;

  return (
    <div className={`main-airportRoute ${iniciado?'':'block'}`}>
      <div className='visual-route'>
        <div className={`connect-bar ${llegada?'':'origin'}`}/>
        <img className='point-status' src={iniciado?PointCheck:PointCheckGray} alt=''/>
        <div className={`connect-bar ${salida?'':'destination'}`}/>
      </div>
      <div className={`name-airport ${info?'info':''}`}>
        <span className='city'>{nombre}</span>
        {llegada && <div className='r-time'>
          <span className='info'>Hora de llegada </span>
          <span className='info'>{extractTimeGMT(llegada, horario)}</span>
        </div>}
        {salida && <div className='r-time'>
          <span className='info'>Hora de salida </span>
          <span className='info'>{extractTimeGMT(salida, horario)}</span>
        </div>}
      </div>
      <div className={`btn-status ${estado=='En Curso'?'current':''} ${info?'info':''}`}>En curso</div>
    </div>
  )
}

export {index}
