import React, { useContext, useState } from 'react'
import './index.css'
import {index as UploadFile} from '@pages/Simulation/Configuration/Components/File'
import { userContext } from '@context/userContext/userContext';
import { useNavigate } from 'react-router-dom';

import Loading from '@assets/Icons/loading.png'
import { axiosPostProcessFiles } from '@api/Files';

function index() {
  //Subida de archivos
  const {files, setFiles, setStatusBar,
    arrEnvios, setArrEnvios
  } = useContext(userContext);
  const [isLoading, setIsLoading] = useState(false);
 
  const navigate = useNavigate();

  const handleLoadFile =() =>{
    const formData = new FormData();
    files.forEach(file => {
      formData.append('files', file);
    });
    setIsLoading(true)
    //Llamar al servicio que carga archivos a la base de datos
    axiosPostProcessFiles(formData)
    .then(response=>{
      console.log('Se subieron los archivos de manera correcta', response)
      setArrEnvios(response.data);
      //Falta servicio para procesar los envios
      // setStatusBar('resume');
      // navigate('/user/shipments/create/resume',
      //   { state: 
      //     { from: 'masivo' } 
      //   }
      // );

    })
    .catch(error=>{
      console.error(error)
    })
    setStatusBar('resume');
    navigate('/user/shipments/create/resume',
      { state: 
        { from: 'masivo' } 
      }
    );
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