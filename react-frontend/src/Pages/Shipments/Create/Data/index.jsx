import React, { useContext, useEffect, useState } from 'react'
import './index.css'
import { useNavigate } from 'react-router-dom'
import { userContext } from '@context/userContext/userContext';
import { axiosGetShipments } from '@api/Shipments';
import { axiosPostShipment } from '@api/Shipments';
import { axiosGetAirports } from '@api/Airports';

function index() {
  const navigate = useNavigate();

  //Variables del context
  const {statusBar, setStatusBar,
    envios, setEnvios,
    airports, setAirports
  } = useContext(userContext);
  
  
  const [currentDateTime, setCurrentDateTime] = useState('');

  //Variables para el body
  const [formData, setFormData] = useState({
    tracking: '',
    codigo: '',
    cantPaquetes: '',
    origen: null,
    destino: null,
    currentDateTime:'',
  });

  const handleConfirmClick = () =>{
    const airportOrigin = findAirportById(formData.origen);
    const airportDestination = findAirportById(formData.destino);

    //Se crea el envio
    const body = {
      numeroTracking:formData.tracking, 
      codigo:formData.codigo,
      numeroPaquetes:formData.cantPaquetes,
      aeropuertoOrigen:{idAeropuerto:formData.origen?formData.origen:1},
      aeropuertoDestino:{idAeropuerto:formData.destino?formData.destino:1},
      horaCreacion:formData.currentDateTime,
      horaRealSalidaOrigen:formData.currentDateTime
    }
    console.log(body)
    //Se envia el body
    axiosPostShipment(body)
    .then((response)=>{
      // console.log(response);
      setEnvios(response.data);
    })
    .catch((error)=>{
      console.error(error)
    })

    //Se hace la redirección
    setStatusBar('resume');
    navigate('/user/shipments/create/resume');
  }

  const handleCancelClick = () =>{
    navigate('/user/shipments');
  }

  //Se recuperan los aeropuertos
  useEffect(()=>{
    axiosGetAirports()
    .then((response)=>{
      console.log(response);
      setAirports(response.data);
    })
    .catch((response)=>{
      console.error(response);
    })
    const now = new Date();
    const formattedDateTime = now.toISOString().slice(0, 16); // "YYYY-MM-DDTHH:MM"
    setFormData((prevFormData) => ({
      ...prevFormData,
      currentDateTime: formattedDateTime
    }));
  },[])

  const handleDateTimeChange = (event) => {
    setCurrentDateTime(event.target.value);
  };

  const handleInputChange = (event) => {
    const { name, value } = event.target;
    setFormData((prevFormData) => ({
      ...prevFormData,
      [name]: value
    }));
  };

  const findAirportById = (id) => {
    console.log(id);
    return airports.find((airport) => airport.idAeropuerto === id);
  };

  useEffect(() => {
    if (formData.origen) {
      const airport = findAirportById(formData.origen);
      console.log(airport)
      if (airport) {
        updateDateTimeWithGMT(airport.horario);
      }
    }
  }, [formData.origen]);

  const updateDateTimeWithGMT = (gmt) => {
    const now = new Date();
    const localOffset = now.getTimezoneOffset() * 60000; // Offset in milliseconds
    const gmtOffset = gmt * 3600000; // Convert hours to milliseconds
    const updatedTime = new Date(now.getTime() + localOffset + gmtOffset);
    const formattedDateTime = updatedTime.toISOString().slice(0, 16); // "YYYY-MM-DDTHH:MM"
    setCurrentDateTime(formattedDateTime);
    setFormData((prevFormData) => ({
      ...prevFormData,
      currentDateTime: formattedDateTime
    }));
  }

  return (
    <div className='main-data'>
      <div className='info'>
        <div className='block origin'>
          <span className='title-box'>ORIGEN</span>
          <div className='row'>
            <label>Identificador:</label>
            <input name='codigo' className='read-only' defaultValue={formData.codigo}
            onChange={handleInputChange} readOnly/>
          </div>
          <div className='row'>
            <label>Ciudad:</label>
            <select name='origen' className="combo-box"
            defaultValue={formData.origen?formData.origen.idAeropuerto:1}
            onChange={handleInputChange}
            >
              {airports.map((airport)=>(
                <option key={airport.idAeropuerto} value={airport.idAeropuerto}>
                  {airport.nombre}
                </option>
              ))}
            </select>
          </div>
          <div className='row'>
            <label>Fecha y hora:</label>
            <input name='fechaHora' type='datetime-local' className='read-only' 
            defaultValue={formData.currentDateTime}
            onChange={handleInputChange} readOnly/>
          </div>
        </div>
        <div className='block destination'>
          <span className='title-box'>DESTINO</span>
          <div className='row'>
            <label>N Tracking:</label>
            <input name='tracking' className='read-only' defaultValue={formData.tracking}
            onChange={handleInputChange} readOnly/>
          </div>
          <div className='row'>
            <label>Ciudad:</label>
            <select name='destino' className="combo-box"
            defaultValue={formData.destino?formData.destino.idAeropuerto:1}
            onChange={handleInputChange}
            >
              {airports.map((airport)=>(
                <option key={airport.idAeropuerto} value={airport.idAeropuerto}>
                  {airport.nombre}
                </option>
              ))}
            </select>
          </div>
          <div className='row'>
            <label>Cantidad:</label>
            <input name='cantPaquetes' className='quantity' defaultValue={formData.cantPaquetes}
            onChange={handleInputChange}/>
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