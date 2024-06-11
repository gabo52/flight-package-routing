import React, { createContext, useEffect, useState } from "react";

const userContext = createContext();
function UserProvider({children}) {
  const [isMini, setIsMini] = useState(false);
  const [statusBar, setStatusBar] = useState('create');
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
  const [airports, setAirports] = useState([]);
  const [files, setFiles] = useState([]);
  
  // useEffect(()=>{
  //   console.log(envios);
  // },[envios])

  const [headerText, setHeaderText] = useState('Inicio');

  const [tipoSimulacion, setTipoSimulacion] = useState('Semanal');
  const [fechaInicialSimulacion, setFechaInicialSimulacion] = useState(null);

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
          fechaInicialSimulacion, setFechaInicialSimulacion
        }}
    >
        {children}
    </userContext.Provider>
  )
}

export {userContext, UserProvider}