import React, { useState } from 'react'
import './index.css'
import {index as Options} from './Components/Type'
import {index as DateTimePicker} from './Components/Date'
import {index as UploadFile} from './Components/File'
import { useNavigate } from 'react-router-dom/dist'
import { axiosPostSimulation } from '@api/Simulation'

function index() {
  const navigate = useNavigate();

  const handleClick = () => {
    navigate('/user/simulation/map', {state:{open:true}});
  };

  const [fileContent, setFileContent] = useState('');
  const handleFileChange = (e) => {
    const file = e.target.files[0];
    if (file) {
      const reader = new FileReader();
      reader.onload = (event) => {
        setFileContent(event.target.result);
      };
      reader.readAsText(file);
    }
  };

  const handleSubmit = (e) =>{
    e.preventDefault();
    console.log('Se tiene el siguiente archivo: ', fileContent);
    // axiosPostSimulation(fileContent)
    //   .then(response => {
    //     console.log('File content sent successfully:', response.data);
    //   })
    //   .catch(error => {
    //     console.error('Error sending file content:', error);
    //   });
    navigate('/user/simulation/map', {state:{open:true}});
  }

  const handleLoadFile =() =>{
    //Llamar al servicio que carga archivos a la base de datos
  }

  return (
    <form className='main-config--simulation' onSubmit={handleSubmit}>
      <h1>CONFIGURACIÓN PRINCIPAL</h1>
      <div className='body-sim'>
        <div className='files'>
          <h2>Cargar archivos</h2>
          <span>Carga los documentos que servirán como fuente
            para realizar las simulaciones
          </span>
          <UploadFile handleFileChange={handleFileChange}/>
          <button type='button' className='btn-load' onClick={handleLoadFile}>Cargar</button>
        </div>
        <div className='sim'>
          <h2> Correr simulación</h2>
          <Options/>
          <DateTimePicker/>
          <button type='submit' className='btn-sim'>Simular</button>
        </div>
      </div>
    </form>
  )
}

export {index}