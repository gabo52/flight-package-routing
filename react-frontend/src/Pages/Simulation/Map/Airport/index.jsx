import React, { useEffect } from 'react'
import './index.css'
import YellowPoint from '@assets/Icons/point-yellow.png'
import GreenPoint from '@assets/Icons/point-green.png'
import RedPoint from '@assets/Icons/circulo-rojo.png';

function getNivelCargaIcon(capacidadTotalDisponible, capacidadTotal) {
  const porcentaje = (capacidadTotalDisponible / capacidadTotal);
  if (porcentaje < 0.35) {
    return GreenPoint;
  } else if (porcentaje < 0.75) {
    return YellowPoint;
  } else {
    return RedPoint;
  }
}

function index({aeropuerto}) {
  return (
    <div className='main-row--airport'>
      <div className='row-airport'>
        <img src={getNivelCargaIcon(aeropuerto.capacidadUsada, aeropuerto.capacidadTotal)}/>
        <span>{`${aeropuerto.ciudad}`}</span>
      </div>
      <span className='capacity'>{`${aeropuerto.capacidadUsada} / ${aeropuerto.capacidadTotal}`}</span>
    </div>
  )
}

export {index}