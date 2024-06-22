import React, { useContext, useState } from 'react'
import './index.css'
import {index as BoxRoute} from '@components/RouteBox'
import {index as AirportRoute} from '@components/RouteBox/AirportRoute'

function index({setOpenModal, envios, idPaquete}) {

  const [currentPackage, setCurrenPackage] = useState(idPaquete);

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

  // console.log(envios)

  return (
    <div className='main-modal-resume'>
      <button className='close' onClick={handleCloseClick}>x</button>
      <h1 className='title-pack'>{`PAQUETE # ${idPaquete}`}</h1>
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
        <BoxRoute>
          {envios.vuelos.length>0?
          envios.vuelos.map(vuelo =>(
            <AirportRoute key={envios.vuelos.idVuelo} 
            vuelo={vuelo} 
            origen={envios.aeropuertoOrigen.idAeropuerto}
            destino={envios.aeropuertoDestino.idAeropuerto}/>
          ))
          :
          <div>Sin vuelos programados</div>
          }
          {envios.vuelos.length>0 && <AirportRoute
            vuelo={envios.vuelos[envios.vuelos.length-1]} 
            origen={envios.aeropuertoOrigen.idAeropuerto}
            destino={envios.aeropuertoDestino.idAeropuerto}
            final={true}/>
            }
        </BoxRoute>
      </div>
    </div>
  )
}

export {index}