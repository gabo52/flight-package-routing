import { useContext, useEffect, useRef, useState } from "react";
import Table from "@components/Table/Table";
import { Tab, Tabs } from "@components/Tabs";

import "./index.css";
import { axiosGetAirports } from "../../Api/Airports";
import { axiosGetShipmentById, axiosGetShipments } from "@api/Shipments";
import MapView from "../../Components/MapView/MapView";
import { axiosGetFlights, axiosGetTrayectorias } from "../../Api/Flights";
import { Box } from "@mui/material";
import { DataGrid } from "@mui/x-data-grid";
import { index as Modal } from "@modals/modalFull";
import { index as ResumeModal } from "@pages/Shipments/Modals/Resume";
import { userContext } from "@context/userContext/userContext";
import { formatDateTimeGTM, formatDateTime } from "@utils/Date";

const columnasAeropuertos = [
  {
    field: "id",
    headerName: "ID",
    width: 150,
    align: "center",
    headerAlign: "center",
  },
  {
    field: "city",
    headerName: "CIUDAD",
    width: 150,
    align: "center",
    headerAlign: "center",
  },
  {
    field: "pais",
    headerName: "PAÍS",
    width: 150,
    align: "center",
    headerAlign: "center",
  },
  {
    field: "capacity_use",
    headerName: "CAPACIDAD USADA",
    width: 150,
    align: "center",
    headerAlign: "center",
  },
  {
    field: "capacity_total",
    headerName: "CAPACIDAD TOTAL",
    width: 150,
    align: "center",
    headerAlign: "center",
  },
  {
    field: "status",
    headerName: "ESTADO",
    width: 120,
    align: "center",
    headerAlign: "center",
  },
];

const columnsEnvios2 = [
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
/******************************************************************************************************************************************************************************** */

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
          id: shipment.idEnvio,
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
        //console.log("transformedData: ", transformedData);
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

  const { envios, setEnvios } = useContext(userContext);
  const [selectedPack, setSelectedPack] = useState(1);
  const [openModal, setOpenModal] = useState(false);

  const columnsEnvios = [
    {
      field: "ID",
      headerName: "ID",
      width: 80,
      align: "center",
      headerAlign: "center",
    },
    {
      field: "Continente_origen",
      headerName: "Continente Origen",
      width: 150,
      align: "center",
      headerAlign: "center",
    },
    {
      field: "Ciudad_Origen",
      headerName: "Ciudad Origen",
      width: 150,
      align: "center",
      headerAlign: "center",
    },
    {
      field: "Continente_destino",
      headerName: "Continente Destino",
      width: 150,
      align: "center",
      headerAlign: "center",
    },
    {
      field: "Ciudad_Destino",
      headerName: "Ciudad Destino",
      width: 150,
      align: "center",
      headerAlign: "center",
    },
    {
      field: "Registro",
      headerName: "Registro",
      width: 250,
      align: "center",
      headerAlign: "center",
    },
    {
      field: "Estado",
      headerName: "Estado",
      width: 150,
      align: "center",
      headerAlign: "center",
    },
    {
      field: "opciones",
      headerName: "Opciones",
      width: 150,
      renderCell: (params) => (
        <button
          className="options"
          onClick={() => handleButtonClick(params.row.id)}
        >
          ruta de vuelo
        </button>
      ),
    },
  ];

  const handleButtonClick = (id) => {
    //console.log(`Button clicked for row with id: ${id}`);
    axiosGetShipmentById(id)
      .then((response) => {
        // console.log(reponse);
        setEnvios(response.data);
        setSelectedPack(1);
        setOpenModal(true);
      })
      .catch((error) => {
        console.error(error);
      });
    // setSelectedPack(id)
    // setOpenModal(true);
    // Aquí puedes agregar el código que necesites para manejar el clic del botón
  };

  const [horaReal, setHoraReal] = useState(new Date());

  useEffect(() => {
    const interval = setInterval(() => {
      const newTime = new Date();
      newTime.setDate(newTime.getDate() + 7);
      newTime.setHours(newTime.getHours() - 6);
      newTime.setMinutes(newTime.getMinutes() - 20);
      setHoraReal(newTime);
    }, 1000);

    return () => clearInterval(interval); // Limpia el intervalo al desmontar el componente
  }, []);

  return (
    <div className="main-content-shipment">
      <Tabs>
        <Tab label="MAPA">
          <div className="content-map">
            <div className="tools">
              <div className="row">
                <label>Fecha actual: </label>
                <span>{formatDateTime(horaReal)}</span>
                {/* <span>{formatDateTimeGTM(horaReal,'-5')}</span> */}
              </div>
            </div>
            <MapView trayectorias={trayectoriasApi} aeropuertos={airportsApi} />
          </div>
        </Tab>
        <Tab label="AEROPUERTOS">
          <Box sx={{ height: 500, width: "75%" }}>
            <DataGrid
              rows={airportsApi}
              columns={columnasAeropuertos}
              initialState={{
                pagination: {
                  paginationModel: {
                    pageSize: 7,
                  },
                },
              }}
              pageSizeOptions={[5]}
              checkboxSelection
              disableRowSelectionOnClick
            />
          </Box>
        </Tab>
        <Tab label="ENVÍOS">
          <Box sx={{ height: 500, width: "88%" }}>
            <DataGrid
              rows={enviosApi}
              columns={columnsEnvios}
              getRowId={(row) => row.ID}
              initialState={{
                pagination: {
                  paginationModel: {
                    pageSize: 7,
                  },
                },
              }}
              pageSizeOptions={[5]}
              checkboxSelection
              disableRowSelectionOnClick
            />
          </Box>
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
      {openModal && (
        <Modal>
          <ResumeModal
            setOpenModal={setOpenModal}
            envios={envios}
            idPaquete={selectedPack}
          />
        </Modal>
      )}
    </div>
  );
}
