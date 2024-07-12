import React, { useEffect, useState } from 'react'
import './index.css'
import PointCheck from '@assets/Icons/circulo-status-check.png'
import PointCheckGray from '@assets/Icons/circulo-gris.png'
import { extractTimeGMT } from '@utils/Date'
import { axiosGetAirports } from '@api/Airports';


function index({vuelo, origen, destino, final=false, info=false}) {
  const [airport, setAirport] = useState({
    "idAeropuerto":1,
    "horario":"+3",
    "nombre":"Lima"
  });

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

  const handleStatus = () => {
    if (vuelo.estado!='En Curso' && vuelo.estado!='finalizado') {
      return <img className='point-status' src={PointCheckGray} alt='Status Gray' />;
    } else {
      return <img className='point-status' src={PointCheck} alt='Status Check' />;
    }
  };

  return (
    <div className={`main-airportRoute ${vuelo.estado!='En Curso' && vuelo.estado!='finalizado'?'block':''}`}>
      <div className='visual-route'>
        <div className={`connect-bar ${origen==vuelo.origen && !final?'origin':''}`}/>
        {/* <img className='point-status' src={handleStatus}/> */}
        {handleStatus()}
        <div className={`connect-bar ${final?'destination':''}`}/>
      </div>
      <div className={`name-airport ${info?'info':''}`}>
        <span className='city'>{`${airport.nombre} (GMT ${airport.horario})`}</span>
        {origen!=vuelo.origen || final?
        <div className={`r-time`}>
          <span className='info'>Hora de llegada </span>
          <span className='info'>{extractTimeGMT(vuelo.horaLlegada, airport.horario)}</span>
          {/* <span className='info'>{extractTime(hini)}</span> */}
        </div>
        :
        <></>
        }
        {
          !final?
          <div className={`r-time`}>
            <span className='info'>Hora de salida </span>
            <span className='info'>{extractTimeGMT(vuelo.horaSalida, airport.horario)}</span>
            {/* <span className='info'>{extractTime(hfin)}</span> */}
          </div>
          :
          <></>
        }
      </div>
      <div className={`btn-status ${vuelo.estado=='En Curso' 
        //  || (vuelo.estado=='Confirmado' && origen==vuelo.origen && !final)?'current':''
        } ${info?'info':''}`}>En curso</div>
    </div>
  )
}

export {index}