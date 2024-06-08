import React, { useEffect, useState } from "react";
import "./index.css";
import MapView from "@components/MapView/MapView";
import { useLocation, useNavigate } from "react-router-dom/dist";
import InformationIcon from "@assets/Icons/information.png";
import { index as Box } from "./Box";
import { index as AirportRow } from "./Airport";
import { index as ShipmentRow } from "./Shipment";
import axios from "axios";
import { axiosGetCapacityAirports } from "@api/Airports";
import { axiosGetShipmentsUntil } from "@api/Shipments";

function index() {
  const valido = useLocation();
  const navigate = useNavigate();

  // Validación para acceder a la pantalla
  useEffect(() => {
    if (!valido || !valido.state || !valido.state.open) {
      navigate("/notfound");
    }
  }, []);

  const initialSimulatedTime = new Date('2023-01-01T00:00:00');
  const [simulatedTime, setSimulatedTime] = useState(initialSimulatedTime);
  const [intervalId, setIntervalId] = useState(null);
  const [simulatedElapsedSeconds, setSimulatedElapsedSeconds] = useState(0);

  const startSimulation = () => {
    if (intervalId) return; // Evitar múltiples intervalos

    const id = setInterval(() => {
      setSimulatedTime(prevTime => {
        const newTime = new Date(prevTime.getTime() + 1000); // Avanza 1 segundo simulado por cada iteración
        setSimulatedElapsedSeconds(prevElapsed => prevElapsed + 1); // Incrementa el tiempo simulado transcurrido
        return newTime;
      });
    }, 100); // Actualiza cada 100ms (10 veces más rápido)

    setIntervalId(id);
  };

  const stopSimulation = () => {
    if (intervalId) {
      clearInterval(intervalId);
      setIntervalId(null);
    }
  };

  const [show, setShow] = useState(false);
  const [hini, setHini] = useState('');
  const [capacidadAeropuertos, setCapacidadAeropuertos] = useState([]);
  const [envios, setEnvios] = useState([]);

  const fetchData = (hini) => {
    // axiosGetCapacityAirports(hini)
    //   .then(response => {
    //     console.log(response);
    //     setCapacidadAeropuertos(response.data);
    //   })
    //   .catch(error => {
    //     console.error(error);
    //   });

    // axiosGetShipmentsUntil(hini)
    //   .then(response => {
    //     console.log(response);
    //     setEnvios(response.data);
    //   })
    //   .catch(error => {
    //     console.error(error);
    //   });
    console.log('La hora es:  ', hini);
  };

  //Actualización cada cierto tiempo
  useEffect(() => {
    if (simulatedElapsedSeconds % 900 === 0) {
      const nowFormated = simulatedTime.toISOString().slice(0, 19);
      setHini(nowFormated);
      fetchData(nowFormated);
    }
  }, [simulatedElapsedSeconds]);

  const hadleClickInformation = () => {
    setShow(!show);
  };

  return (
    <div className="main-simulation--map">
      <h2 className="subtitle">Mapa de simulación</h2>
      <div className="first-detail">
        <div className="col">
          <div className="row">
            <label>Tipo:</label>
            <span>Colapso logístico</span>
            <button onClick={startSimulation}>Go</button>
            <button onClick={stopSimulation}>Stop</button>
          </div>
          <div className="row">
            <label>Fecha y hora simulada:</label>
            <span>{simulatedTime.toISOString().slice(0, 19)}</span>
          </div>
        </div>
        <div className="col">
          <div className="row capacity">
          
            <label className="custom">Capacidad total:</label>
            <div className="info-cap">
              <span className="point green">.</span>
              <span>[0 - 35%]</span>
            </div>
            <div className="info-cap">
              <span className="point yellow">.</span>
              <span>[36% - 75%]</span>
            </div>
            <div className="info-cap">
              <span className="point red">.</span>
              <span>[76% - 100%]</span>
            </div>
          </div>
        </div>
        <div className="col">
          <button className="info-bar" onClick={hadleClickInformation}>
            <span>Información</span>
            <img
              className="icon-inf"
              src={InformationIcon}
              alt="information icon"
            />
          </button>
        </div>
      </div>
      <div className="content-simulation">
        <div className="map">
          
        </div>
        <div className={`information-map ${show ? "show" : ""}`}>
          <div className="bloque aeropuertos">
            <h3>Aeropuertos</h3>
            <Box>
              {capacidadAeropuertos.length > 0 ?
                capacidadAeropuertos.map(aeropuerto => (
                  <AirportRow key={aeropuerto.idAeropuerto} aeropuerto={aeropuerto} />
                ))
                :
                <div>No hay aeropuertos</div>
              }
            </Box>
          </div>
          <div className="bloque envios">
            <h3>Envios</h3>
            <Box>
              {envios.length > 0 ?
                envios.map(envio => (
                  <ShipmentRow key={envio.idEnvio} envio={envio} />
                ))
                :
                <div>No hay envios</div>
              }
            </Box>
          </div>
        </div>
      </div>
    </div>
  );
}

export { index };
