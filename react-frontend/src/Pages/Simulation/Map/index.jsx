import React, { useContext, useEffect, useRef, useState } from "react";
import "./index.css";
import MapView from "@components/MapView/MapView";
import { useLocation, useNavigate } from "react-router-dom/dist";
import InformationIcon from "@assets/Icons/information.png";
import { index as Box } from "./Box";
import { index as AirportRow } from "./Airport";
import { index as ShipmentRow } from "./Shipment";
import { index as FlightRow } from "./Flight";
import axios from "axios";
import { axiosGetCapacityAirports } from "@api/Airports";
import { axiosGetShipmentsUntil } from "@api/Shipments";
import { axiosGetAirports } from "@api/Airports";
import { axiosGetTrayectorias } from "@api/Flights";
import { userContext } from "@context/userContext/userContext";
import { axiosProcessShipmentsUntil } from "@api/Shipments";

import Legend from '@assets/Icons/leyenda.png';
import { formatDateTime,formatElapsedTime} from "@utils/Date";
import { axiosGetReport } from "@api/Reports";

import { index as Modal } from '@modals/modalFull';
import { index as Report } from '../Modal'
import { index as Resume } from "./Shipment/Resume";
import { axiosGetShipmentsUntilv2 } from "@api/Shipments";
import { axiosProcessShipmentsUntilV2 } from "@api/Shipments";
import { axiosGetEntregados, axiosGetMotivoRechazo } from "@api/Shipments";

import { Tabs, Tab} from '@mui/material';
import { FixedSizeList as List } from 'react-window';

