import React, { useContext, useEffect, useState } from 'react'
import './index.css'
import {index as Scale} from './Scale'
import { userContext } from '@context/userContext/userContext'

import {index as BoxRoute} from '@components/RouteBox'
import {index as AirportRoute} from '@components/RouteBox/AirportRoute'

import Back from '@assets/Icons/flecha.png'
import Arrow from '@assets/Icons/next.png'

function index(info) {

  const {setInfoShipment, 
    envios} = useContext(userContext)

  const [currentPackage, setCurrenPackage] = useState(1);
  const [blockedRight, setBlockedRight] = useState(false);
  const [blockedLeft, setBlockedLeft] = useState(false);

  const handleClick = () =>{
    setInfoShipment(false);
  }

  const handleChangePackage = (option) =>{
    if(currentPackage > 1 && option == 'back'){
      setCurrenPackage(currentPackage-1);
    }
    else if(currentPackage < envios.paquetes.length && option == 'next'){
      setCurrenPackage(currentPackage+1);
    }
  }

  useEffect(()=>{
    if(currentPackage==1){
      setBlockedLeft(true)
      setBlockedRight(false)
    }
    else if(currentPackage == envios.paquetes.length ){
      setBlockedLeft(false)
      setBlockedRight(true)
    }
    else{
      setBlockedLeft(false);
      setBlockedRight(false);
    }
  },[currentPackage])

  return (
    <div className='main-resume-shipment'>
        <button className='btnBack' onClick={handleClick}>
          <img className='back-main' src={Back}/>
          <span>Regresar</span>
        </button>
        {/* <h1>Ruta de vuelo</h1> */}
        <div className='identifier'>{`Paquete #${currentPackage}`}</div>
        <div className='route'>
          <BoxRoute>
            {envios.paquetes[currentPackage-1].vuelos.length>0?
            envios.paquetes[currentPackage-1].vuelos.map(vuelo =>(
              <AirportRoute key={envios.paquetes[currentPackage-1].vuelos.idVuelo} 
              vuelo={vuelo} 
              origen={envios.paquetes[currentPackage-1].aeropuertoOrigen.idAeropuerto}
              destino={envios.paquetes[currentPackage-1].aeropuertoDestino.idAeropuerto}
              info={info}/>
            ))
            :
            <div>Sin vuelos programados</div>
            }
            {envios.paquetes[currentPackage-1].vuelos.length>0 && <AirportRoute
              vuelo={envios.paquetes[currentPackage-1].vuelos[envios.paquetes[currentPackage-1].vuelos.length-1]} 
              origen={envios.paquetes[currentPackage-1].aeropuertoOrigen.idAeropuerto}
              destino={envios.paquetes[currentPackage-1].aeropuertoDestino.idAeropuerto}
              final={true}
              info={info}/>
              }
          </BoxRoute>
          {console.log(envios)}
        </div>
        <div className='f-row'>
          <div className='navigation'>
            <button className={`nav back ${blockedLeft?'blocked':''}`} 
              onClick={()=>handleChangePackage('back')}
              disabled={blockedLeft}>
              <img className='go back' src={Arrow}/>
            </button>
            <div className='currentPack'>{currentPackage}</div>
            <button className={`nav next ${blockedRight?'blocked':''}`} 
              onClick={()=>handleChangePackage('next')} 
              disabled={blockedRight}>
              <img className='go next' src={Arrow}/>
            </button>
          </div>
        </div>
    </div>
  )
}

export {index}