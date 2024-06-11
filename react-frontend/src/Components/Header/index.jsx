import React, { useContext } from 'react'
import './index.css'
import Menu from '@assets/Icons/menu.png'
import { userContext } from '@context/userContext/userContext';

function index() {

  const {headerText} = useContext(userContext);

  return (
    <div className='main-header'>
      <div className='content'>
        <button className='minimize-navbar'>
          <img className='menu' src={Menu} alt='menu'/>
        </button>
        <h1 className='title'>{headerText}</h1> 
      </div>
      <hr className='separator'/>
    </div>
  )
}

export {index}