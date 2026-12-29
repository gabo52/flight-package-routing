import React, { createContext, useEffect, useState } from "react";
import dayjs from 'dayjs';
import { axiosProcessShipmentsUntilV2 } from "@api/Shipments";
import { axiosGetCapacityAirports } from "@api/Airports";
import { axiosGetCapacityAirportsV2 } from "@api/Airports";
import { axiosGetTrayectorias } from "@api/Flights";
import { axiosGetShipmentsUntil } from "@api/Shipments";
import { axiosGetReport } from "@api/Reports";
import { ahoraGMT } from "@utils/Date";

const userContext = createContext();
function UserProvider({children}) {
  const [isMini, setIsMini] = useState(false);
  const [statusBar, setStatusBar] = useState('create');
  const [titleStatusBar, setTitleStatusBar] = useState('Registrar envio');

  const [envios, setEnvios] = useState({
      "idEnvio": 1,
      "numeroTracking": "-",
      "aeropuertoOrigen": {
          "idAeropuerto": "",
          "nombre": "",
      },
      "aeropuertoDestino": {      
          "idAeropuerto": "",
          "nombre": "",
      },
      "paquetes": [
          {
              "idPaquete": 1,
              "numPaquete":1,
              "horaRealSalidaOrigen": "2024-06-03T06:02:00",
              "horaRealLlegadaDestino": null,
              "horaMaximaLlegada": "2024-06-04T06:02:00",
          },
      ],
      "vuelos":[
        {
          "idVuelo":1,
          "origen":1,
          "destino":1,
        }
      ]
  });

  const [arrEnvios, setArrEnvios] = useState([{
    "idEnvio": 1,
    "numeroTracking": "-",
    "aeropuertoOrigen": {
        "idAeropuerto": "",
        "nombre": "",
    },
    "aeropuertoDestino": {      
        "idAeropuerto": "",
        "nombre": "",
    },
    "paquetes": [
        {
            "idPaquete": 1,
            "numPaquete":1,
            "horaRealSalidaOrigen": "2024-06-03T06:02:00",
            "horaRealLlegadaDestino": null,
            "horaMaximaLlegada": "2024-06-04T06:02:00",
        },
    ],
    "vuelos":[
      {
        "idVuelo":1,
        "origen":1,
        "destino":1,
      }
    ]
}])

  const [airports, setAirports] = useState([]);
  const [files, setFiles] = useState([]);
  
  
  // useEffect(()=>{
  //   console.log(envios);
  // },[envios])

  const [headerText, setHeaderText] = useState('Inicio');

  const [tipoSimulacion, setTipoSimulacion] = useState('Semanal');
  const [fechaInicialSimulacion, setFechaInicialSimulacion] = useState(dayjs(ahoraGMT()).toDate());

  const [infoShipment, setInfoShipment] = useState(false);

  const [currentPage, setCurrentPage] = useState(1);

  const [searchedElement, setSearchedElement] = useState('');
  
  const [searchId, setSearchId] = useState("");  // Estado para el ID de búsqueda

  // useEffect(()=>{
  //   console.log('La palabra buscada es: ',searchedElement)
  // },[searchedElement])


  /*BLOQUE PARA MOSTRAR INFO PAGINADA EN LA SIMULACION*/ 
  const [enviosSimulacion, setEnviosSimulacion] = useState([{
    "idEnvio": 1,
    "codigo":'123',
    "numeroTracking": "-",
    "aeropuertoOrigen": {
        "idAeropuerto": "",
        "nombre": "",
    },
    "aeropuertoDestino": {
        "idAeropuerto": "",
        "nombre": "",
    },
    "paquetes": [
        {
            "idPaquete": 1,
            "numPaquete":1,
            "horaRealSalidaOrigen": "2024-06-03T06:02:00",
            "horaRealLlegadaDestino": null,
            "horaMaximaLlegada": "2024-06-04T06:02:00",
            "estado":''
        },
    ],
    "vuelos":[
      {
        "idVuelo":1,
        "origen":1,
        "destino":1,
      }
    ]
}])
  const [aeropuertosSimulacion, setAeropuertosSimulacion] = useState([{ciudad:''}])
  const [trayectoriasSimulacion, setTrayectoriasSimulacion] = useState([{idVuelo:'1', nombreOrigen:'', nombreDestino:''}]);
 
  //Lista de envios filtrados
  const searchedEnvios = enviosSimulacion.filter(
    (envio) => {
        return envio.codigo.includes(searchedElement.toLowerCase());
    }
  )

  //lista de aeropuertos filtrados
  const searchedAeropuertos = aeropuertosSimulacion.filter(
    (aeropuerto) => {
        return aeropuerto.ciudad.toLowerCase().includes(searchedElement.toLowerCase());
    }
  )

  const searchedTrayectorias = trayectoriasSimulacion.filter(
    (trayectoria) => {
        return (trayectoria.nombreOrigen.toLowerCase().includes(searchedElement.toLowerCase()))
        || (trayectoria.nombreDestino.toLowerCase().includes(searchedElement.toLowerCase()));
    }
  )

 // console.log('Envios: ',searchedEnvios)

  // console.log('Lista limitada: ',searchedAeropuertos)

  /*FUNCIONES PARA LA SIMULACION*/
  const pageSizeEnvios = 6;
  const pageSizeAeropuertos = 10;
  const [airportsApi, setAirportsApi] = useState([]);
  const [trayectoriasApi, setTrayectoriasApi] = useState([]);

  const [totalCapacidadUsada, setTotalCapacidadUsada] = useState(0);
  const [totalCapacidadTotal, setTotalCapacidadTotal] = useState(0);

  const [totalVueloUsada, setTotalVueloUsada] = useState(0);
  const [totalVueloTotal, setTotalVueloTotal] = useState(0);

  const actualizarEnvios = (hini) =>{
    axiosGetShipmentsUntil(hini)
      .then((response) => {
        //console.log('Envios paginados: ',response);
        const newShip = response.data
        //console.log(response.data)
        setEnviosSimulacion(newShip);
        //setCurrentPage((prevPage) => prevPage + 1);
        // setCurrentPage(1);
      })
      .catch((error) => {
        console.error(error);
      });
  }

  const actualizarCapacidades = (hini) =>{
    axiosGetCapacityAirports(hini)
      .then((response) => {
        // console.log(response);
        const sortedAirports = response.data
          .map(airport => ({
            ...airport,
            porcentajeUsado: airport.capacidadUsada / airport.capacidadTotal
          }))
          .sort((a, b) => b.porcentajeUsado - a.porcentajeUsado);

        setAeropuertosSimulacion(sortedAirports);
        const totalUsada = response.data.reduce((sum, airport) => sum + airport.capacidadUsada, 0);
        const totalTotal = response.data.reduce((sum, airport) => sum + airport.capacidadTotal, 0);
        setTotalCapacidadUsada(totalUsada);
        setTotalCapacidadTotal(totalTotal);
      })
      .catch((error) => {
        console.error(error);
      });
  }

  const actualizarTrayectorias = () =>{
    axiosGetTrayectorias()
      .then((response) => {
        const sortedFlights = response.data
          .map(flight => ({
            ...flight,
            porcentajeUsado: 1 - (flight.capacidadTotalDisponible / flight.capacidadTotal)
          }))
          .sort((a, b) => b.porcentajeUsado - a.porcentajeUsado);
        setTrayectoriasApi(sortedFlights);
        setTrayectoriasSimulacion(sortedFlights);
         //console.log("Data trayectorias", response.data)
        const totalUsada = response.data.reduce((sum, airport) => sum + airport.capacidadTotalDisponible, 0);
        const totalTotal = response.data.reduce((sum, airport) => sum + airport.capacidadTotal, 0);
        setTotalVueloUsada(totalUsada);
        setTotalVueloTotal(totalTotal);
      })
      .catch((error) => {
        console.error(error);
      })
  }


  //Funcion para procesar los envios
  const procesarEnvios = (hini, hfin) => {
    return axiosProcessShipmentsUntilV2(hini,hfin)
    .catch((error)=>{
      console.error(error);
    })
  }

  //Funcion para llamar a los servicios del backend
  const fetchData = (hini) => {
    const timestamp = Date.now(); // Obtener la hora actual en milisegundos
    const date = new Date(timestamp); // Crear un objeto Date

    actualizarCapacidades(hini)

    actualizarEnvios(hini);

    axiosGetCapacityAirportsV2(hini)
      .then((response) => {
               //console.log("Respone Airport", response.data);
        const transformedData = response.data.map((airport) => ({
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
        }));
        setAirportsApi(transformedData);
        //console.log("Response Airport Map", transformedData);
      })
      .catch((error) => {
        console.error(error);
      });

      actualizarTrayectorias();
  };

  const [showDownload, setShowDownload] = useState(false);
  const [iniDownload, setIniDownload] = useState('')
  const [finDownload, setFinDownload] = useState('')

  const downloadReport = (ini, fin) =>{
    axiosGetReport(ini,fin)
          .then(response=>{
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement('a');
            link.href = url;
            link.setAttribute('download', 'reporte.pdf'); // Nombre del archivo
            document.body.appendChild(link);
            link.click();
            document.body.removeChild(link);
            //console.log(response);
          })
          .catch(error=>{
            console.error(error);
          })
  }

  return (
    <userContext.Provider
        value={{
          isMini, setIsMini,
          statusBar, setStatusBar,
          envios, setEnvios,
          airports, setAirports,
          files, setFiles,
          headerText, setHeaderText,
          tipoSimulacion, setTipoSimulacion,
          fechaInicialSimulacion, setFechaInicialSimulacion,
          titleStatusBar, setTitleStatusBar,
          infoShipment, setInfoShipment,
          currentPage, setCurrentPage,
          searchedElement, setSearchedElement,
          enviosSimulacion, setEnviosSimulacion,
          aeropuertosSimulacion, setAeropuertosSimulacion,
          trayectoriasSimulacion, setTrayectoriasSimulacion,
          searchedEnvios,
          searchedAeropuertos,
          searchedTrayectorias,
          airportsApi,
          trayectoriasApi,
          actualizarEnvios,
          actualizarCapacidades,
          procesarEnvios, fetchData,
          totalCapacidadUsada, totalCapacidadTotal,
          totalVueloUsada, totalVueloTotal,
          searchId, setSearchId, // Añadir estos dos valores al contexto
          showDownload, setShowDownload,
          downloadReport,
          iniDownload, setIniDownload,
          finDownload, setFinDownload,
          arrEnvios, setArrEnvios
        }}
    >
        {children}
    </userContext.Provider>
  )
}

export {userContext, UserProvider}