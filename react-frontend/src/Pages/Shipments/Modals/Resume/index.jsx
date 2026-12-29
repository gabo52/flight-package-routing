import React, { useContext, useEffect, useState } from 'react'
import './index.css'
import Ruta from '@components/RouteBox/Ruta'

import Arrow from '@assets/Icons/next.png'

function index({setOpenModal, envios, idPaquete}) {

  const [currentPackage, setCurrenPackage] = useState(idPaquete);
  const [blockedRight, setBlockedRight] = useState(false);
  const [blockedLeft, setBlockedLeft] = useState(false);

  const handleCloseClick = () =>{
    setOpenModal(false);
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
    <div className='main-modal-resume'>
      <button className='close' onClick={handleCloseClick}>x</button>
      <h1 className='title-pack'>{`PAQUETE # ${currentPackage}`}</h1>
      <div className='detail section'>
        <div className='label-pack'>DETALLE</div>
        <div className='row'>
          <div className='title'>Número de rastreo:</div>
          <div className='info'>{envios.numeroTracking?envios.numeroTracking:''}</div>
        </div>
        <div className='row'>
          <div className='title'>Id envío:</div>
          <div className='info'>{envios.idEnvio?envios.idEnvio:''}</div>
        </div>
        <div className='row'>
          <div className='title'>Origen:</div>
          <div className='info'>{`${envios.aeropuertoOrigen.nombre} (GMT ${envios.aeropuertoOrigen.horario})`}</div>
        </div>
        <div className='row'>
          <div className='title'>Destino:</div>
          <div className='info'>{`${envios.aeropuertoDestino.nombre} (GMT ${envios.aeropuertoDestino.horario})`}</div>
        </div>
      </div>
      <div className='route section'>
        <Ruta vuelos={envios.paquetes[currentPackage-1].vuelos}/>
      </div>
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
  )
}

export {index}