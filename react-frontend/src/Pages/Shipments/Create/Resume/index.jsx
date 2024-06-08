import React, { useContext, useEffect, useState } from 'react';
import './index.css';
import { useNavigate } from 'react-router-dom';
import { userContext } from '@context/userContext/userContext';
import Box from '@mui/material/Box';
import { DataGrid } from '@mui/x-data-grid';
import { index as Modal } from '@modals/modalFull';
import { index as ResumeModal } from '@pages/Shipments/Modals/Resume';

function index() {
  const navigate = useNavigate();
  const {
    statusBar,
    setStatusBar,
    envios,
    setEnvios,
    airports,
    setAirports,
  } = useContext(userContext);

  const [openModal, setOpenModal] = useState(false);
  const [rows, setRows] = useState([]);

  const handleButtonClick = (id) => {
    console.log(`Button clicked for row with id: ${id}`);
    setOpenModal(true);
    // Aquí puedes agregar el código que necesites para manejar el clic del botón
  };

  const columns = [
    { field: 'idEnvio', headerName: 'Id Envio', width: 150, align: 'center', headerAlign: 'center' },
    { field: 'tracking', headerName: 'N° Tracking', width: 150, align: 'center', headerAlign: 'center' },
    { field: 'idPaquete', headerName: 'Id Paquete', width: 150, align: 'center', headerAlign: 'center' },
    { field: 'origen', headerName: 'Origen', width: 120, align: 'center', headerAlign: 'center' },
    { field: 'destino', headerName: 'Destino', width: 120, align: 'center', headerAlign: 'center' },
    { field: 'fecha', headerName: 'Fecha Entrega', width: 250, align: 'center', headerAlign: 'center' },
    {
      field: 'opciones',
      headerName: 'Opciones',
      width: 150,
      renderCell: (params) => (
        <button className="options" onClick={() => handleButtonClick(params.row.id)}>
          ruta de vuelo
        </button>
      ),
    },
  ];

  const handleBackClick = () => {
    setStatusBar('create');
    navigate('/user/shipments/create/data');
  };

  // Función para buscar el nombre del aeropuerto por id
  const findAirportNameById = (id) => {
    const airport = airports.find(airport => airport.idAeropuerto === id);
    return airport ? airport.nombre : '';
  };

  useEffect(() => {
    if (envios) {
      const newRows = envios.paquetes.map((paquete) => ({
        ...paquete,
        idEnvio: envios.idEnvio,
        tracking: envios.numeroTracking,
        origen: findAirportNameById(envios.aeropuertoOrigen ? envios.aeropuertoOrigen.idAeropuerto : '-1'),
        destino: findAirportNameById(envios.aeropuertoDestino ? envios.aeropuertoDestino.idAeropuerto : '-1'),
        fecha: envios.horaMaximaLlegada,
      }));
      setRows(newRows);
    }
  }, [envios]);

  
  return (
    <div className="main-resume">
      <Box sx={{ height: 400, width: '100%' }}>
        <DataGrid
          rows={rows}
          columns={columns}
          initialState={{
            pagination: {
              paginationModel: {
                pageSize: 5,
              },
            },
          }}
          pageSizeOptions={[5]}
          checkboxSelection
          disableRowSelectionOnClick
          getRowId={(row) => row.idPaquete}
        />
      </Box>
      <button className="new" onClick={handleBackClick}>
        Crear otro pedido
      </button>

      {openModal && (
        <Modal>
          <ResumeModal setOpenModal={setOpenModal} />
        </Modal>
      )}
    </div>
  );
}

export { index };
