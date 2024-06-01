import React, { useContext, useState } from 'react'
import './index.css'
import { useNavigate } from 'react-router-dom';
import { userContext } from '@context/userContext/userContext';
import Box from '@mui/material/Box';
import { DataGrid } from '@mui/x-data-grid';
import {index as Modal} from '@modals/modalFull'
import { index as ResumeModal} from '@pages/Shipments/Modals/Resume'

function index() {

  const navigate = useNavigate();
  const {statusBar, setStatusBar,
    envios, setEnvios,
    airports, setAirports
  } = useContext(userContext);

  const [openModal, setOpenModal] = useState(false);
  //console.log(envios);

  const handleButtonClick = (id) => {
    console.log(`Button clicked for row with id: ${id}`);
    setOpenModal(true);
    // Aquí puedes agregar el código que necesites para manejar el clic del botón
  }

  const columns = [
    {field: 'id', headerName: 'ID Envio', width:20},
    {field: 'idPaquete', headerName: 'Id Paquete', width:150},
    {field: 'tracking', headerName: 'N° Tracking', width:150},
    {field: 'idEnvio', headerName: 'Id Envio', width:150},
    {field: 'origen', headerName: 'Origen', width:100},
    {field: 'destino', headerName: 'Destino', width:100},
    {field: 'fecha', headerName: 'Fecha Entrega', width:150},
    {
      field: 'opciones',
      headerName: 'Opciones',
      width: 150,
      renderCell: (params) => (
        <button className='options'
          onClick={() => handleButtonClick(params.row.id)}
        >
          ruta de vuelo
        </button>
      ),
    },,
  ] 

  const rows = [
    {
    id:1,
    idPaquete: 1, 
    tracking: envios.numeroTracking,
    idEnvio: envios.idEnvio,
    origen: envios && envios.aeropuertoOrigen?(airports.find(a => a.id === envios.aeropuertoOrigen.id)).nombre:"No hay",
    destino: envios && envios.aeropuertoDestino?(airports.find(a => a.id === envios.aeropuertoDestino.id)).nombre:"No hay",
    fecha:envios.horaEstimadaLlegada,
    opciones:null,
  },
  {
    id:2,
    idPaquete: 1, 
    tracking: envios.numeroTracking,
    idEnvio: envios.idEnvio,
    origen: envios && envios.aeropuertoOrigen?(airports.find(a => a.id === envios.aeropuertoOrigen.id)).nombre:"No hay",
    destino: envios && envios.aeropuertoDestino?(airports.find(a => a.id === envios.aeropuertoDestino.id)).nombre:"No hay",
    fecha:envios.horaEstimadaLlegada,
    opciones:null,
  },
  {
    id:3,
    idPaquete: 1, 
    tracking: envios.numeroTracking,
    idEnvio: envios.idEnvio,
    origen: envios && envios.aeropuertoOrigen?(airports.find(a => a.id === envios.aeropuertoOrigen.id)).nombre:"No hay",
    destino: envios && envios.aeropuertoDestino?(airports.find(a => a.id === envios.aeropuertoDestino.id)).nombre:"No hay",
    fecha:envios.horaEstimadaLlegada,
    opciones:null,
  }
  ]
  //rows.push(envios);
  console.log(rows)

  const handleBackClick = () =>{
    setStatusBar('create');
    navigate('/user/shipments/create/data');
  }

  return (
    <div className='main-resume'>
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
          />
      </Box>
      <button className='new' onClick={handleBackClick}>Crear otro pedido</button>

      {openModal && 
        <Modal>
          <ResumeModal setOpenModal={setOpenModal}/>
        </Modal>}
    </div>
  )
}

export {index}