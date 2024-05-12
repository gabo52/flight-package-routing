import React from 'react'
import './index.css'
import Menu from '@assets/Icons/menu.png'

function index({title}) {
  return (
    <div className='main-header'>
      <div className='content'>
        <button className='minimize-navbar'>
          <img className='menu' src={Menu} alt='menu'/>
        </button>
        <h1 className='title'>{title}</h1> 
      </div>
      <hr className='separator'/>
    </div>
  )
}

export {index}