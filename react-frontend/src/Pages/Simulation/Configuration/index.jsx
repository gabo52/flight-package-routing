import React, { useContext, useEffect, useState } from 'react'
import './index.css'
import {index as Options} from './Components/Type'
import {index as DateTimePicker} from './Components/Date'
import {index as UploadFile} from './Components/File'
import { useNavigate } from 'react-router-dom/dist'
import { axiosPostSimulation } from '@api/Simulation'
import { axiosPostFiles } from '@api/Files'
import { userContext } from '@context/userContext/userContext'

function index() {
  const navigate = useNavigate();

  const handleClick = () => {
    navigate('/user/simulation/map', {state:{open:true}});
  };

  const {files, setFiles, setShowDownload, fechaInicialSimulacion} = useContext(userContext);
  const [aviso, setAviso] = useState({texto: '', error: false});
  const [cargando, setCargando] = useState(false);

  const handleSubmit = (e) =>{
    e.preventDefault();

    //Llamar al servicio que ejecuta la simulación
    navigate('/user/simulation/map', {state:{open:true}});
  }

  const handleLoadFile =() =>{
    if (files.length === 0) {
      setAviso({texto: 'Añade al menos un archivo.', error: true});
      return;
    }
    const formData = new FormData();
    files.forEach(file => {
      formData.append('files', file);
    });
    //Llamar al servicio que carga archivos a la base de datos
    setCargando(true);
    setAviso({texto: '', error: false});
    axiosPostFiles(formData)
    .then(()=>{
      setFiles([]);
      setAviso({texto: 'Envíos cargados.', error: false});
    })
    .catch(error=>{
      console.error(error)
      setAviso({texto: 'No se pudieron cargar los archivos. Revisa el formato, los códigos de aeropuerto y las cantidades.', error: true});
    })
    .finally(()=>setCargando(false))
  }

  useEffect(()=>{
    setShowDownload(false);
  },[])

  return (
    <form className='main-config--simulation' onSubmit={handleSubmit}>
      <h1>CONFIGURACIÓN PRINCIPAL</h1>
      <div className='body-sim'>
        <div className='files'>
          <h2>Cargar archivos</h2>
          <span>Carga los documentos que servirán como fuente
            para realizar las simulaciones
          </span>
          <UploadFile />
          <button type='button' className='btn-load' onClick={handleLoadFile} disabled={cargando}>{cargando ? 'Cargando...' : 'Cargar'}</button>
          {aviso.texto && <p className={`aviso ${aviso.error ? 'error' : ''}`} role='status'>{aviso.texto}</p>}
        </div>
        <div className='sim'>
          <h2> Correr simulación</h2>
          <Options/>
          <DateTimePicker/>
          <button type='submit' className='btn-sim' disabled={!fechaInicialSimulacion}>Simular</button>
        </div>
      </div>
    </form>
  )
}

export {index}