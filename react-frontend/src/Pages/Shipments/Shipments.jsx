import React, { useEffect, useState } from "react";
import Table from "@components/Table/Table";
import { Tab, Tabs } from "@components/Tabs";

import "./index.css";
import { axiosGetAirports } from "../../Api/Airports";
import axios from "axios";
import { axiosGetShipments } from "../../Api/Shipments";
import MapView from "../../Components/MapView/MapView";
import { axiosGetFlights } from "../../Api/Flights";
// Datos de ejemplo para la tabla
const AirportData = [
  {
    id: 1,
    city: "LIMA",
    pais: "PERÚ",
    capacity_use: 100,
    capacity_total: 1200,
    status: "estado",
  },
  {
    id: 2,
    city: "MADRID",
    pais: "ESPAÑA",
    capacity_use: 800,
    capacity_total: 1000,
    status: "activo",
  },
  {
    id: 3,
    city: "NEW YORK",
    pais: "USA",
    capacity_use: 600,
    capacity_total: 800,
    status: "inactivo",
  },
  {
    id: 4,
    city: "PARIS",
    pais: "FRANCIA",
    capacity_use: 400,
    capacity_total: 700,
    status: "activo",
  },
  {
    id: 5,
    city: "TOKYO",
    pais: "JAPÓN",
    capacity_use: 700,
    capacity_total: 900,
    status: "activo",
  },
  {
    id: 6,
    city: "LONDON",
    pais: "UK",
    capacity_use: 900,
    capacity_total: 1100,
    status: "estado",
  },
  {
    id: 7,
    city: "BERLIN",
    pais: "ALEMANIA",
    capacity_use: 600,
    capacity_total: 750,
    status: "activo",
  },
  {
    id: 8,
    city: "ROME",
    pais: "ITALIA",
    capacity_use: 300,
    capacity_total: 500,
    status: "inactivo",
  },
  {
    id: 9,
    city: "SYDNEY",
    pais: "AUSTRALIA",
    capacity_use: 200,
    capacity_total: 300,
    status: "activo",
  },
  {
    id: 10,
    city: "TORONTO",
    pais: "CANADÁ",
    capacity_use: 500,
    capacity_total: 600,
    status: "inactivo",
  },
];
const columnsAirport = [
  { key: "id", title: "ID" },
  { key: "city", title: "CIUDAD" },
  { key: "pais", title: "PAÍS" },
  { key: "capacity_use", title: "CAPACIDAD USADA" },
  { key: "capacity_total", title: "CAPACIDAD TOTAL" },
  { key: "status", title: "ESTADO" },
];
const enviosData = [
  {
    ID: "AX1UB10",
    Continente_origen: "LATAM",
    Ciudad_Origen: "LIMA",
    Continente_destino: "EU",
    Ciudad_Destino: "BARCELONA",
    Registro: "02/04/2024-08:00 a.m.",
    Estado: "En curso",
  },
  {
    ID: "BX2CN21",
    Continente_origen: "NORAM",
    Ciudad_Origen: "NUEVA YORK",
    Continente_destino: "EU",
    Ciudad_Destino: "LONDRES",
    Registro: "05/04/2024-10:30 a.m.",
    Estado: "Programado",
  },
  {
    ID: "CX3DN32",
    Continente_origen: "NORAM",
    Ciudad_Origen: "LOS ÁNGELES",
    Continente_destino: "ASIA",
    Ciudad_Destino: "TOKIO",
    Registro: "10/04/2024-03:45 p.m.",
    Estado: "En curso",
  },
  {
    ID: "DX4EO43",
    Continente_origen: "EU",
    Ciudad_Origen: "MADRID",
    Continente_destino: "AF",
    Ciudad_Destino: "CIUDAD DEL CABO",
    Registro: "15/04/2024-09:15 a.m.",
    Estado: "Completado",
  },
  {
    ID: "EX5FP54",
    Continente_origen: "ASIA",
    Ciudad_Origen: "SINGAPUR",
    Continente_destino: "OC",
    Ciudad_Destino: "SÍDNEY",
    Registro: "20/04/2024-11:00 a.m.",
    Estado: "Programado",
  },
  {
    ID: "FX6GQ65",
    Continente_origen: "LATAM",
    Ciudad_Origen: "BUENOS AIRES",
    Continente_destino: "LATAM",
    Ciudad_Destino: "SÃO PAULO",
    Registro: "25/04/2024-02:30 p.m.",
    Estado: "En curso",
  },
  {
    ID: "GX7HR76",
    Continente_origen: "EU",
    Ciudad_Origen: "ROMA",
    Continente_destino: "EU",
    Ciudad_Destino: "PARÍS",
    Registro: "30/04/2024-08:45 a.m.",
    Estado: "Programado",
  },
];
const columnsEnvios = [
  { key: "ID", title: "ID" },
  { key: "Continente_origen", title: "Continente Origen" },
  { key: "Ciudad_Origen", title: "Ciudad Origen" },
  { key: "Continente_destino", title: "Continente Destino" },
  { key: "Ciudad_Destino", title: "Ciudad Destino" },
  { key: "Registro", title: "Registro" },
  { key: "Estado", title: "Estado" },
];

