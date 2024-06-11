import React, { useContext, useEffect, useState } from "react";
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
import { axiosGetAirports } from "@api/Airports";
import { axiosGetTrayectorias } from "@api/Flights";
import { userContext } from "@context/userContext/userContext";
import { axiosProcessShipmentsUntil } from "../../../Api/Shipments";

function index() {
  const valido = useLocation();
  const navigate = useNavigate();

  // Validación para acceder a la pantalla
  useEffect(() => {
    if (!valido || !valido.state || !valido.state.open) {
      navigate("/notfound");
    }
  }, []);

  const {tipoSimulacion, fechaInicialSimulacion} = useContext(userContext);

  // const initialSimulatedTime = new Date("2024-01-04T05:30:00");
  const initialSimulatedTime = new Date(fechaInicialSimulacion);
  const [simulatedTime, setSimulatedTime] = useState(initialSimulatedTime);
  const [intervalId, setIntervalId] = useState(null);
  const [simulatedElapsedSeconds, setSimulatedElapsedSeconds] = useState(0);

  const startSimulation = () => {
    if (intervalId) return; // Evitar múltiples intervalos

    const id = setInterval(() => {
      setSimulatedTime((prevTime) => {
        const newTime = new Date(prevTime.getTime() + 1000); // Avanza 1 segundo simulado por cada iteración
        setSimulatedElapsedSeconds((prevElapsed) => prevElapsed + 1); // Incrementa el tiempo simulado transcurrido
        return newTime;
      });
    }, 5); // Actualiza cada 100ms (10 veces más rápido)

    setIntervalId(id);
  };

  const stopSimulation = () => {
    if (intervalId) {
      clearInterval(intervalId);
      setIntervalId(null);
    }
  };

  const [show, setShow] = useState(false);
  const [hini, setHini] = useState("");
  const [capacidadAeropuertos, setCapacidadAeropuertos] = useState([]);
  const [envios, setEnvios] = useState([]);
  const [trayectoriasApi, setTrayectoriasApi] = useState([]);
  const [airportsApi, setAirportsApi] = useState([]);
  const [fechaActualMapa, setFechaActualMapa] = useState("");
  const fetchData = (hini) => {
    const timestamp = Date.now(); // Obtener la hora actual en milisegundos
    const date = new Date(timestamp); // Crear un objeto Date

    // Usar toLocaleString para obtener la fecha y hora en el formato local
    const formattedDateTime = date.toLocaleString("es-PE", {
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
      second: "2-digit",
      hour12: true, // Ajusta a false si prefieres formato de 24 horas
    });

    console.log("LLama a Api  a la hora:", formattedDateTime);
    axiosGetCapacityAirports(hini)
      .then((response) => {
        // console.log(response);
        setCapacidadAeropuertos(response.data);
      })
      .catch((error) => {
        console.error(error);
      });
    axiosGetShipmentsUntil(hini)
      .then((response) => {
        // console.log(response);
        setEnvios(response.data);
      })
      .catch((error) => {
        console.error(error);
      });

    axiosGetAirports()
      .then((response) => {
        //        console.log("Respone Airport", response.data);
        const transformedData = response.data.map((airport) => ({
          id: airport.idAeropuerto,
          city: airport.nombre,
          pais: airport.continente,
          capacity_use:
            Object.values(airport.almacenamientoPorIntervalo)[0] || 0,
          capacity_total: airport.capacidadTotalAlmacen,
          status: airport.activo ? "activo" : "inactivo",
          latitud: airport.latitud,
          longitud: airport.longitud,
        }));
        setAirportsApi(transformedData);
      })
      .catch((error) => {
        console.error(error);
      });

    axiosGetTrayectorias()
      .then((response) => {
        //console.log("Respone Trayectorias", response.data);
        setTrayectoriasApi(response.data);
      })
      .catch((error) => {
        console.error(error);
      });

    console.log("La hora es: ", hini);
  };

  //Actualización cada cierto tiempo
  useEffect(() => {
    if (simulatedElapsedSeconds % 1000 === 0) {
      const nowFormated = simulatedTime.toISOString().slice(0, 19);
      setHini(nowFormated);
      fetchData(nowFormated);
      //console.log("Fecha en mili: ", fechaActualMapa);
    } else if (simulatedElapsedSeconds % 10 === 0) {
      //console.log("Entra al render del mapa");
      setFechaActualMapa(simulatedTime.getTime());
    }
    else if(simulatedElapsedSeconds%500 === 0){
      const nowFormated = simulatedTime.toISOString().slice(0, 19);
      procesarEnvios(nowFormated)
      console.log('La hora es: ', simulatedElapsedSeconds);
    }
  }, [simulatedElapsedSeconds]);

  const procesarEnvios = (hfin) => {
    const body = {
      "horaFin": hfin
    }
    axiosProcessShipmentsUntil(body)
    .then((response)=>{
      console.log(response)
    })
    .catch((error)=>{
      console.error(error);
    })
  }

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
            <span style={{marginRight:'10px'}}>{tipoSimulacion}</span>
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
          <MapView
            trayectorias={trayectoriasApi}
            aeropuertos={airportsApi}
            simulatedTime={fechaActualMapa}
          />
        </div>
        <div className={`information-map ${show ? "show" : ""}`}>
          <div className="bloque aeropuertos">
            <h3>Aeropuertos</h3>
            <Box>
              {capacidadAeropuertos.length > 0 ? (
                capacidadAeropuertos.map((aeropuerto) => (
                  <AirportRow
                    key={aeropuerto.idAeropuerto}
                    aeropuerto={aeropuerto}
                  />
                ))
              ) : (
                <div>No hay aeropuertos</div>
              )}
            </Box>
          </div>
          <div className="bloque envios">
            <h3>Envios</h3>
            <Box>
              {envios.length > 0 ? (
                envios.map((envio) => (
                  <ShipmentRow key={envio.idEnvio} envio={envio} />
                ))
              ) : (
                <div>No hay envios</div>
              )}
            </Box>
          </div>
        </div>
      </div>
    </div>
  );
}

export { index };
