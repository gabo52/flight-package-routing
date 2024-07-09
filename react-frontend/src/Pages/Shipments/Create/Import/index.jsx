import React, { useContext, useState } from 'react'
import './index.css'
import {index as UploadFile} from '@pages/Simulation/Configuration/Components/File'
import { userContext } from '@context/userContext/userContext';
import { useNavigate } from 'react-router-dom';

import Loading from '@assets/Icons/loading.png'

function index() {
  //Subida de archivos
  const {files, setFiles, setStatusBar} = useContext(userContext);
  const [isLoading, setIsLoading] = useState(false);
 
  const navigate = useNavigate();

  const handleLoadFile =() =>{
    const formData = new FormData();
    files.forEach(file => {
      formData.append('files', file);
    });
    setIsLoading(true)
    //Llamar al servicio que carga archivos a la base de datos
    // axiosPostFiles(formData)
    // .then(response=>{
    //   console.log('Se subieron los archivos de manera correcta', response)
    //   //Falta servicio para procesar los envios
    //   setStatusBar('resume');
    //   navigate('/user/shipments/create/resume');
    // })
    // .catch(error=>{
    //   console.error(error)
    // })
  }

  return (
    <div className='main-import--data'>
      <UploadFile />
      <button onClick={handleLoadFile} className={`btn-sim ${isLoading?'disabled':''}`} disabled={isLoading}>
        <span>Procesar</span>
        {isLoading && <img className='load' src={Loading}/> }
      </button>
    </div>
  )
}

export {index}