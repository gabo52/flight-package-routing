import React from 'react'
import './index.css'

function index({setOpenModal}) {

  const handleCloseClick = () =>{
    setOpenModal(false);
  }

  return (
    <div className='main-modal-resume'>
      <h1 className='title-pack'>Paquete#1</h1>
      <div className='detail section'></div>
      <div className='route section'></div>
    </div>
  )
}

export {index}