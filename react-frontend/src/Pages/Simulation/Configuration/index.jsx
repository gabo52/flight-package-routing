import React from 'react'
import './index.css'
import {index as Options} from './Components/Type'
import {index as DateTimePicker} from './Components/Date'
import {index as UploadFile} from './Components/File'
import { useNavigate } from 'react-router-dom/dist'

function index() {
  const navigate = useNavigate();

  const handleClick = () => {
    navigate('/user/simulation/map', {state:{open:true}});
  };

  return (
    <div className='main-config--simulation'>
      <h1>CONFIGURACIÓN PRINCIPAL</h1>
      <Options/>
      <DateTimePicker/>
      <UploadFile/>
      <button className='btn-sim' onClick={handleClick}>Simular</button>
    </div>
  )
}

export {index}