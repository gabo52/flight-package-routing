import React, { useEffect, useState } from 'react'
import './index.css'
import MapView from "@components/MapView/MapView";
import { useLocation, useNavigate } from 'react-router-dom/dist';
import InformationIcon from '@assets/Icons/information.png';
import {index as Box} from './Box';
import {index as AirportRow} from './Airport';
import {index as ShipmentRow} from './Shipment';

function index() {

  const valido = useLocation();
  const navigate = useNavigate();

  useEffect(()=>{
    //Validación para que la pagina sea accedida solo por el botón
    if(!valido || !valido.state || !valido.state.open){
      navigate('/notfound');
    }
  },[])

  const [show, setShow] = useState(false);

  const hadleClickInformation = () =>{
    setShow(!show);
  }

  return (
    <div className='main-simulation--map'>
      <h2 className='subtitle'>Mapa de simulación</h2>
      <div className='first-detail'>
        <div className='col'>
          <div className='row'>
            <label>Tipo:</label>
            <span>Colapso logístico</span>
          </div>
          <div className='row'>
            <label>Fecha y hora simulada:</label>
            <span>14/04/2024 - 10:20 pm</span>
          </div>
        </div>
        <div className='col'>
          <div className='row capacity'>
            <label className='custom'>Capacidad total:</label>
            <div className='info-cap'>
              <span className='point green'>.</span>
              <span>[0 - 35%]</span>
            </div>
            <div className='info-cap'>
              <span className='point yellow'>.</span>
              <span>[36% - 75%]</span>
            </div>
            <div className='info-cap'>
              <span className='point red'>.</span>
              <span>[76% - 100%]</span>
            </div>
          </div>
        </div>
        <div className='col'>
          <button className='info-bar' onClick={hadleClickInformation}>
            <span>Información</span>
            <img className='icon-inf' src={InformationIcon} alt='information icon'/>
          </button>
        </div>
      </div>
      <div className='content-simulation'>
        <div className='map'>
          <MapView
            longitudOrigen={-0.12574}
            latitudOrigen={51.50853}
            longitudDestino={-75.015152}
            latitudDestino={-9.189967}
            tiempo={15000}
          />
        </div>
        <div className={`information-map ${show? 'show':''}`}>
          <div className='bloque aeropuertos'>
            <h3>Aeropuertos</h3>
            <Box>
              <AirportRow/>
              <AirportRow/>
              <AirportRow/>
              <AirportRow/>
              <AirportRow/>
              <AirportRow/>
            </Box>
          </div>
          <div className='bloque envios'>
            <h3>Envios</h3>
            <Box>
              <ShipmentRow/>
              <ShipmentRow/>
              <ShipmentRow/>
              <ShipmentRow/>
              <ShipmentRow/>
              <ShipmentRow/>
            </Box>
            
          </div>
        </div>
        {/* <div className='second-detail'>Información</div> */}
      </div>
    </div>
  )
}

export {index}