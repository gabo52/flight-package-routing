import React from 'react'
import './index.css'
import { useNavigate } from 'react-router-dom';

import Logo from '@assets/Images/caja.png'
import User from '@assets/Icons/avatar.png'

function index() {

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
        <h2 className='option'>Rastreo</h2>
        <h2 className='option'>Nosotros</h2>
        <h2 className='option'>Operaciones</h2>
      </div>
      <button className='login' onClick={handleClick}>
        <span>Iniciar sesion</span>
        <img className='logo-user' src={User} alt='logo de usuario'/>
      </button>
      
    </div>
  )
}

export {index}