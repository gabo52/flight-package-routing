import React, { useContext, useEffect } from 'react'
import './index.css'
import { useNavigate } from 'react-router-dom'
import { userContext } from '@context/userContext/userContext';
import { axiosGetShipments } from '@api/Shipments';
import { axiosGetAirports } from '@api/Airports';

function index() {
  const navigate = useNavigate();
  const {statusBar, setStatusBar} = useContext(userContext);

  const handleConfirmClick = () =>{
    setStatusBar('resume');
    navigate('/user/shipments/create/resume');
  }

  const handleCancelClick = () =>{
    navigate('/user/shipments');
  }


  // useEffect(()=>{
  //   axiosGetShipments()
  //   .then((response)=>{
  //     console.log(response);
  //   })
  //   .catch((response)=>{
  //     console.error(response);
  //   })
  // },[])

  useEffect(()=>{
    axiosGetAirports()
    .then((response)=>{
      console.log(response);
    })
    .catch((response)=>{
      console.error(response);
    })
  },[])

  return (
    <div className='main-data'>
      <div className='info'>
        <div className='block origin'>
          <span className='title-box'>ORIGEN</span>
          <div className='row'>
            <label>Identificador:</label>
            <input/>
          </div>
          <div className='row'>
            <label>Ciudad:</label>
            <select className="combo-box">
              <option value="opcion1">Opción 1</option>
              <option value="opcion2">Opción 2</option>
              <option value="opcion3">Opción 3</option>
            </select>
          </div>
          <div className='row'>
            <label>Fecha y hora:</label>
            <input type='datetime-local'/>
          </div>
        </div>
        <div className='block destination'>
          <span className='title-box'>DESTINO</span>
          <div className='row'>
            <label>N Tracking:</label>
            <input/>
          </div>
          <div className='row'>
            <label>Ciudad:</label>
            <select className="combo-box">
              <option value="opcion1">Opción 1</option>
              <option value="opcion2">Opción 2</option>
              <option value="opcion3">Opción 3</option>
            </select>
          </div>
          <div className='row'>
            <label>Cantidad:</label>
            <input/>
          </div>
        </div>
      </div>
      <div className='buttons'>
        <button className='create' onClick={handleConfirmClick}>Crear</button>
        <button className='cancel'onClick={handleCancelClick}>Cancelar</button>
      </div>
    </div>
  )
}

export {index}