const packagesData = [
  {
    ID_RASTREO: "AX1UB10",
    ID_ENVÍO: "0000001",
    ID_PAQUETE: "2",
    ORIGEN: "LIMA",
    DESTINO: "CHIL",
    REGISTRO: "02/04/2024-08:00 a.m.",
  },
  {
    ID_RASTREO: "BX2CN21",
    ID_ENVÍO: "0000002",
    ID_PAQUETE: "5",
    ORIGEN: "NUEVA YORK",
    DESTINO: "LONDRES",
    REGISTRO: "05/04/2024-10:30 a.m.",
  },
  {
    ID_RASTREO: "CX3DN32",
    ID_ENVÍO: "0000003",
    ID_PAQUETE: "9",
    ORIGEN: "LOS ÁNGELES",
    DESTINO: "TOKIO",
    REGISTRO: "10/04/2024-03:45 p.m.",
  },
  {
    ID_RASTREO: "DX4EO43",
    ID_ENVÍO: "0000004",
    ID_PAQUETE: "12",
    ORIGEN: "MADRID",
    DESTINO: "CIUDAD DEL CABO",
    REGISTRO: "15/04/2024-09:15 a.m.",
  },
  {
    ID_RASTREO: "EX5FP54",
    ID_ENVÍO: "0000005",
    ID_PAQUETE: "17",
    ORIGEN: "SINGAPUR",
    DESTINO: "SÍDNEY",
    REGISTRO: "20/04/2024-11:00 a.m.",
  },
  {
    ID_RASTREO: "FX6GQ65",
    ID_ENVÍO: "0000006",
    ID_PAQUETE: "21",
    ORIGEN: "BUENOS AIRES",
    DESTINO: "SÃO PAULO",
    REGISTRO: "25/04/2024-02:30 p.m.",
  },
  {
    ID_RASTREO: "GX7HR76",
    ID_ENVÍO: "0000007",
    ID_PAQUETE: "25",
    ORIGEN: "ROMA",
    DESTINO: "PARÍS",
    REGISTRO: "30/04/2024-08:45 a.m.",
  },
];
const columnsPackages = [
  { key: "ID_RASTREO", title: "ID de Rastreo" },
  { key: "ID_ENVÍO", title: "ID de Envío" },
  { key: "ID_PAQUETE", title: "ID de Paquete" },
  { key: "ORIGEN", title: "Origen" },
  { key: "DESTINO", title: "Destino" },
  { key: "REGISTRO", title: "Registro" },
];

const trayectorias2 = [
  {
    nombreOrigen: "Bogota",
    ciudadOrigen: "Bogota",
    longitudOrigen: -74.1469,
    latitudOrigen: 4.70159,
    nombreDestino: "Quito",
    ciudadDestino: "Quito",
    longitudDestino: -78.5253,
    latitudDestino: 0.11322,
    inicio: "2024-06-04T17:01:00-05:00",
    fin: "2024-06-04T18:59:50-05:00",
    idAeropuertoOrigen: 1,
    idAeropuertoDestino: 2,
    capacidadTotal: 430,
    capacidadTotalDisponible: 410,
  },
  {
    nombreOrigen: "Berlin",
    ciudadOrigen: "Berlin, Germany.",
    longitudOrigen: 13.4017,
    latitudOrigen: 52.47389,
    nombreDestino: "Uruguay",
    ciudadDestino: "Uruguay",
    longitudDestino: -56.0036,
    latitudDestino: -34.78944,
    inicio: "2024-06-04T17:00:00-05:00",
    fin: "2024-06-04T18:50:59-05:00",
    idAeropuertoOrigen: 12,
    idAeropuertoDestino: 26,
    capacidadTotal: 430,
    capacidadTotalDisponible: 310,
  },
  {
    nombreOrigen: "Bogota",
    ciudadOrigen: "Bogota",
    longitudOrigen: -74.1469,
    latitudOrigen: 4.70159,
    nombreDestino: "Berlin",
    ciudadDestino: "Alemania",
    longitudDestino: 13.4017,
    latitudDestino: 52.47389,
    inicio: "2024-06-04T17:00:00-05:00",
    fin: "2024-06-04T18:50:55-05:00",
    idAeropuertoOrigen: 12,
    idAeropuertoDestino: 1,
    capacidadTotal: 430,
    capacidadTotalDisponible: 10,
  },
];

