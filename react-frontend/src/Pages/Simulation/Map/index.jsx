import React, { useContext, useEffect, useRef, useState } from "react";
import "./index.css";
import MapView from "@components/MapView/MapView";
import { useLocation, useNavigate } from "react-router-dom/dist";
import InformationIcon from "@assets/Icons/information.png";
import { index as Box } from "./Box";
import { index as AirportRow } from "./Airport";
import { index as ShipmentRow } from "./Shipment";
import axios from "axios";
import { axiosGetCapacityAirportsV2 } from "@api/Airports";
import { axiosGetShipmentsUntil } from "@api/Shipments";
import { axiosGetAirports } from "@api/Airports";
import { axiosGetTrayectorias } from "@api/Flights";
import { userContext } from "@context/userContext/userContext";
import { axiosProcessShipmentsUntil } from "@api/Shipments";

import Legend from "@assets/Icons/leyenda.png";
import { formatDateTime, formatElapsedTime } from "@utils/Date";
import { axiosGetReport } from "@api/Reports";

import { index as Modal } from "@modals/modalFull";
import { index as Report } from "../Modal";
import { index as Resume } from "./Shipment/Resume";
import { axiosGetShipmentsUntilv2 } from "@api/Shipments";
import { axiosProcessShipmentsUntilV2 } from "@api/Shipments";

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

  const {
    tipoSimulacion,
    fechaInicialSimulacion,
    infoShipment,
    setInfoShipment,
  } = useContext(userContext);
  const [openModal, setOpenModal] = useState(false);

  //console.log('',fechaInicialSimulacion);
  //Variables para llevar el control del tiempo
  // const initialSimulatedTime = new Date("2024-01-04T05:30:00");
  const initialSimulatedTime = new Date(fechaInicialSimulacion);
  const [simulatedTime, setSimulatedTime] = useState(initialSimulatedTime);
  const [isRunning, setIsRunning] = useState(false);

  // Variable para la fecha final fija
  const sinceDate = new Date(initialSimulatedTime);
  const fixedFinalDate = new Date(initialSimulatedTime);
  sinceDate.setHours(sinceDate.getHours() - 5);
  fixedFinalDate.setDate(fixedFinalDate.getDate() + 7);
  fixedFinalDate.setHours(fixedFinalDate.getHours() - 5);
  const simulatedTimeRef = useRef(new Date(sinceDate));
  const [elapsedTime, setElapsedTime] = useState(0); // en segundos

  // Referencia al web worker
  const workerRef = useRef(null);

  // Iniciar o detener la simulación
  const toggleRunning = () => {
    setIsRunning((prev) => !prev);
  };

  // Efecto para crear y gestionar el web worker
  useEffect(() => {
    if (isRunning) {
      workerRef.current = new Worker(
        URL.createObjectURL(
          new Blob([
            `
        self.addEventListener('message', (event) => {
          // Aquí se realiza el cálculo en el worker
          const { simulatedTime } = event.data;
          // Ejemplo de cálculo
          const newTime = new Date(simulatedTime.getTime() + 3600000/15);
          self.postMessage({ newTime });
        });
      `,
          ])
        )
      );
    }

    return () => {
      if (workerRef.current) {
        workerRef.current.terminate();
      }
    };
  }, [isRunning]);

  // Efecto para manejar la simulación en el worker
  useEffect(() => {
    if (!isRunning) return;

    const interval = setInterval(() => {
      workerRef.current.postMessage({
        simulatedTime: simulatedTimeRef.current,
      });

      workerRef.current.onmessage = (event) => {
        const { newTime } = event.data;
        simulatedTimeRef.current = newTime;
        setSimulatedTime(new Date(newTime));
        setElapsedTime((prev) => prev); // Incrementa el tiempo transcurrido en 1 segundo

        // Validación para detener la simulación y abrir el modal
        //if ((simulatedTimeRef.current >= fixedFinalDate && tipoSimulacion=='Semanal') || (envios.some(envio => envio.estado === "Rechazado"))) {
        if (
          simulatedTimeRef.current >= fixedFinalDate &&
          tipoSimulacion == "Semanal"
        ) {
          setIsRunning(false);
          setOpenModal(true);
          workerRef.current.terminate(); // Terminar el worker
        }
      };
    }, 1000);

    return () => clearInterval(interval);
  }, [isRunning]);

  //Procesamiento de envios en el backend
  useEffect(() => {
    if (!isRunning) return;

    const printInterval = setInterval(() => {
      const inicioIntervalo = initialSimulatedTime.toISOString().slice(0, 19);
      const nowFormated = simulatedTimeRef.current.toISOString().slice(0, 19);
      console.log("Procesando envios...", nowFormated);
      procesarEnvios(nowFormated);
    }, 15000);

    return () => clearInterval(printInterval);
  }, [isRunning]);

  //Renderizado y actualizacion del front
  useEffect(() => {
    if (!isRunning) return;

    const printInterval = setInterval(() => {
      const nowFormated = simulatedTimeRef.current.toISOString().slice(0, 19);
      // console.log('Actualizando los envios y vuelos ...');
      fetchData(nowFormated);
    }, 25000);

    return () => clearInterval(printInterval);
  }, [isRunning]);

  //Renderizado del estado del mapa
  useEffect(() => {
    if (!isRunning) return;

    const printInterval = setInterval(() => {
      // console.log('Renderizando el mapa');
      setFechaActualMapa(simulatedTimeRef.current.getTime());
    }, 1000);

    return () => clearInterval(printInterval);
  }, [isRunning]);

  //Renderizado para el contador en tiempo real
  useEffect(() => {
    if (!isRunning) return;

    const interval = setInterval(() => {
      simulatedTimeRef.current = new Date(
        simulatedTimeRef.current.getTime() + 1000
      );
      setSimulatedTime(new Date(simulatedTimeRef.current));
      setElapsedTime((prev) => prev + 1); // Incrementa el tiempo transcurrido en 1 segundo
    }, 1000); // Cambiar a 1000ms (1 segundo) para la simulación en tiempo real

    return () => clearInterval(interval);
  }, [isRunning]);

  const [show, setShow] = useState(false);
  const [showLegend, setShowLegend] = useState(true);
  const [hini, setHini] = useState("");
  const [capacidadAeropuertos, setCapacidadAeropuertos] = useState([]);
  const [envios, setEnvios] = useState([]);
  const [trayectoriasApi, setTrayectoriasApi] = useState([]);
  const [airportsApi, setAirportsApi] = useState([]);
  const [fechaActualMapa, setFechaActualMapa] = useState("");

  const [totalCapacidadUsada, setTotalCapacidadUsada] = useState(0);
  const [totalCapacidadTotal, setTotalCapacidadTotal] = useState(0);

  const [totalVueloUsada, setTotalVueloUsada] = useState(0);
  const [totalVueloTotal, setTotalVueloTotal] = useState(0);

  //VAriables para la paginacion de Envios
  const [renderShipments, setRenderShipments] = useState(false);
  const [currentPage, setCurrentPage] = useState(0);
  const pageSize = 20;

  useEffect(() => {
    const hora = simulatedTimeRef.current.toISOString().slice(0, 19);
    axiosGetShipmentsUntilv2(hora, currentPage, pageSize)
      .then((response) => {
        //console.log(response);
        const newShip = response.data;
        setEnvios((prevEnvios) => [...prevEnvios, ...newShip]);
        setCurrentPage((prevPage) => prevPage + 1);

        // //Se guardan los envios anteriores para poder
        // setPrevEnvios((prev) => {
        //   const newIds = newShip.map(e => e.idEnvio);
        //   const prevIds = prev.map(e => e.idEnvio);
        //   const newEnvios = newShip.filter(e => !prevIds.includes(e.idEnvio));
        //   return [...newEnvios, ...prev];
        // });
      })
      .catch((error) => {
        console.error(error);
      });
  }, [renderShipments]);

  //Funcion para llamar a los servicios del backend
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
    axiosGetCapacityAirportsV2(hini)
      .then((response) => {
        // console.log(response);
        const sortedAirports = response.data
          .map((airport) => ({
            ...airport,
            porcentajeUsado: airport.capacidadUsada / airport.capacidadTotal,
            id: airport.idAeropuerto,
            city: airport.ciudad,
            pais: airport.pais,
            capacity_use: airport.capacidadUsada,
            capacity_total: airport.capacidadTotal,
            status: "activo",
            latitud: airport.latitud,
            longitud: airport.longitud,
          }))
          .sort((a, b) => b.porcentajeUsado - a.porcentajeUsado);

        setCapacidadAeropuertos(sortedAirports);
        const totalUsada = response.data.reduce(
          (sum, airport) => sum + airport.capacidadUsada,
          0
        );
        const totalTotal = response.data.reduce(
          (sum, airport) => sum + airport.capacidadTotal,
          0
        );
        setTotalCapacidadUsada(totalUsada);
        setTotalCapacidadTotal(totalTotal);
      })
      .catch((error) => {
        console.error(error);
      });

    axiosGetShipmentsUntilv2(hini, 0, pageSize)
      .then((response) => {
        //console.log('Envios paginados: ',response);
        const newShip = response.data;
        setEnvios(newShip);
        setCurrentPage(1);
      })
      .catch((error) => {
        console.error(error);
      });
    axiosGetAirports()
      .then((response) => {
        //console.log("Respone Airport", response.data);
        const transformedData = response.data.map((airport) => ({
          id: airport.idAeropuerto,
          city: airport.nombre,
          pais: airport.continente,
          capacity_use: 5,
          //Object.values(airport.almacenamientoPorIntervalo)[0] || 0,
          capacity_total: airport.capacidadTotalAlmacen,
          status: airport.activo ? "activo" : "inactivo",
          latitud: airport.latitud,
          longitud: airport.longitud,
        }));
        setAirportsApi(transformedData);
        //console.log("Respone Airport", transformedData);
      })
      .catch((error) => {
        console.error(error);
      });

    axiosGetTrayectorias()
      .then((response) => {
        //console.log("Respone Trayectorias", response.data);
        const transformedTrayectorias = response.data.map((vuelo) => ({
          ...vuelo,
          inicio: vuelo.horaRealSalidaOrigen || vuelo.inicio,
          fin: vuelo.horaRealLlegadaDestino || vuelo.fin,
        }));
        setTrayectoriasApi(response.data);
        const totalUsada = response.data.reduce(
          (sum, airport) => sum + airport.capacidadTotalDisponible,
          0
        );
        const totalTotal = response.data.reduce(
          (sum, airport) => sum + airport.capacidadTotal,
          0
        );
        setTotalVueloUsada(totalUsada);
        setTotalVueloTotal(totalTotal);
      })
      .catch((error) => {
        console.error(error);
      });
  };

  const procesarEnvios = (hfin) => {
    const body = {
      horaFin: hfin,
    };
    // console.log('Llamando al API');
    // console.log(hfin);
    axiosProcessShipmentsUntil(body)
      .then((response) => {
        //console.log(response)
      })
      .catch((error) => {
        console.error(error);
      });
  };

  const hadleClickInformation = () => {
    setShow(!show);
  };

  const handleClickLegend = () => {
    setShowLegend(!showLegend);
  };

  //Logica para hacer aparecer los envios
  const [prevEnvios, setPrevEnvios] = useState([]);

  return (
    <div className="main-simulation--map">
      {/* <h2 className="subtitle">Mapa de simulación</h2> */}
      <div className="first-detail">
        <div className="col">
          <div className="row">
            <label>Tipo:</label>
            <span style={{ marginRight: "10px" }}>{tipoSimulacion}</span>
            <button onClick={toggleRunning}>
              {isRunning ? "Pause" : "Start"}
            </button>
          </div>
          <div className="row">
            <label>Fecha simulada:</label>
            <span>
              {formatDateTime(
                simulatedTimeRef.current.toISOString().slice(0, 19)
              )}
            </span>
            {/* <span>{formatDateTime(sinceDate.toISOString().slice(0, 19))}</span> */}
          </div>
          <div className="row">
            <label>Fecha final: </label>
            <span>
              {tipoSimulacion == "Semanal"
                ? formatDateTime(fixedFinalDate.toISOString().slice(0, 19))
                : "--/--/---- - --:--:--"}
            </span>
          </div>
        </div>
        <div className="col stats">
          <div className="row stats">
            <label>Capacidad aropuertos:</label>
            <span>{`${totalCapacidadUsada} / ${totalCapacidadTotal} (${(
              (totalCapacidadUsada * 100) /
              totalCapacidadTotal
            ).toFixed(2)}%)`}</span>
            {/* <img src={()=>handleIcon(35)}/> */}
          </div>
          <div className="row stats">
            <label>Capacidad vuelos:</label>
            <span>{`${
              totalVueloTotal - totalVueloUsada
            } / ${totalVueloTotal} (${(
              ((totalVueloTotal - totalVueloUsada) * 100) /
              totalVueloTotal
            ).toFixed(2)}%)`}</span>
          </div>
          <div className="row stats">
            <label>Tiempo real:</label>
            <span>{`${formatElapsedTime(elapsedTime)}`}</span>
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
          <div className={`leyenda ${showLegend ? "show-legend" : ""}`}>
            <button className="info-leyenda" onClick={handleClickLegend}>
              <img src={Legend} className="legend-img" />
            </button>
            <div className={`col legend ${showLegend ? "show-legend" : ""}`}>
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
          </div>

          <MapView
            trayectorias={trayectoriasApi}
            aeropuertos={capacidadAeropuertos}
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
            <Box info={infoShipment}>
              {infoShipment ? (
                <Resume info={infoShipment} />
              ) : envios.length > 0 ? (
                <>
                  {envios.map((envio) => (
                    <ShipmentRow
                      key={envio.idEnvio}
                      envio={envio}
                      //isNew={prevEnvios.some((prevEnvio) => prevEnvio.idEnvio === envio.idEnvio)}
                      isNew={true}
                    />
                  ))}
                  <button
                    onClick={() => {
                      setRenderShipments(!renderShipments);
                    }}
                    style={{ marginLeft: "35%", marginTop: "5px" }}
                  >
                    Cargar más
                  </button>
                </>
              ) : (
                <div>No hay envios</div>
              )}
            </Box>
          </div>
        </div>
      </div>
      {openModal && (
        <Modal>
          <Report
            tipo={tipoSimulacion}
            lastTime={formatDateTime(
              simulatedTimeRef.current.toISOString().slice(0, 19)
            )}
            duration={formatElapsedTime(elapsedTime)}
            pedidos={envios.length}
            setOpenModal={setOpenModal}
          />
        </Modal>
      )}
    </div>
  );
}

export { index };
