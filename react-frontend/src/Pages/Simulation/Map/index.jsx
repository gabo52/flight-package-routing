import React, { useEffect, useState } from "react";
import "./index.css";
import MapView from "@components/MapView/MapView";
import { useLocation, useNavigate } from "react-router-dom/dist";
import InformationIcon from "@assets/Icons/information.png";
import { index as Box } from "./Box";
import { index as AirportRow } from "./Airport";
import { index as ShipmentRow } from "./Shipment";
import axios from "axios";

function index() {
  const valido = useLocation();
  const navigate = useNavigate();

  useEffect(() => {
    //Validación para que la pagina sea accedida solo por el botón
    if (!valido || !valido.state || !valido.state.open) {
      navigate("/notfound");
    }
  }, []);

  const [show, setShow] = useState(false);

  const hadleClickInformation = () => {
    setShow(!show);
  };
  const [airportsApi, setAirportsApi] = useState([]);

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

  /****************************************** */
  const [trayectorias, setTrayectorias] = useState([]);

  useEffect(() => {
    const fetchAeropuertos = async () => {
      try {
        const response = await axios.get("http://localhost:8080/aeropuertos");
        return response.data;
      } catch (error) {
        console.error("Error fetching aeropuertos:", error);
        return [];
      }
    };

    const fetchVuelos = async () => {
      try {
        const response = await axios.get("http://localhost:8080/vuelos");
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
            <span>14/04/2024 - 10:20 pm</span>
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
          <MapView trayectorias={trayectorias} aeropuertos={airportsApi} />
        </div>
        <div className={`information-map ${show ? "show" : ""}`}>
          <div className="bloque aeropuertos">
            <h3>Aeropuertos</h3>
            <Box>
              <AirportRow />
              <AirportRow />
              <AirportRow />
              <AirportRow />
              <AirportRow />
              <AirportRow />
            </Box>
          </div>
          <div className="bloque envios">
            <h3>Envios</h3>
            <Box>
              <ShipmentRow />
              <ShipmentRow />
              <ShipmentRow />
              <ShipmentRow />
              <ShipmentRow />
              <ShipmentRow />
            </Box>
          </div>
        </div>
        {/* <div className='second-detail'>Información</div> */}
      </div>
    </div>
  );
}

export { index };
