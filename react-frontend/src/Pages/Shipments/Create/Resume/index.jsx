import React, { useContext } from 'react'
import './index.css'
import { useNavigate } from 'react-router-dom';
import { userContext } from '@context/userContext/userContext';
import Box from '@mui/material/Box';
import { DataGrid } from '@mui/x-data-grid';

function index() {

  const navigate = useNavigate();
  const {statusBar, setStatusBar} = useContext(userContext);

  const columns = [
    {field: 'idPaquete', headerName: 'Id Paquete', width:150},
    {field: 'tracking', headerName: 'N° Tracking', width:150},
    {field: 'idEnvio', headerName: 'Id Envio', width:150},
    {field: 'origen', headerName: 'Origen', width:100},
    {field: 'destino', headerName: 'Destino', width:100},
    {field: 'fecha', headerName: 'Fecha Entrega', width:150},
    {field: 'opciones', headerName: 'Opciones', width:100},
  ] 

  const rows = [

  ]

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
    </div>
  )
}

export {index}