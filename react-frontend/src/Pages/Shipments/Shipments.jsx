import { useEffect, useState } from "react";
import Table from "@components/Table/Table";
import { Tab, Tabs } from "@components/Tabs";

import "./index.css";
import { axiosGetAirports } from "../../Api/Airports";
import { axiosGetShipments } from "../../Api/Shipments";
import MapView from "../../Components/MapView/MapView";
import { axiosGetFlights, axiosGetTrayectorias } from "../../Api/Flights";
const columnsAirport = [
  { key: "id", title: "ID" },
  { key: "city", title: "CIUDAD" },
  { key: "pais", title: "PAÍS" },
  { key: "capacity_use", title: "CAPACIDAD USADA" },
  { key: "capacity_total", title: "CAPACIDAD TOTAL" },
  { key: "status", title: "ESTADO" },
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

export default function Shipments() {
  // ----------------------------- ESTADOS -----------------------------
  const [airportsPage, setAirportsPage] = useState(1);
  const [enviosPage, setEnviosPage] = useState(1);
  const [packagesPage, setPackagesPage] = useState(1);
  const [airportsApi, setAirportsApi] = useState([]);

  //---------------- API AEROPUERTOS ----------------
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
  // ----------------------------- FIN API AEROPUERTOS -----------------------------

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

    fetchShipments();
  }, []);

  // ----------------------------- API RUTAS EN TIEMPO REAL -----------------------------
  const [trayectoriasApi, setTrayectoriasApi] = useState([]);
  useEffect(() => {
    const fetchTrayectorias = async () => {
      try {
        const response = await axiosGetTrayectorias();
        //setTrayectoriasApi(response.data);
        const transformedTrayectorias = response.data.map((vuelo) => ({
          ...vuelo,
          inicio: vuelo.horaRealSalidaOrigen || vuelo.inicio,
          fin: vuelo.horaRealLlegadaDestino || vuelo.fin,
        }));
        setTrayectoriasApi(transformedTrayectorias);
      } catch (error) {
        console.error("Error fetching trayectorias:", error);
      }
    };

    const intervalId = setInterval(fetchTrayectorias, 2000);
    return () => {
      clearInterval(intervalId);
    };
  }, []);
  // ----------------------------- FIN API RUTAS EN TIEMPO REAL -----------------------------
  return (
    <div className="main-content-shipment">
      <Tabs>
        <Tab label="MAPA">
          {trayectorias.length > 0 ? (
            <div className="content-map">
              <MapView
                trayectorias={trayectoriasApi}
                aeropuertos={airportsApi}
              />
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
        {/*
       <Tab label="PAQUETES">
          <Table
            tableId="table-packages"
            columns={columnsPackages}
            data={packagesData}
            pageSize={10}
            currentPage={packagesPage}
            setCurrentPage={setPackagesPage}
          />
        </Tab> */}
      </Tabs>
    </div>
  );
}