export default function Shipments() {
  //  const [activeTab, setActiveTab] = useState("envios"); // 'envios' es el tab inicial
  const [airportsPage, setAirportsPage] = useState(1);
  const [enviosPage, setEnviosPage] = useState(1);
  const [packagesPage, setPackagesPage] = useState(1);

  /*
  [
    {
        "codigo": "SKBO",
        "idAeropuerto": 1,
        "horario": "-5",
        "nombre": "Bogota",
        "capacidadTotalAlmacen": 430,
        "latitud": 4.70159,
        "longitud": -74.1469,
        "ciudad": null,
        "continente": "America-del-Sur",
        "activo": true,
        "almacenamientoPorIntervalo": {}
    },
    {
        "codigo": "SEQM",
        "idAeropuerto": 2,
        "horario": "-5",
        "nombre": "Quito",
        "capacidadTotalAlmacen": 410,
        "latitud": 0.11322,
        "longitud": -78.5253,
        "ciudad": null,
        "continente": "America-del-Sur",
        "activo": true,
        "almacenamientoPorIntervalo": {
            "2024-01-03 6:00": 2,
            "2024-01-03 5:00": 2,
            "2024-01-03 3:00": 2,
            "2024-01-03 4:00": 2,
            "2024-01-03 2:00": 2,
            "2024-01-03 1:00": 2
        }
    }
]
  
  
  */
  const [airportsApi, setAirportsApi] = useState([]);

  useEffect(() => {
    const fetchAirports = async () => {
      try {
        const response = await axiosGetAirports();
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
        const response = await axiosGetAirports();
        return response.data;
      } catch (error) {
        console.error("Error fetching aeropuertos:", error);
        return [];
      }
    };

    const fetchVuelos = async () => {
      try {
        const response = await axiosGetFlights();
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
      //console.log("tenemos los vuelos: ", vuelos);
      const trayectorias = vuelos.map((vuelo) => {
        const origen = aeropuertosMap[vuelo.origen];
        const destino = aeropuertosMap[vuelo.destino];

        return {
          idAeropuertoOrigen: origen.idAeropuerto,
          idAeropuertoDestino: destino.idAeropuerto,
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
          capacidadTotal: vuelo.capacidadTotal,
          capacidadTotalDisponible: vuelo.capacidadDisponible,
        };
      });

      //setTrayectorias(trayectorias);
      setTrayectorias(trayectorias);
    };

    fetchData();
  }, []);
  /****ENVIOS******************************** */
  const [enviosApi, setEnviosApi] = useState([]);

  useEffect(() => {
    const fetchShipments = async () => {
      try {
        const response = await axiosGetShipments();
        const transformedData = response.data.map((shipment) => ({
          ID: shipment.idEnvio,
          Continente_origen: shipment.aeropuertoOrigen.continente,
          Ciudad_Origen: shipment.aeropuertoOrigen.nombre,
          Continente_destino: shipment.aeropuertoDestino.continente,
          Ciudad_Destino: shipment.aeropuertoDestino.nombre,
          Registro: shipment.horaCreacion
            ? (() => {
                const utcDate = new Date(shipment.horaCreacion);
                const peruDate = new Date(utcDate.getTime()); // Resta 5 horas para convertir de UTC a UTC-5
                return peruDate
                  .toLocaleString("es-PE", {
                    year: "numeric",
                    month: "2-digit",
                    day: "2-digit",
                    hour: "2-digit",
                    minute: "2-digit",
                    hour12: true,
                  })
                  .replace(",", " -");
              })()
            : "N/A",

          Estado: shipment.estado,
        }));
        setEnviosApi(transformedData);
      } catch (error) {
        console.error("Error fetching enviosAPI:", error);
      }
    };

    const intervalId = setInterval(fetchShipments, 2000);
    return () => {
      clearInterval(intervalId);
    };
  }, []);
  /*****ENVIOS******************************** */

  return (
    <div className="main-content-shipment">
      <Tabs>
        <Tab label="MAPA">
          {trayectorias.length > 0 ? (
            <div className="content-map">
              <MapView trayectorias={trayectorias} aeropuertos={airportsApi} />
            </div>
          ) : (
            <div>Cargando trayectorias...</div>
          )}
        </Tab>
        <Tab label="AEROPUERTOS">
          <Table
            tableId="table-airports"
            columns={columnsAirport}
            data={airportsApi}
            pageSize={10}
            currentPage={airportsPage}
            setCurrentPage={setAirportsPage}
          />
        </Tab>
        <Tab label="ENVÍOS">
          {enviosApi.length > 0 ? (
            <Table
              tableId="table-envios"
              columns={columnsEnvios}
              data={enviosApi}
              pageSize={10}
              currentPage={enviosPage}
              setCurrentPage={setEnviosPage}
            />
          ) : (
            <div>Cargando envíos...</div>
          )}
        </Tab>
        <Tab label="PAQUETES">
          <Table
            tableId="table-packages"
            columns={columnsPackages}
            data={packagesData}
            pageSize={10}
            currentPage={packagesPage}
            setCurrentPage={setPackagesPage}
          />
        </Tab>
      </Tabs>
    </div>
  );
}