import { index as ResumeModal } from '@pages/Shipments/Modals/Resume';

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

  const {tipoSimulacion, fechaInicialSimulacion,
    infoShipment, setInfoShipment,
    enviosSimulacion, setEnviosSimulacion,
    aeropuertosSimulacion, setAeropuertosSimulacion,
    trayectoriasSimulacion,
    searchedEnvios,
    searchedAeropuertos,
    searchedTrayectorias,
    airportsApi,
    trayectoriasApi,
    currentPage, setCurrentPage, 
    actualizarEnvios, actualizarCapacidades,
    procesarEnvios, fetchData,
    totalCapacidadUsada, totalCapacidadTotal,
    totalVueloUsada, totalVueloTotal, envios,
    searchId, setSearchId, // Usar el estado del contexto
    setShowDownload,
    downloadReport,
    setIniDownload,
    setFinDownload
  } = useContext(userContext);

  const [value, setValue] = useState(0);

  const handleChange = (event, newValue) => {
    setValue(newValue);
  };

  const [openModal, setOpenModal] = useState(false);

  const initialSimulatedTime = new Date(fechaInicialSimulacion);
  const [simulatedTime, setSimulatedTime] = useState(initialSimulatedTime);
  const [isRunning, setIsRunning] = useState(false);

  // Variable para la fecha final fija
  const sinceDate = new Date(initialSimulatedTime);
  // La fecha elegida se toma como GMT, sea cual sea la zona horaria del PC
  sinceDate.setMinutes(sinceDate.getMinutes() - initialSimulatedTime.getTimezoneOffset());
  const fixedFinalDate = new Date(sinceDate.getTime() + 7 * 24 * 60 * 60 * 1000);
  const simulatedTimeRef = useRef(new Date(sinceDate));
  const [elapsedTime, setElapsedTime] = useState(0); // en segundos


  // Referencia al web worker
  const workerRef = useRef(null);

  // Iniciar o detener la simulación
  const toggleRunning = () => {
    if (terminadaRef.current) return;
    const run = isRunning;
    setIsRunning(!run);
    setShowDownload(run)

    if(run){
      setIniDownload((new Date(sinceDate)).toISOString().slice(0, 19));
      setFinDownload((new Date(simulatedTimeRef.current)).toISOString().slice(0, 19));
    }
  };

  // Efecto para crear y gestionar el web worker
  useEffect(() => {
    if (isRunning) {
      workerRef.current = new Worker(URL.createObjectURL(new Blob([`
        self.addEventListener('message', (event) => {
          // Aquí se realiza el cálculo en el worker
          const { simulatedTime } = event.data;
          // Ejemplo de cálculo
          const newTime = new Date(simulatedTime.getTime() + 120000);
          self.postMessage({ newTime });
        });
      `])));
    }

    return () => {
      if (workerRef.current) {
        workerRef.current.terminate();
      }
    };
  }, [isRunning]);


  const [motivoRechazo, setMotivoRechazo] = useState(null)
  const [terminada, setTerminada] = useState(false)
  // Las revisiones pueden responder tarde: estas referencias evitan terminar dos veces o fuera de la pantalla
  const terminadaRef = useRef(false);
  const enPantallaRef = useRef(false);
  useEffect(() => {
    enPantallaRef.current = true;
    return () => { enPantallaRef.current = false; };
  }, []);

  const [sinServidor, setSinServidor] = useState(false)
  const [entregados, setEntregados] = useState(null)

  // Planifica los envíos del periodo y dice por qué se rechazó alguno, null si no se rechazó ninguno
  // o SIN_COMPROBAR si el servidor no respondió
  const revisarRechazos = async (ini, fin) => {
    try {
      await procesarEnvios(ini, fin);
      const motivo = (await axiosGetMotivoRechazo(ini, fin)).data || null;
      setSinServidor(false);
      return motivo;
    } catch (error) {
      console.error(error);
      setSinServidor(true);
      return 'SIN_COMPROBAR';
    }
  };

  // Detiene la simulación, hace la última revisión si falta, descarga el reporte y muestra el resumen
  const finalizarSimulacion = async (fechaFin, motivoConocido) => {
    if (terminadaRef.current || !enPantallaRef.current) return;
    terminadaRef.current = true;
    setTerminada(true);
    setIsRunning(false);

    const ini = sinceDate.toISOString().slice(0, 19);
    const fin = fechaFin.toISOString().slice(0, 19);
    const motivo = motivoConocido ?? await revisarRechazos(ini, fin);
    const total = await axiosGetEntregados(ini, fin).then((respuesta) => respuesta.data).catch((error) => {
      console.error(error);
      return null;
    });
    if (!enPantallaRef.current) return;

    fetchData(fin);
    setMotivoRechazo(motivo);
    setEntregados(total);
    setIniDownload(ini);
    setFinDownload(fin);
    downloadReport(ini, fin);
    setOpenModal(true);
    setShowDownload(true);
  };

  // Efecto para manejar la simulación en el worker
  useEffect(() => {
    if (!isRunning) return;

    const interval = setInterval(() => {
      workerRef.current.postMessage({ simulatedTime: simulatedTimeRef.current });

      workerRef.current.onmessage = (event) => {
        const { newTime } = event.data;
        simulatedTimeRef.current = newTime;
        setSimulatedTime(new Date(newTime));
        setElapsedTime(prev => prev); // Incrementa el tiempo transcurrido en 1 segundo
        
        // Validación para detener la simulación y abrir el modal
        if (simulatedTimeRef.current >= fixedFinalDate && tipoSimulacion=='Semanal') {
          finalizarSimulacion(fixedFinalDate, null);
        }
      
      };
    }, 1000);

    return () => clearInterval(interval);
  }, [isRunning]);

  //Procesamiento de envios en el backend
  useEffect(() => {
    if (!isRunning) return;

    const printInterval = setInterval(() => {
      const inicioIntervalo = sinceDate.toISOString().slice(0, 19);
      const nowFormated = simulatedTimeRef.current.toISOString().slice(0, 19);
      // console.log('Procesando envios...', nowFormated);
      // console.log('ini: ', inicioIntervalo)
      // console.log('fin: ', nowFormated)
      revisarRechazos(inicioIntervalo, nowFormated).then((motivo) => {
        // Sin respuesta, la simulación sigue: la próxima revisión incluye también este periodo
        if (motivo && motivo !== 'SIN_COMPROBAR') finalizarSimulacion(simulatedTimeRef.current, motivo);
      });
    }, 30000);

    return () => clearInterval(printInterval);
  }, [isRunning]);

  //Renderizado y actualizacion del front
  useEffect(() => {
    if (!isRunning) return;

    const printInterval = setInterval(() => {
      const nowFormated = simulatedTimeRef.current.toISOString().slice(0, 19);
      // console.log('Actualizando los envios y vuelos ...');
      fetchData(nowFormated);
    }, 30000);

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
      simulatedTimeRef.current = new Date(simulatedTimeRef.current.getTime() + 1000);
      setSimulatedTime(new Date(simulatedTimeRef.current));
      setElapsedTime(prev => prev + 1); // Incrementa el tiempo transcurrido en 1 segundo
    }, 1000); // Cambiar a 1000ms (1 segundo) para la simulación en tiempo real
  
    return () => clearInterval(interval);
  }, [isRunning]);

  const [show, setShow] = useState(false);
  const [showLegend, setShowLegend] = useState(true);
  const [hini, setHini] = useState("");
  const [fechaActualMapa, setFechaActualMapa] = useState("");

  //VAriables para la paginacion de Envios
  const [renderShipments, setRenderShipments] = useState(false)
  const pageSizeEnvios = 6;
  const pageSizeAeropuertos = 10;
  
  //actualizar los envios con la pagina que tengan
  // useEffect(()=>{
  //   const hora = simulatedTimeRef.current.toISOString().slice(0, 19);
  //     actualizarEnvios(hora, currentPage, pageSizeEnvios)
  //     actualizarCapacidades(hora, currentPage,pageSizeAeropuertos )
  // },[currentPage])

  const hadleClickInformation = () => {
    setShow(!show);
  };

  const handleClickLegend = () =>{
    setShowLegend(!showLegend);
  }

  //Logica para hacer aparecer los envios
  const [prevEnvios, setPrevEnvios] = useState([]);

  const [openShipment, setOpenShipment] = useState(false);

  return (
    <div className="main-simulation--map">
      {/* <h2 className="subtitle">Mapa de simulación</h2> */}
      <div className="first-detail">
        <div className="row">
          <label>Tipo:</label>
          <span style={{marginRight:'10px'}}>{tipoSimulacion}</span>
          <button onClick={toggleRunning} disabled={terminada}>
            {terminada ? 'Terminada' : isRunning ? 'Pausar' : 'Iniciar'}
          </button>
        </div>
        <div className="row">
          <label>Fecha simulada:</label>
          <span>{formatDateTime(simulatedTimeRef.current.toISOString().slice(0, 19))}</span>
          {/* <span>{formatDateTime(sinceDate.toISOString().slice(0, 19))}</span> */}
        </div>
        <div className="row">
          <label>Fecha final: </label>
          <span>{tipoSimulacion=='Semanal'?
          formatDateTime(fixedFinalDate.toISOString().slice(0, 19))
          :
          '--/--/---- - --:--:--'
          }</span>
        </div>
        <div className="row stats">
          <label>Tiempo transcurrido:</label>
          <span>{`${formatElapsedTime(elapsedTime)}`}</span>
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
      {sinServidor && (
        <p className="aviso-servidor" role="alert">
          {terminada ? 'El servidor no respondió a la última revisión.'
            : 'El servidor no responde: los últimos envíos están sin planificar. Se reintentará en la próxima revisión.'}
        </p>
      )}
      <div className="content-simulation">
        <div className="map">
          <div className={`leyenda ${showLegend?'show-legend':''}`}>
            <button className="info-leyenda" onClick={handleClickLegend}>
              <img src={Legend} className="legend-img"/>
            </button>
            <div className={`col legend ${showLegend?'show-legend':''}`}>
              <div className="row capacity">
                <label className="custom">Capacidad total:</label>
                <div className="info-cap">
                  <span className="point green">.</span>
                  <span>[0 - 30%]</span>
                </div>
                <div className="info-cap">
                  <span className="point yellow">.</span>
                  <span>[31% - 70%]</span>
                </div>
                <div className="info-cap">
                  <span className="point red">.</span>
                  <span>[71% - 100%]</span>
                </div>
              </div>
            </div>
          </div>
          <MapView
            trayectorias={trayectoriasApi}
            aeropuertos={airportsApi}
            simulatedTime={fechaActualMapa}
            
          />
        </div>
        <div className={`information-map ${show ? "show" : ""}`}>
          <div className="col stats">
            <div className="row stats">
              <label>Aeropuertos:</label>
              <span>{`${totalCapacidadUsada} / ${totalCapacidadTotal} (${(totalCapacidadUsada*100/totalCapacidadTotal).toFixed(2)}%)`}</span>
              {/* <img src={()=>handleIcon(35)}/> */}
            </div>
            <div className="row stats">
              <label>Vuelos:</label>
              <span>{`${totalVueloTotal- totalVueloUsada} / ${totalVueloTotal} (${((totalVueloTotal-totalVueloUsada)*100/totalVueloTotal).toFixed(2)}%)`}</span>
            </div>
          </div>
          <Tabs value={value} onChange={handleChange} aria-label="simple tabs example">
            <Tab label="Vuelos" />
            <Tab label="Envíos" />
            <Tab label="Aeropuertos" />
          </Tabs>
          {value == 0 && 
          <div className="bloque vuelos">
            <Box>
              <List
                height={600} // Altura del contenedor de la lista
                itemCount={searchedTrayectorias.length}
                itemSize={110}
                width="100%"
              >
                {({ index, style }) => (
                  <div style={style}>
                    <FlightRow
                      key={searchedTrayectorias[index].idVuelo}
                      vuelo={searchedTrayectorias[index]}
                    />
                  </div>
                )}
              </List>
            </Box>
          </div>
          }
          {value == 1 && 
          <div className="bloque envios">
              <Box>
                <List
                  height={600} // Altura del contenedor de la lista
                  itemCount={searchedEnvios.length}
                  itemSize={110}
                  width="100%"
                >
                  {({ index, style }) => (
                    <div style={style} className="row">
                      <ShipmentRow
                        key={searchedEnvios[index].idEnvio}
                        envio={searchedEnvios[index]}
                        isNew={false} // O la lógica que necesites para determinar si es nuevo
                        setOpenModal={setOpenShipment}                     
                     />
                    </div>
                  )}
                </List>
              </Box>
            </div>
          }
          {value == 2 && 
            <div className="bloque aeropuertos">
              <Box>
                <List
                  height={600} // Altura del contenedor de la lista
                  itemCount={searchedAeropuertos.length}
                  itemSize={60}
                  width='100%'
                >
                  {({ index, style }) => (
                    <div style={style} className="row">
                      <AirportRow
                        key={searchedAeropuertos[index].idAeropuerto}
                        aeropuerto={searchedAeropuertos[index]}
                      />
                    </div>
                  )}
                </List>
              </Box>
            </div>
          }
        </div>
      </div>
      {openModal && (
        <Modal>
          <Report tipo={tipoSimulacion} 
            motivoRechazo={motivoRechazo}
            lastTime={formatDateTime(simulatedTimeRef.current.toISOString().slice(0, 19))} 
            duration={formatElapsedTime(elapsedTime)}
            entregados={entregados}
            setOpenModal={setOpenModal}/>
        </Modal>
      )}
      {openShipment && (
        <Modal>
          <ResumeModal setOpenModal={setOpenShipment}
           envios={envios} 
           idPaquete={1}/>
        </Modal>
      )}
    </div>
  );
}

export { index };
