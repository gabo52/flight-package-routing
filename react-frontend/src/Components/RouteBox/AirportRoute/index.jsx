import React, { useEffect, useState } from 'react'
import './index.css'
import PointCheck from '@assets/Icons/circulo-status-check.png'
import { extractTime } from '@utils/Date'
import { axiosGetAirports } from '@api/Airports';


function index({vuelo, origen, destino, final=false}) {
  
  const [airport, setAirport] = useState({
    "idAeropuerto":1,
    "horario":"+3",
    "nombre":"Lima"
  });

  // const findAirportById = (id) => {
  //   const air = airports.find((airport) => airport.idAeropuerto == id);
  //   setAirport(air)
  // };


  useEffect(() => {
    axiosGetAirports()
      .then((response) => {
        const origenDestino = final? vuelo.destino:vuelo.origen;
        const air = response.data.find((airport) => airport.idAeropuerto == origenDestino);
        setAirport(air)
      })
      .catch((response) => {
        console.error(response);
      });
  }, []);

  // useEffect(()=>{
  //   const air = airports.find((airport) => airport.idAeropuerto == id);
  //   setAirport(air)
  // },[])


  return (
    <div className='main-airportRoute'>
      <div className='visual-route'>
        <div className={`connect-bar ${origen==vuelo.origen?'origin':''}`}/>
        <img className='point-status' src={PointCheck}/>
        <div className={`connect-bar ${final?'destination':''}`}/>
      </div>
      <div className='name-airport'>
        <span className='city'>{`${airport.nombre} (GMT ${airport.horario})`}</span>
        <div className='r-time'>
          <span className='info'>Hora de llegada </span>
          <span className='info'>{origen==vuelo.origen && extractTime(vuelo.horaLlegada)}</span>
        </div>
        <div className='r-time'>
          <span className='info'>Hora de salida </span>
          <span className='info'>{ final && extractTime(vuelo.horaSalida)}</span>
        </div>
      </div>
      <div className='btn-status'>En curso</div>
    </div>
  )
}

export {index}