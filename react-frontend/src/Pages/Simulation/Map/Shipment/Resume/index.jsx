import React, { useContext, useEffect, useState } from 'react'
import './index.css'
import {index as Scale} from './Scale'
import { userContext } from '@context/userContext/userContext'

import Ruta from '@components/RouteBox/Ruta'

import Back from '@assets/Icons/flecha.png'
import Arrow from '@assets/Icons/next.png'

function index() {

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
          <Ruta vuelos={envios.paquetes[currentPackage-1].vuelos} info/>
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