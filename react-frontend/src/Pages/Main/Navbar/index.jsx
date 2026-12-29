import React from 'react'
import './index.css'
import { useNavigate } from 'react-router-dom';

import Logo from '@assets/Images/caja.png'
import User from '@assets/Icons/avatar.png'

function index({onRastreo, onNosotros}) {

  const navigate = useNavigate();

  const handleClick = () =>{
    navigate('/user/home/');
  }

  return (
    <div className='main-navbar-login'>
      <div className='empresa'>
        <img className='logo' src={Logo}/>
        <h1 className='name'>RedEX</h1>
      </div>
      <div className='options'>
        <button className='option' onClick={onRastreo}>Rastreo</button>
        <button className='option' onClick={onNosotros}>Nosotros</button>
        <button className='option' onClick={() => navigate('/user/shipments/operations')}>Operaciones</button>
      </div>
      <button className='login' onClick={handleClick}>
        <span>Iniciar sesión</span>
        <img className='logo-user' src={User} alt='logo de usuario'/>
      </button>
      
    </div>
  )
}

export {index}