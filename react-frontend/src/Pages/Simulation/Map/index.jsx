import React, { useContext, useEffect, useRef, useState } from "react";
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
    const nowFormated = simulatedTimeRef.current.toISOString().slice(0, 19);
    fetchData(nowFormated);
  }, []);

  const {tipoSimulacion, fechaInicialSimulacion} = useContext(userContext);


  //Variables para llevar el control del tiempo
  // const initialSimulatedTime = new Date("2024-01-04T05:30:00");
  const initialSimulatedTime = new Date(fechaInicialSimulacion);
  const [simulatedTime, setSimulatedTime] = useState(initialSimulatedTime);
  const [isRunning, setIsRunning] = useState(false);
  const simulatedTimeRef = useRef(new Date(fechaInicialSimulacion));


  //Control de estados de la simulación
  const toggleRunning = () => {
    setIsRunning(prev => !prev);
  };

  //Contador de la simulación
  useEffect(() => {
    if (!isRunning) return;

    const interval = setInterval(() => {
      simulatedTimeRef.current = new Date(simulatedTimeRef.current.getTime() + 1000);
      setSimulatedTime(new Date(simulatedTimeRef.current));
    }, 5);

    return () => clearInterval(interval);
  }, [isRunning]);


  //Procesamiento de envios en el backend
  useEffect(() => {
    if (!isRunning) return;

    const printInterval = setInterval(() => {
      const nowFormated = simulatedTimeRef.current.toISOString().slice(0, 19);
      console.log('Procesando envios...');
      procesarEnvios(nowFormated)
    }, 10000);

    return () => clearInterval(printInterval);
  }, [isRunning]);

  //Renderizado y actualizacion del front
  useEffect(() => {
    if (!isRunning) return;

    const printInterval = setInterval(() => {
      const nowFormated = simulatedTimeRef.current.toISOString().slice(0, 19);
      console.log('Actualizando los envios y vuelos ...');
      fetchData(nowFormated);
    }, 20000);

    return () => clearInterval(printInterval);
  }, [isRunning]);

  //Renderizado del estado del mapa
  useEffect(() => {
    if (!isRunning) return;

    const printInterval = setInterval(() => {
      console.log('Renderizando el mapa');
      setFechaActualMapa(simulatedTimeRef.current.getTime());
    }, 5000);

    return () => clearInterval(printInterval);
  }, [isRunning]);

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

    //console.log("LLama a Api  a la hora:", formattedDateTime);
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
  };

  const procesarEnvios = (hfin) => {
    const body = {
      "horaFin": hfin
    }
    // console.log('Llamando al API');
    // console.log(hfin);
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
            <button onClick={toggleRunning}>
              {isRunning ? 'Pause' : 'Start'}
            </button>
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
