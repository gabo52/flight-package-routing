import React, { useContext, useEffect, useState } from 'react';
import './index.css';
import { useNavigate } from 'react-router-dom';
import { userContext } from '@context/userContext/userContext';
import Box from '@mui/material/Box';
import { DataGrid } from '@mui/x-data-grid';
import { index as Modal } from '@modals/modalFull';
import { index as ResumeModal } from '@pages/Shipments/Modals/Resume';
import { formatDateTime } from '@utils/Date';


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
  const [selectedPack, setSelectedPack] = useState(0)

  const handleButtonClick = (id) => {
    // console.log(`Button clicked for row with id: ${id}`);
    setSelectedPack(id)
    setOpenModal(true);
    // Aquí puedes agregar el código que necesites para manejar el clic del botón
  };

  console.log(envios)

  const columns = [
    { field: 'idEnvio', headerName: 'Id Envio', width: 150, align: 'center', headerAlign: 'center' },
    { field: 'tracking', headerName: 'N° Tracking', width: 150, align: 'center', headerAlign: 'center' },
    { field: 'numPaquete', headerName: 'Id Paquete', width: 150, align: 'center', headerAlign: 'center' },
    { field: 'origen', headerName: 'Origen', width: 120, align: 'center', headerAlign: 'center' },
    { field: 'destino', headerName: 'Destino', width: 120, align: 'center', headerAlign: 'center' },
    { field: 'fecha', headerName: 'Fecha Entrega', width: 250, align: 'center', headerAlign: 'center' },
    {
      field: 'opciones',
      headerName: 'Opciones',
      width: 150,
      renderCell: (params) => (
        <button className="options" onClick={() => handleButtonClick(params.row.numPaquete)}>
          ruta de vuelo
        </button>
      ),
    },
  ];

  //Se llama al servicio para recuperar el objeto envio como tal 
  // useEffect(()=>{
  //   axiosGetShipmentById(envios.idEnvio)
  //   .then(response=>{
  //     console.log(response)
  //   })
  //   .catch(error=>{
  //     console.error('Error', error)
  //   })
  // },[rows])

  const handleBackClick = () => {
    setStatusBar('create');
    navigate('/user/shipments/create/data');
  };

  useEffect(() => {
    if (envios) {
      const newRows = envios.paquetes.map((paquete) => ({
        ...paquete,
        idEnvio: envios.idEnvio,
        tracking: envios.numeroTracking,
        origen: envios.aeropuertoOrigen ? envios.aeropuertoOrigen.nombre:'',
        destino: envios.aeropuertoDestino ? envios.aeropuertoDestino.nombre:'',
        fecha: formatDateTime(envios.horaMaximaLlegada),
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
          getRowId={(row) => row.numPaquete}
        />
      </Box>
      <button className="new" onClick={handleBackClick}>
        Crear otro pedido
      </button>

      {openModal && (
        <Modal>
          <ResumeModal setOpenModal={setOpenModal}
           envios={envios} 
           idPaquete={selectedPack}/>
        </Modal>
      )}
    </div>
  );
}

export { index };
