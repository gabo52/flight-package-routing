import { useContext, useEffect, useRef, useState } from "react";
import Table from "@components/Table/Table";
import { Tab, Tabs } from "@components/Tabs";

import "./index.css";
import { axiosGetAirports } from "../../Api/Airports";
import { axiosGetPaginaEnvios, axiosGetShipmentById } from "@api/Shipments";
import MapView from "../../Components/MapView/MapView";
import { axiosGetTrayectorias } from "../../Api/Flights";
import { Box } from "@mui/material";
import { DataGrid } from "@mui/x-data-grid";
import { index as Modal } from "@modals/modalFull";
import { index as ResumeModal } from "@pages/Shipments/Modals/Resume";
import { userContext } from "@context/userContext/userContext";
import { ahoraGMT, formatDateTime } from "@utils/Date";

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

const ESPERA_MAPA = 5000;
// Los vuelos que salen antes de la siguiente consulta también deben aparecer
const MARGEN_MAPA = 60000;

export default function Shipments() {
  // ----------------------------- ESTADOS -----------------------------
  const [airportsPage, setAirportsPage] = useState(1);
  const [enviosPage, setEnviosPage] = useState(1);
  const [packagesPage, setPackagesPage] = useState(1);
  const [airportsApi, setAirportsApi] = useState([]);
  const [sinServidor, setSinServidor] = useState(false);

  //---------------- API AEROPUERTOS ----------------
  useEffect(() => {
    const fetchAirports = async () => {
      try {
        const response = await axiosGetAirports();
        const horaActual = `${ahoraGMT().slice(0, 13)}:00`;
        const transformedData = response.data.map((airport) => ({
          id: airport.idAeropuerto,
          city: airport.nombre,
          pais: airport.pais,
          capacity_use:
            airport.almacenamientoPorIntervalo[horaActual] || 0,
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

    // Se repite cuando el servidor vuelve a responder
    if (!sinServidor) fetchAirports();
  }, [sinServidor]);
  // ----------------------------- FIN API AEROPUERTOS -----------------------------

  /****ENVIOS******************************** */
  const [paginaEnvios, setPaginaEnvios] = useState({ page: 0, pageSize: 7 });
  const [ordenEnvios, setOrdenEnvios] = useState([]);
  const [enviosApi, setEnviosApi] = useState({ total: 0, envios: [] });
  const [cargandoEnvios, setCargandoEnvios] = useState(true);
  const [errorEnvios, setErrorEnvios] = useState(false);

  // El servidor manda solo la página que se ve: con miles de envíos, la lista completa pesa demasiado
  useEffect(() => {
    if (sinServidor) return;
    let vigente = true;
    setCargandoEnvios(true);
    axiosGetPaginaEnvios(paginaEnvios.page, paginaEnvios.pageSize, ordenEnvios[0]?.field, ordenEnvios[0]?.sort)
      .then((response) => {
        if (!vigente) return;
        setEnviosApi(response.data);
        setErrorEnvios(false);
      })
      .catch((error) => {
        if (!vigente) return;
        console.error("Error fetching enviosAPI:", error);
        setErrorEnvios(true);
      })
      .finally(() => vigente && setCargandoEnvios(false));
    return () => { vigente = false; };
  }, [paginaEnvios, ordenEnvios, sinServidor]);

  // ----------------------------- API RUTAS EN TIEMPO REAL -----------------------------
  const [trayectoriasApi, setTrayectoriasApi] = useState([]);
  // Pide solo los vuelos que están en el aire. Cada consulta espera a la anterior
  useEffect(() => {
    let vigente = true;
    let temporizador;
    const fetchTrayectorias = async () => {
      try {
        const hasta = new Date(Date.now() + MARGEN_MAPA).toISOString().slice(0, 19);
        const response = await axiosGetTrayectorias(ahoraGMT(), hasta);
        if (!vigente) return;
        setTrayectoriasApi(response.data);
        setSinServidor(false);
      } catch (error) {
        console.error("Error fetching trayectorias:", error);
        if (vigente) setSinServidor(true);
      }
      if (vigente) temporizador = setTimeout(fetchTrayectorias, ESPERA_MAPA);
    };

    fetchTrayectorias();
    return () => {
      vigente = false;
      clearTimeout(temporizador);
    };
  }, []);
  // ----------------------------- FIN API RUTAS EN TIEMPO REAL -----------------------------

  const { envios, setEnvios } = useContext(userContext);
  const [selectedPack, setSelectedPack] = useState(1);
  const [openModal, setOpenModal] = useState(false);

  const columnsEnvios = [
    {
      field: "idEnvio",
      headerName: "ID",
      width: 80,
      align: "center",
      headerAlign: "center",
    },
    {
      field: "continenteOrigen",
      headerName: "Continente Origen",
      width: 150,
      align: "center",
      headerAlign: "center",
    },
    {
      field: "ciudadOrigen",
      headerName: "Ciudad Origen",
      width: 150,
      align: "center",
      headerAlign: "center",
    },
    {
      field: "continenteDestino",
      headerName: "Continente Destino",
      width: 150,
      align: "center",
      headerAlign: "center",
    },
    {
      field: "ciudadDestino",
      headerName: "Ciudad Destino",
      width: 150,
      align: "center",
      headerAlign: "center",
    },
    {
      field: "horaCreacion",
      headerName: "Registro (GMT)",
      valueFormatter: ({ value }) => value ? formatDateTime(value) : "",
      width: 250,
      align: "center",
      headerAlign: "center",
    },
    {
      field: "estado",
      headerName: "Estado",
      width: 150,
      align: "center",
      headerAlign: "center",
    },
    {
      field: "opciones",
      headerName: "Opciones",
      width: 150,
      sortable: false,
      renderCell: (params) => (
        <button
          className="options"
          onClick={() => handleButtonClick(params.row.idEnvio)}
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

  const [horaReal, setHoraReal] = useState(ahoraGMT());

  useEffect(() => {
    const interval = setInterval(() => {
      setHoraReal(ahoraGMT());
    }, 1000);

    return () => clearInterval(interval); // Limpia el intervalo al desmontar el componente
  }, []);

  return (
    <div className="main-content-shipment">
      {sinServidor && <p className="aviso-servidor" role="alert">El servidor no responde: los datos pueden estar anticuados. Se reintentará en unos segundos.</p>}
      <Tabs>
        <Tab label="MAPA">
          <div className="content-map">
            <div className="tools">
              <div className="row">
                <label>Fecha actual (GMT): </label>
                <span>{formatDateTime(horaReal)}</span>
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
            {errorEnvios && <p role="alert">No se pudieron consultar los envíos. Comprueba que el servidor esté en marcha.</p>}
            <DataGrid
              rows={enviosApi.envios}
              rowCount={enviosApi.total}
              columns={columnsEnvios}
              getRowId={(row) => row.idEnvio}
              loading={cargandoEnvios}
              paginationMode="server"
              paginationModel={paginaEnvios}
              onPaginationModelChange={setPaginaEnvios}
              sortingMode="server"
              sortModel={ordenEnvios}
              onSortModelChange={setOrdenEnvios}
              disableColumnFilter
              pageSizeOptions={[7]}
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
