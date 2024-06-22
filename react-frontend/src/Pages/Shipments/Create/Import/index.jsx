import React, { useContext } from 'react'
import './index.css'
import {index as UploadFile} from '@pages/Simulation/Configuration/Components/File'
import { userContext } from '@context/userContext/userContext';
import { useNavigate } from 'react-router-dom';

function index() {
  //Subida de archivos
  const {files, setFiles, setStatusBar} = useContext(userContext);

  const navigate = useNavigate();

  const handleLoadFile =() =>{
    const formData = new FormData();
    files.forEach(file => {
      formData.append('files', file);
    });
    //Llamar al servicio que carga archivos a la base de datos
    axiosPostFiles(formData)
    .then(response=>{
      console.log('Se subieron los archivos de manera correcta', response)
      //Falta servicio para procesar los envios
      setStatusBar('resume');
      navigate('/user/shipments/create/resume');
    })
    .catch(error=>{
      console.error(error)
    })
  }

  return (
    <div className='main-import--data'>
      <UploadFile />
      <button onClick={handleLoadFile} className='btn-sim'>Procesar</button>
    </div>
  )
}

export {index}