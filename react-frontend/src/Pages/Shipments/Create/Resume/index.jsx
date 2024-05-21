import React, { useContext } from 'react'
import './index.css'
import { useNavigate } from 'react-router-dom';
import { userContext } from '@context/userContext/userContext';

function index() {

  const navigate = useNavigate();
  const {statusBar, setStatusBar} = useContext(userContext);

  const handleBackClick = () =>{
    setStatusBar('create');
    navigate('/user/shipments/create/data');
  }

  return (
    <div className='main-resume'>
        <span>¡Envío creado correctamente!</span>
        <button onClick={handleBackClick}>Crear otro pedido</button>
    </div>
  )
}

export {index}