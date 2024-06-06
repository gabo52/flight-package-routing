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
import { axiosGetAirports } from "@api/Airports";
import { axiosGetShipmentsUntil } from "@api/Shipments";

function index() {
  const valido = useLocation();
  const navigate = useNavigate();

  //Validación para acceder a la pantalla
  useEffect(() => {
    //Validación para que la pagina sea accedida solo por el botón
    if (!valido || !valido.state || !valido.state.open) {
      navigate("/notfound");
    }
  }, []);

  const initialSimulatedTime = new Date('2023-01-01T00:00:00');
  const [simulatedTime, setSimulatedTime] = useState(initialSimulatedTime);
  const [intervalId, setIntervalId] = useState(null);

  const startSimulation = () => {
    if (intervalId) return; // Evitar múltiples intervalos

    const id = setInterval(() => {
      setSimulatedTime(prevTime => new Date(prevTime.getTime() + 1000)); // Avanza 1 segundo simulado por cada iteración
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

  //Trer la informacion del backend cada cierto tiempo
  useEffect(() => {
    const fetchData = () => {
      // Obtener la hora actual
      const now = new Date();
      // Obtener la hora +1
      const nowFormated = now.toISOString().slice(0, 19);
      // Actualizar el estado con objetos Date
      setHini(nowFormated);
    };

    // Llamar a fetchData una vez al montarse el componente
    fetchData();

    // Configurar un intervalo para llamar a fetchData cada 30 segundos
    //const intervalId = setInterval(fetchData, 30 * 1000);

    // Limpiar el intervalo cuando el componente se desmonte
    //return () => clearInterval(intervalId);
  }, []);

  useEffect(() => {
    if (hini) {
      // Traer los aeropuertos
      axiosGetCapacityAirports(hini)
        .then(response => {
          console.log(response);
          setCapacidadAeropuertos(response.data)
        })
        .catch(error => {
          console.error(error);
        });

      // Traer los envios
      axiosGetShipmentsUntil(hini)
      .then(response=>{
        console.log(response)
        setEnvios(response.data)
      })
      .catch(error=>{
        console.error(error)
      })
      // Traer los vuelos
    }
  }, [hini]);

  //Use Effect para traer la informacion de los aeropuertos del backend
  const hadleClickInformation = () => {
    setShow(!show);
  };
  const [airportsApi, setAirportsApi] = useState([]);
/*
  useEffect(() => {
    const fetchAirports = async () => {
      try {
        const response = await axiosGetAirports();
        const transformedData = response.data.map((airport) => ({
          id: airport.idAeropuerto,
          city: airport.nombre,
          pais: airport.continente, // Asumiendo que el país se puede deducir del continente
          capacity_use: Object.values(
            airport.almacenamientoPorIntervalo
          ).reduce((a, b) => a + b, 0), // Suma de los valores del objeto almacenamientoPorIntervalo
          capacity_total: airport.capacidadTotalAlmacen,
          status: airport.activo ? "activo" : "inactivo",
        }));
        setAirportsApi(transformedData);
      } catch (error) {
        console.error("Error fetching airports:", error);
      }
    };

    fetchAirports();
  }, []);

  const [trayectorias, setTrayectorias] = useState([]);

  useEffect(() => {
    const fetchAeropuertos = async () => {
      try {
        const response = await axios.get("http://localhost:8080/api/aeropuertos");
        return response.data;
      } catch (error) {
        console.error("Error fetching aeropuertos:", error);
        return [];
      }
    };

    const fetchVuelos = async () => {
      try {
        const response = await axios.get("http://localhost:8080/api/vuelos");
        return response.data;
      } catch (error) {
        console.error("Error fetching vuelos:", error);
        return [];
      }
    };

    const fetchData = async () => {
      const [aeropuertos, vuelos] = await Promise.all([
        fetchAeropuertos(),
        fetchVuelos(),
      ]);
      const aeropuertosMap = aeropuertos.reduce((acc, aeropuerto) => {
        acc[aeropuerto.idAeropuerto] = aeropuerto;
        return acc;
      }, {});

      const trayectorias = vuelos.map((vuelo) => {
        const origen = aeropuertosMap[vuelo.origen];
        const destino = aeropuertosMap[vuelo.destino];

        return {
          nombreOrigen: origen.nombre,
          ciudadOrigen: origen.ciudad || origen.nombre,
          longitudOrigen: origen.longitud,
          latitudOrigen: origen.latitud,
          nombreDestino: destino.nombre,
          ciudadDestino: destino.ciudad || destino.nombre,
          longitudDestino: destino.longitud,
          latitudDestino: destino.latitud,
          inicio: `${vuelo.horaSalida}-05:00`,
          fin: `${vuelo.horaLlegada}-05:00`,
        };
      });

      //setTrayectorias(trayectorias);
      setTrayectorias(trayectorias);
    };

    fetchData();
  }, []);
*/
  return (
    <div className="main-simulation--map">
      <h2 className="subtitle">Mapa de simulación</h2>
      <div className="first-detail">
        <div className="col">
          <div className="row">
            <label>Tipo:</label>
            <span>Colapso logístico</span>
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
        <button onClick={startSimulation}>Iniciar Simulación</button>
        <button onClick={stopSimulation}>Detener Simulación</button>
          {/* <MapView trayectorias={trayectorias} aeropuertos={airportsApi} /> */}
        </div>
        <div className={`information-map ${show ? "show" : ""}`}>
          <div className="bloque aeropuertos">
            <h3>Aeropuertos</h3>
            <Box>
              {capacidadAeropuertos.length>0?
              capacidadAeropuertos.map(aeropuerto=>(
                <AirportRow key={aeropuerto.idAeropuerto} aeropuerto={aeropuerto}/>
              ))
              :
              <div>No hay aeropuertos</div>
              }
            </Box>
          </div>
          <div className="bloque envios">
            <h3>Envios</h3>
            <Box>
              {
                envios.length>0?
              envios.map(envio =>(
                <ShipmentRow key={envio.idEnvio} envio={envio}/>
              ))
              :
              <div>No hay envios</div>
            }
              {/* <ShipmentRow />
              <ShipmentRow />
              <ShipmentRow />
              <ShipmentRow />
              <ShipmentRow />
              <ShipmentRow /> */}
            </Box>
          </div>
        </div>
        {/* <div className='second-detail'>Información</div> */}
      </div>
    </div>
  );
}

export { index };
