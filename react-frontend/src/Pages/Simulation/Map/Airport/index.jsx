import React, { useEffect } from 'react'
import './index.css'
import YellowPoint from '@assets/Icons/point-yellow.png'
import GreenPoint from '@assets/Icons/point-green.png'
import RedPoint from '@assets/Icons/point-green.png'


function index({aeropuerto}) {
  let nivelCarga = GreenPoint;

  //Actualizar el color de las capacidades de aeropuertos
  useEffect(()=>{
    let porcentaje = aeropuerto.capacidadUsada/aeropuerto.capacidadTotal
    if(porcentaje<0.35){
      nivelCarga = GreenPoint;
    }
    else if(porcentaje< 0.75){
      nivelCarga = YellowPoint;
    }
    else{
      nivelCarga = RedPoint;
    }
  },[])

  return (
    <div className='main-row--airport'>
      <div className='row-airport'>
        <img src={nivelCarga}/>
        <span>{`${aeropuerto.ciudad}`}</span>
      </div>
      <span className='capacity'>{`${aeropuerto.capacidadUsada} / ${aeropuerto.capacidadTotal}`}</span>
    </div>
  )
}

export {index}