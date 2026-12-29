import React, { useContext, useEffect, useState } from 'react';
import './index.css';
import { useLocation, useNavigate } from 'react-router-dom';
import { userContext } from '@context/userContext/userContext';
import Box from '@mui/material/Box';
import { DataGrid } from '@mui/x-data-grid';
import { index as Modal } from '@modals/modalFull';
import { index as ResumeModal } from '@pages/Shipments/Modals/Resume';
import { formatDateTime } from '@utils/Date';
import { explicarRechazo } from '@utils/rechazo';
import Arrow from '@assets/Icons/next.png'



function index() {
  const location = useLocation();
  const {from} = location.state || {};

  const navigate = useNavigate();
  const {
    statusBar,
    setStatusBar,
    envios,
    setEnvios,
    airports,
    setAirports,
    arrEnvios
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
    { field: 'tracking', headerName: 'N° de rastreo', width: 150, align: 'center', headerAlign: 'center' },
    { field: 'numPaquete', headerName: 'Id Paquete', width: 150, align: 'center', headerAlign: 'center' },
    { field: 'origen', headerName: 'Origen', width: 120, align: 'center', headerAlign: 'center' },
    { field: 'destino', headerName: 'Destino', width: 120, align: 'center', headerAlign: 'center' },
    { field: 'fecha', headerName: 'Fecha Creación', width: 250, align: 'center', headerAlign: 'center' },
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
        fecha: formatDateTime(envios.horaCreacion),
      }));
      setRows(newRows);
    }
  }, [envios]);

  const [currentPackage, setCurrenPackage] = useState(1);
  const [blockedRight, setBlockedRight] = useState(false);
  const [blockedLeft, setBlockedLeft] = useState(false);

  const handleChangePackage = (option) =>{
    if(currentPackage > 1 && option == 'back'){
      setCurrenPackage(currentPackage-1);
    }
    else if(currentPackage < arrEnvios.length && option == 'next'){
    //else if(option == 'next'){
      setCurrenPackage(currentPackage+1);
    }
  }

  useEffect(()=>{
    if(currentPackage==1){
      setBlockedLeft(true)
      setBlockedRight(false)
    }
    else if(currentPackage == arrEnvios.length ){
      setBlockedLeft(false)
      setBlockedRight(true)
    }
    else{
      setBlockedLeft(false);
      setBlockedRight(false);
    }

    if(from=='masivo'){
      setEnvios(arrEnvios[currentPackage-1]);
    }
  },[currentPackage])

  
  return (
    <div className="main-resume">
      {from=='masivo' && <span>{`ENVIO #${currentPackage}`}</span>}
      {envios?.estado === 'Rechazado' && <p role='alert'>{`Envío rechazado. ${explicarRechazo(envios.motivoRechazo)}`}</p>}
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
      {/* <button className="new" onClick={handleBackClick}>
        Crear otro pedido
      </button> */}
      {from=='masivo' && <div className='navigation'>
        <button className={`nav back ${blockedLeft?'blocked':''}`} 
          onClick={()=>handleChangePackage('back')}
          disabled={blockedLeft}>
          <img className='go back' src={Arrow}/>
        </button>
        <div className='currentPack'>{currentPackage}</div>
        <button className={`nav next ${blockedRight?'blocked':''}`} 
          onClick={()=>handleChangePackage('next')} 
          disabled={blockedRight}>
          <img className='go next' src={Arrow}/>
        </button>
      </div>}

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
